package com.example.ai

import android.util.Log
import com.example.data.BettingTipEntity
import com.example.model.MatchLeg
import com.example.model.TipPackage
import com.example.model.TipStatus
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiDailyTipsGenerator"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES =
  listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
  )

class AiDailyTipsGenerator {

  private val legSchema =
    Schema.obj(
      properties =
        mapOf(
          "league" to Schema.string(description = "Football league or tournament name"),
          "matchName" to Schema.string(description = "Fixture formatted as Home Team vs Away Team"),
          "kickoffTime" to Schema.string(description = "Kickoff time formatted as HH:mm"),
          "pick" to Schema.string(description = "Specific betting market pick"),
          "odds" to Schema.double(description = "Decimal odds for this leg, >= 1.25"),
        ),
    )

  private val tipSchema =
    Schema.obj(
      properties =
        mapOf(
          "packageTier" to
            Schema.integer(
              description =
                "Tier number 1=Free Tips, 2=Odd 2 Free, 3=Odd 4 Plus, 4=VIP Odd 10+, 5=Mega VIP Odd 50+",
            ),
          "title" to Schema.string(description = "Concise slip headline"),
          "confidencePercent" to
            Schema.integer(description = "Model confidence integer between 45 and 95"),
          "analysisNote" to
            Schema.string(description = "1 to 2 sentence tactical & statistical rationale"),
          "legs" to Schema.array(items = legSchema, description = "Match legs in this slip"),
        ),
    )

  private val dailySlateSchema =
    Schema.obj(
      properties =
        mapOf(
          "tips" to
            Schema.array(
              items = tipSchema,
              description =
                "Daily betting tips covering all 5 packages (packageTier 1 through 5)",
            ),
        ),
    )

  private val systemPrompt =
    content {
      text(
        "You are Sure Dally's football analytics engine. Generate realistic, well-structured daily football betting tips across 5 exact package tiers for the requested date: " +
          "Tier 1 (Free Tips: 1 single leg, odds 1.45-1.85), " +
          "Tier 2 (Odd 2 Free: 2 legs, combined odds 2.00-2.90), " +
          "Tier 3 (Odd 4 Plus: 3 legs, combined odds 4.00-6.50), " +
          "Tier 4 (VIP Odd 10+: 4 legs, combined odds 10.00-18.00), " +
          "Tier 5 (Mega VIP Odd 50+: 6 legs, combined odds 50.00+). " +
          "Always output valid JSON matching the schema with exactly one or more slips covering tiers 1, 2, 3, 4, and 5.",
      )
    }

  private fun createConfig(level: ThinkingLevel) = generationConfig {
    responseMimeType = "application/json"
    responseSchema = dailySlateSchema
    maxOutputTokens = 8192
    thinkingConfig = thinkingConfig { thinkingLevel = level }
  }

  private val primaryModel: GenerativeModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-4-hydrogen",
      generationConfig = createConfig(ThinkingLevel.LOW),
      systemInstruction = systemPrompt,
    )
  }

  private val fallbackModel: GenerativeModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.5-flash-lite",
      generationConfig = createConfig(ThinkingLevel.MINIMAL),
      systemInstruction = systemPrompt,
    )
  }

  suspend fun generateDailyTips(dateKey: String, variantNumber: Int = 0): List<BettingTipEntity> {
    val prompt =
      buildString {
        append("Generate today's daily football tips slate for date $dateKey.")
        if (variantNumber > 0) {
          append(" Provide a fresh alternative match selection variation #$variantNumber.")
        }
        append(
          " Include Tier 1 (Free Tips), Tier 2 (Odd 2 Free), Tier 3 (Odd 4 Plus), Tier 4 (VIP Odd 10+), and Tier 5 (Mega VIP Odd 50+) with accurate decimal leg odds whose product matches each tier's target range.",
        )
      }

    val jsonString =
      runWithFallback { model ->
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
          val delta = chunk.text
          if (!delta.isNullOrEmpty()) {
            buffer.append(delta)
          }
        }
        buffer.toString()
      }

    if (jsonString.isBlank()) {
      throw IllegalStateException("Gemini returned an empty response.")
    }

    return parseDailyTipsJson(jsonString = jsonString, dateKey = dateKey)
  }

  private fun parseDailyTipsJson(jsonString: String, dateKey: String): List<BettingTipEntity> {
    val root = JSONObject(jsonString)
    val tipsArray = root.getJSONArray("tips")
    val parsed = mutableListOf<BettingTipEntity>()

    for (i in 0 until tipsArray.length()) {
      val item = tipsArray.getJSONObject(i)
      val tierNumber = item.optInt("packageTier", 1).coerceIn(1, 5)
      val pkg = TipPackage.fromTierNumber(tierNumber)
      val title = item.optString("title", "${pkg.shortTitle} Daily Pick").ifBlank { "${pkg.shortTitle} Daily Pick" }
      val confidence = item.optInt("confidencePercent", defaultConfidenceFor(pkg)).coerceIn(45, 95)
      val analysisNote =
        item.optString("analysisNote", pkg.description).ifBlank { pkg.description }

      val legsArray = item.optJSONArray("legs")
      val legs = mutableListOf<MatchLeg>()
      if (legsArray != null) {
        for (j in 0 until legsArray.length()) {
          val legObj = legsArray.getJSONObject(j)
          val odds = legObj.optDouble("odds", 1.50).coerceIn(1.15, 25.0)
          legs.add(
            MatchLeg(
              league = legObj.optString("league", "European League").ifBlank { "European League" },
              matchName = legObj.optString("matchName", "Match ${j + 1}").ifBlank { "Match ${j + 1}" },
              kickoffTime = legObj.optString("kickoffTime", "19:45").ifBlank { "19:45" },
              pick = legObj.optString("pick", "Over 1.5 Goals").ifBlank { "Over 1.5 Goals" },
              odds = roundOdds(odds),
            ),
          )
        }
      }

      if (legs.isNotEmpty()) {
        val combinedOdds =
          roundOdds(legs.fold(1.0) { acc, leg -> acc * leg.odds }).coerceAtLeast(1.20)
        parsed.add(
          BettingTipEntity(
            packageType = pkg,
            dateKey = dateKey,
            title = title,
            sport = "Football",
            combinedOdds = combinedOdds,
            confidencePercent = confidence,
            status = TipStatus.PENDING,
            legs = legs,
            analysisNote = analysisNote,
            isAiGenerated = true,
          ),
        )
      }
    }

    if (parsed.isEmpty()) {
      throw IllegalStateException("Gemini did not return any valid daily tips.")
    }

    return parsed.sortedBy { it.packageType.tierNumber }
  }

  private fun defaultConfidenceFor(pkg: TipPackage): Int =
    when (pkg) {
      TipPackage.FREE_TIPS -> 88
      TipPackage.ODD_2_FREE -> 81
      TipPackage.ODD_4_PLUS -> 74
      TipPackage.VIP_ODD_10_PLUS -> 65
      TipPackage.MEGA_VIP_ODD_50_PLUS -> 54
    }

  private fun roundOdds(value: Double): Double = (value * 100.0).roundToInt() / 100.0

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) {
      return true
    }
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) {
        throw e
      }
      Log.w(TAG, "Primary model hit transient error; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }
}
