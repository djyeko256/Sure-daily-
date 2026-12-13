package com.example.data

import com.example.model.MatchLeg
import com.example.model.TipPackage
import com.example.model.TipStatus
import kotlin.math.abs
import kotlin.math.roundToInt

object SeedTipsProvider {

  private data class MatchTemplate(
    val league: String,
    val matchName: String,
    val kickoff: String,
    val safePick: String,
    val safeOdds: Double,
    val valuePick: String,
    val valueOdds: Double,
    val boldPick: String,
    val boldOdds: Double,
    val note: String,
  )

  private val matchPool =
    listOf(
      MatchTemplate(
        league = "Premier League",
        matchName = "Arsenal vs Everton",
        kickoff = "15:00",
        safePick = "Arsenal Win",
        safeOdds = 1.52,
        valuePick = "Arsenal & Over 1.5 Goals",
        valueOdds = 1.82,
        boldPick = "Arsenal -1.5 AH",
        boldOdds = 2.35,
        note = "Arsenal lead the division in home xG differential (+1.48/90) while Everton concede 1.9 away.",
      ),
      MatchTemplate(
        league = "Premier League",
        matchName = "Liverpool vs Fulham",
        kickoff = "15:00",
        safePick = "Over 2.5 Goals",
        safeOdds = 1.58,
        valuePick = "Liverpool Win & BTTS",
        valueOdds = 2.65,
        boldPick = "Liverpool HT/FT",
        boldOdds = 2.20,
        note = "Anfield fixtures average 3.4 total goals; Fulham scored in 7 of their last 8 away outings.",
      ),
      MatchTemplate(
        league = "La Liga",
        matchName = "Real Madrid vs Sevilla",
        kickoff = "17:30",
        safePick = "Real Madrid Win",
        safeOdds = 1.48,
        valuePick = "Home Win & Over 2.5",
        valueOdds = 2.10,
        boldPick = "Real Madrid Over 2.5 Team Goals",
        boldOdds = 2.45,
        note = "Madrid have won 9 straight at the Bernabéu with 2.6 goals per match.",
      ),
      MatchTemplate(
        league = "Serie A",
        matchName = "Inter Milan vs Lazio",
        kickoff = "19:45",
        safePick = "Inter Win or Draw & Over 1.5",
        safeOdds = 1.50,
        valuePick = "Inter Win & BTTS",
        valueOdds = 2.85,
        boldPick = "Over 3.5 Goals",
        boldOdds = 2.75,
        note = "Both clubs rank top-4 in Serie A big chances created over the past six matchweeks.",
      ),
      MatchTemplate(
        league = "Bundesliga",
        matchName = "Bayern Munich vs Stuttgart",
        kickoff = "14:30",
        safePick = "Over 2.5 Goals",
        safeOdds = 1.45,
        valuePick = "Bayern Win & Over 2.5",
        valueOdds = 1.95,
        boldPick = "BTTS & Over 3.5 Goals",
        boldOdds = 2.40,
        note = "High-tempo Bundesliga clash with 84% of recent head-to-head games clearing 2.5 goals.",
      ),
      MatchTemplate(
        league = "Bundesliga",
        matchName = "Bayer Leverkusen vs Hoffenheim",
        kickoff = "16:30",
        safePick = "Leverkusen Win",
        safeOdds = 1.55,
        valuePick = "Leverkusen & BTTS",
        valueOdds = 2.45,
        boldPick = "Leverkusen -1.5 AH",
        boldOdds = 2.25,
        note = "Leverkusen dominate possession (63%) at BayArena while Hoffenheim remain open on transitions.",
      ),
      MatchTemplate(
        league = "Ligue 1",
        matchName = "PSG vs Lyon",
        kickoff = "20:00",
        safePick = "PSG Win & Over 1.5",
        safeOdds = 1.62,
        valuePick = "BTTS Yes & Over 2.5",
        valueOdds = 2.05,
        boldPick = "PSG Win & BTTS",
        boldOdds = 2.70,
        note = "Lyon's attacking front three has scored in 9 consecutive league fixtures.",
      ),
      MatchTemplate(
        league = "Serie A",
        matchName = "Napoli vs Fiorentina",
        kickoff = "18:00",
        safePick = "Double Chance 1X & Under 4.5",
        safeOdds = 1.46,
        valuePick = "Napoli Win",
        valueOdds = 1.92,
        boldPick = "Napoli & Under 3.5 Goals",
        boldOdds = 2.55,
        note = "Napoli boast the best home defensive record in Italy with 6 clean sheets in 8 games.",
      ),
      MatchTemplate(
        league = "Eredivisie",
        matchName = "PSV vs AZ Alkmaar",
        kickoff = "15:45",
        safePick = "Over 2.5 Goals",
        safeOdds = 1.50,
        valuePick = "PSV Win & Over 2.5",
        valueOdds = 2.08,
        boldPick = "Over 3.5 Goals",
        boldOdds = 2.48,
        note = "PSV average 3.2 goals at Philips Stadion against top-six opposition.",
      ),
      MatchTemplate(
        league = "La Liga",
        matchName = "Barcelona vs Real Betis",
        kickoff = "19:00",
        safePick = "Barcelona Win",
        safeOdds = 1.54,
        valuePick = "Barcelona & Over 2.5",
        valueOdds = 2.02,
        boldPick = "Barcelona Win & BTTS",
        boldOdds = 2.60,
        note = "High defensive line creates open games; Betis have scored in 6 straight away matches.",
      ),
      MatchTemplate(
        league = "Champions Cup",
        matchName = "Dortmund vs Sporting CP",
        kickoff = "20:00",
        safePick = "BTTS Yes",
        safeOdds = 1.60,
        valuePick = "Over 2.5 & BTTS",
        valueOdds = 2.15,
        boldPick = "Dortmund Win & BTTS",
        boldOdds = 3.10,
        note = "Both teams rank in the top decile for shot volume and pressing intensity.",
      ),
      MatchTemplate(
        league = "Liga Portugal",
        matchName = "Benfica vs Braga",
        kickoff = "20:30",
        safePick = "Benfica Win or Draw & Over 1.5",
        safeOdds = 1.48,
        valuePick = "Benfica Win",
        valueOdds = 1.80,
        boldPick = "Benfica -1.5 AH",
        boldOdds = 2.65,
        note = "Benfica's home unbeaten run stands at 14 matches with strong set-piece conversion.",
      ),
      MatchTemplate(
        league = "Premier League",
        matchName = "Manchester City vs Brighton",
        kickoff = "17:30",
        safePick = "Over 2.5 Goals",
        safeOdds = 1.50,
        valuePick = "Man City Win & Over 2.5",
        valueOdds = 1.98,
        boldPick = "BTTS & Over 3.5 Goals",
        boldOdds = 2.50,
        note = "Brighton's high press creates open transitions against City's half-space runners.",
      ),
      MatchTemplate(
        league = "Premier League",
        matchName = "Aston Villa vs West Ham",
        kickoff = "15:00",
        safePick = "Villa Win or Draw & Over 1.5",
        safeOdds = 1.52,
        valuePick = "Aston Villa Win",
        valueOdds = 1.84,
        boldPick = "Villa Win & BTTS",
        boldOdds = 3.05,
        note = "Villa Park remains one of the toughest venues in England with 2.1 xG per home match.",
      ),
      MatchTemplate(
        league = "La Liga",
        matchName = "Atletico Madrid vs Villarreal",
        kickoff = "20:00",
        safePick = "Atletico Win or Draw & Under 4.5",
        safeOdds = 1.46,
        valuePick = "Atletico Win",
        valueOdds = 1.85,
        boldPick = "Atletico & BTTS",
        boldOdds = 3.20,
        note = "Atletico have won 11 of 13 at Metropolitano while Villarreal convert well on counters.",
      ),
      MatchTemplate(
        league = "Serie A",
        matchName = "AC Milan vs Bologna",
        kickoff = "19:45",
        safePick = "Over 1.5 Goals",
        safeOdds = 1.45,
        valuePick = "AC Milan Win",
        valueOdds = 1.90,
        boldPick = "Milan Win & Over 2.5",
        boldOdds = 2.75,
        note = "Milan average 1.95 xG at San Siro and Bologna push fullbacks high.",
      ),
      MatchTemplate(
        league = "Bundesliga",
        matchName = "RB Leipzig vs Frankfurt",
        kickoff = "16:30",
        safePick = "BTTS Yes",
        safeOdds = 1.56,
        valuePick = "Over 2.5 & BTTS",
        valueOdds = 2.02,
        boldPick = "Leipzig Win & BTTS",
        boldOdds = 2.95,
        note = "Both clubs rank top-5 in Bundesliga transition shots and counter-attacking pace.",
      ),
      MatchTemplate(
        league = "Ligue 1",
        matchName = "Monaco vs Marseille",
        kickoff = "20:00",
        safePick = "Over 2.5 Goals",
        safeOdds = 1.60,
        valuePick = "BTTS & Over 2.5",
        valueOdds = 1.98,
        boldPick = "Monaco Win & BTTS",
        boldOdds = 3.15,
        note = "Historic high-scoring rivalry with 7 of the last 8 meetings producing 3+ goals.",
      ),
      MatchTemplate(
        league = "Süper Lig",
        matchName = "Galatasaray vs Trabzonspor",
        kickoff = "18:00",
        safePick = "Galatasaray Win",
        safeOdds = 1.52,
        valuePick = "Galatasaray & Over 2.5",
        valueOdds = 2.05,
        boldPick = "Galatasaray -1.5 AH",
        boldOdds = 2.42,
        note = "Galatasaray hold a 90% home win rate across recent domestic fixtures.",
      ),
      MatchTemplate(
        league = "Eredivisie",
        matchName = "Feyenoord vs Utrecht",
        kickoff = "14:30",
        safePick = "Feyenoord Win & Over 1.5",
        safeOdds = 1.55,
        valuePick = "Feyenoord & Over 2.5",
        valueOdds = 1.96,
        boldPick = "Feyenoord -1.5 AH",
        boldOdds = 2.30,
        note = "De Kuip crowd drives relentless wide-area pressure and corner volume.",
      ),
      MatchTemplate(
        league = "Scottish Prem",
        matchName = "Celtic vs Hearts",
        kickoff = "15:00",
        safePick = "Celtic Win & Over 1.5",
        safeOdds = 1.46,
        valuePick = "Celtic -1.5 AH",
        valueOdds = 1.92,
        boldPick = "Celtic Over 2.5 Team Goals",
        boldOdds = 2.28,
        note = "Celtic average 2.9 goals at Parkhead with dominant territory.",
      ),
      MatchTemplate(
        league = "Pro League",
        matchName = "Club Brugge vs Genk",
        kickoff = "17:30",
        safePick = "BTTS Yes",
        safeOdds = 1.58,
        valuePick = "Over 2.5 & BTTS",
        valueOdds = 2.04,
        boldPick = "Brugge Win & BTTS",
        boldOdds = 3.10,
        note = "Two top-tier attacking units with 76% BTTS rate this campaign.",
      ),
      MatchTemplate(
        league = "Championship",
        matchName = "Leeds United vs Coventry",
        kickoff = "15:00",
        safePick = "Leeds Win",
        safeOdds = 1.56,
        valuePick = "Leeds & Over 1.5 Goals",
        valueOdds = 1.88,
        boldPick = "Leeds -1.5 AH",
        boldOdds = 2.52,
        note = "Elland Road form has produced 8 clean sheets in 11 home league outings.",
      ),
      MatchTemplate(
        league = "Serie A",
        matchName = "Atalanta vs Roma",
        kickoff = "19:45",
        safePick = "Over 1.5 Goals",
        safeOdds = 1.48,
        valuePick = "Atalanta Win",
        valueOdds = 1.94,
        boldPick = "Atalanta Win & BTTS",
        boldOdds = 3.25,
        note = "Atalanta's man-oriented press generates huge shot volume in Bergamo.",
      ),
    )

  fun buildInitial14DaySeed(): List<BettingTipEntity> {
    val all = build14DayHistoryOnly().toMutableList()
    all.addAll(generateSlateForDate(dateKey = DateUtils.todayDateKey(), daysAgo = 0, isToday = true))
    return all
  }

  fun build14DayHistoryOnly(): List<BettingTipEntity> {
    val history = mutableListOf<BettingTipEntity>()
    for (daysAgo in 13 downTo 1) {
      val dateKey = DateUtils.dateKeyDaysAgo(daysAgo)
      history.addAll(generateSlateForDate(dateKey = dateKey, daysAgo = daysAgo, isToday = false))
    }
    return history
  }

  fun generateDailySlateForToday(dateKey: String): List<BettingTipEntity> =
    generateSlateForDate(dateKey = dateKey, daysAgo = 0, isToday = true)

  fun settleStatusForRollover(packageType: TipPackage, dateKey: String): TipStatus {
    val hash = abs(dateKey.hashCode())
    return when (packageType) {
      TipPackage.FREE_TIPS -> if (hash % 5 == 0) TipStatus.LOST else TipStatus.WON
      TipPackage.ODD_2_FREE -> if (hash % 4 == 0) TipStatus.LOST else TipStatus.WON
      TipPackage.ODD_4_PLUS -> if (hash % 3 == 0) TipStatus.LOST else TipStatus.WON
      TipPackage.VIP_ODD_10_PLUS -> if (hash % 5 < 2) TipStatus.WON else TipStatus.LOST
      TipPackage.MEGA_VIP_ODD_50_PLUS -> if (hash % 5 == 0) TipStatus.WON else TipStatus.LOST
    }
  }

  private fun generateSlateForDate(
    dateKey: String,
    daysAgo: Int,
    isToday: Boolean,
  ): List<BettingTipEntity> {
    val seedOffset = abs(dateKey.hashCode())
    val stride = 5
    fun pickMatch(slot: Int): MatchTemplate =
      matchPool[(seedOffset + slot * stride) % matchPool.size]

    val free1 = pickMatch(0)
    val free2 = pickMatch(3)
    val odd2A = pickMatch(1)
    val odd2B = pickMatch(4)
    val odd4A = pickMatch(2)
    val odd4B = pickMatch(5)
    val odd4C = pickMatch(7)
    val vipA = pickMatch(6)
    val vipB = pickMatch(8)
    val vipC = pickMatch(10)
    val vipD = pickMatch(11)
    val megaA = pickMatch(0)
    val megaB = pickMatch(2)
    val megaC = pickMatch(4)
    val megaD = pickMatch(6)
    val megaE = pickMatch(9)
    val megaF = pickMatch(12)

    // Historical outcomes tuned for realistic differentiated package success rates
    val freeStatus1 =
      if (isToday) TipStatus.WON else if (daysAgo % 5 == 0) TipStatus.LOST else TipStatus.WON
    val freeStatus2 =
      if (isToday) TipStatus.PENDING else if (daysAgo % 6 == 0) TipStatus.LOST else TipStatus.WON
    val odd2Status =
      if (isToday) TipStatus.PENDING else if (daysAgo % 4 == 0) TipStatus.LOST else TipStatus.WON
    val odd4Status =
      if (isToday) TipStatus.PENDING else if (daysAgo % 7 == 0 || daysAgo % 5 == 0) TipStatus.LOST else TipStatus.WON
    val vip10Status =
      if (isToday) TipStatus.PENDING else if (daysAgo == 1 || daysAgo == 3 || daysAgo == 6 || daysAgo == 9 || daysAgo == 12) TipStatus.WON else TipStatus.LOST
    val mega50Status =
      if (isToday) TipStatus.PENDING else if (daysAgo == 2 || daysAgo == 7 || daysAgo == 11) TipStatus.WON else TipStatus.LOST

    val freeOdds2 = roundOdds(free2.safeOdds + 0.14)
    val odd2Combined = roundOdds(odd2A.safeOdds * odd2B.safeOdds).coerceAtLeast(2.05)
    val odd4Combined =
      roundOdds(odd4A.valueOdds * odd4B.safeOdds * odd4C.safeOdds).coerceAtLeast(4.15)
    val vip10Combined =
      roundOdds(vipA.valueOdds * vipB.valueOdds * vipC.safeOdds * vipD.safeOdds).coerceAtLeast(10.20)
    val mega50Combined =
      roundOdds(
          megaA.boldOdds *
            megaB.boldOdds *
            megaC.valueOdds *
            megaD.valueOdds *
            megaE.safeOdds *
            megaF.safeOdds
        )
        .coerceAtLeast(51.40)

    return listOf(
      BettingTipEntity(
        packageType = TipPackage.FREE_TIPS,
        dateKey = dateKey,
        title = "${free1.matchName} — Banker Single",
        sport = "Football",
        combinedOdds = free1.safeOdds,
        confidencePercent = 89,
        status = freeStatus1,
        legs =
          listOf(
            MatchLeg(
              league = free1.league,
              matchName = free1.matchName,
              kickoffTime = free1.kickoff,
              pick = free1.safePick,
              odds = free1.safeOdds,
            )
          ),
        analysisNote = free1.note,
      ),
      BettingTipEntity(
        packageType = TipPackage.FREE_TIPS,
        dateKey = dateKey,
        title = "${free2.matchName} — Value Single",
        sport = "Football",
        combinedOdds = freeOdds2,
        confidencePercent = 84,
        status = freeStatus2,
        legs =
          listOf(
            MatchLeg(
              league = free2.league,
              matchName = free2.matchName,
              kickoffTime = free2.kickoff,
              pick = free2.safePick,
              odds = freeOdds2,
            )
          ),
        analysisNote = free2.note,
      ),
      BettingTipEntity(
        packageType = TipPackage.ODD_2_FREE,
        dateKey = dateKey,
        title = "Daily 2+ Double (${odd2A.league} & ${odd2B.league})",
        sport = "Football",
        combinedOdds = odd2Combined,
        confidencePercent = 80,
        status = odd2Status,
        legs =
          listOf(
            MatchLeg(
              league = odd2A.league,
              matchName = odd2A.matchName,
              kickoffTime = odd2A.kickoff,
              pick = odd2A.safePick,
              odds = odd2A.safeOdds,
            ),
            MatchLeg(
              league = odd2B.league,
              matchName = odd2B.matchName,
              kickoffTime = odd2B.kickoff,
              pick = odd2B.safePick,
              odds = odd2B.safeOdds,
            ),
          ),
        analysisNote =
          "Two-leg anchor combining strong home expected-goals dominance with high-scoring tempo.",
      ),
      BettingTipEntity(
        packageType = TipPackage.ODD_4_PLUS,
        dateKey = dateKey,
        title = "Odd 4+ Tactical Treble",
        sport = "Football",
        combinedOdds = odd4Combined,
        confidencePercent = 73,
        status = odd4Status,
        legs =
          listOf(
            MatchLeg(
              league = odd4A.league,
              matchName = odd4A.matchName,
              kickoffTime = odd4A.kickoff,
              pick = odd4A.valuePick,
              odds = odd4A.valueOdds,
            ),
            MatchLeg(
              league = odd4B.league,
              matchName = odd4B.matchName,
              kickoffTime = odd4B.kickoff,
              pick = odd4B.safePick,
              odds = odd4B.safeOdds,
            ),
            MatchLeg(
              league = odd4C.league,
              matchName = odd4C.matchName,
              kickoffTime = odd4C.kickoff,
              pick = odd4C.safePick,
              odds = odd4C.safeOdds,
            ),
          ),
        analysisNote =
          "Balanced 3-leg accumulator pairing one goal-combo market with two solid statistical anchors.",
      ),
      BettingTipEntity(
        packageType = TipPackage.VIP_ODD_10_PLUS,
        dateKey = dateKey,
        title = "VIP 10+ Championship 4-Fold",
        sport = "Football",
        combinedOdds = vip10Combined,
        confidencePercent = 66,
        status = vip10Status,
        legs =
          listOf(
            MatchLeg(
              league = vipA.league,
              matchName = vipA.matchName,
              kickoffTime = vipA.kickoff,
              pick = vipA.valuePick,
              odds = vipA.valueOdds,
            ),
            MatchLeg(
              league = vipB.league,
              matchName = vipB.matchName,
              kickoffTime = vipB.kickoff,
              pick = vipB.valuePick,
              odds = vipB.valueOdds,
            ),
            MatchLeg(
              league = vipC.league,
              matchName = vipC.matchName,
              kickoffTime = vipC.kickoff,
              pick = vipC.safePick,
              odds = vipC.safeOdds,
            ),
            MatchLeg(
              league = vipD.league,
              matchName = vipD.matchName,
              kickoffTime = vipD.kickoff,
              pick = vipD.safePick,
              odds = vipD.safeOdds,
            ),
          ),
        analysisNote =
          "High-yield VIP ticket targeting correlated BTTS & Over 2.5 splits in elite attacking matchups.",
      ),
      BettingTipEntity(
        packageType = TipPackage.MEGA_VIP_ODD_50_PLUS,
        dateKey = dateKey,
        title = "Mega VIP 50+ Continental 6-Fold",
        sport = "Football",
        combinedOdds = mega50Combined,
        confidencePercent = 54,
        status = mega50Status,
        legs =
          listOf(
            MatchLeg(
              league = megaA.league,
              matchName = megaA.matchName,
              kickoffTime = megaA.kickoff,
              pick = megaA.boldPick,
              odds = megaA.boldOdds,
            ),
            MatchLeg(
              league = megaB.league,
              matchName = megaB.matchName,
              kickoffTime = megaB.kickoff,
              pick = megaB.boldPick,
              odds = megaB.boldOdds,
            ),
            MatchLeg(
              league = megaC.league,
              matchName = megaC.matchName,
              kickoffTime = megaC.kickoff,
              pick = megaC.valuePick,
              odds = megaC.valueOdds,
            ),
            MatchLeg(
              league = megaD.league,
              matchName = megaD.matchName,
              kickoffTime = megaD.kickoff,
              pick = megaD.valuePick,
              odds = megaD.valueOdds,
            ),
            MatchLeg(
              league = megaE.league,
              matchName = megaE.matchName,
              kickoffTime = megaE.kickoff,
              pick = megaE.safePick,
              odds = megaE.safeOdds,
            ),
            MatchLeg(
              league = megaF.league,
              matchName = megaF.matchName,
              kickoffTime = megaF.kickoff,
              pick = megaF.safePick,
              odds = megaF.safeOdds,
            ),
          ),
        analysisNote =
          "Longshot 6-fold built for asymmetric upside across Europe's highest-scoring fixtures.",
      ),
    )
  }

  private fun roundOdds(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}
