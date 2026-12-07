package fr.antoinehory.divination.domain.divination.numerology

import fr.antoinehory.divination.data.database.entity.DrawnItemRecord

/**
 * Pure Kotlin R8-safe codec encoding/decoding Numerology readings into [DrawnItemRecord]
 * for Room persistence (`divination_readings`, zero migration) and JVM analytics.
 */
object NumerologyReadingCodec {

    data class DecodedNumerologyPayload(
        val mode: NumerologyMode,
        val yAsVowel: Boolean,
        val reduceMastersInCycles: Boolean,
        val referenceYear: Int,
        val referenceMonth: Int,
        val referenceDay: Int,
        val primaryInput: NumerologyProfileInput?,
        val secondaryInput: NumerologyProfileInput?,
        val wordInput: String,
        val guideNumber: NumerologyNumber?,
        val lifePathValue: Int?,
        val expressionValue: Int?,
        val soulUrgeValue: Int?,
        val personalityValue: Int?,
        val personalYearValue: Int?,
        val inclusionCounts: Map<Int, Int>
    )

    data class ParsedLaunchLog(
        val mode: NumerologyMode?,
        val primaryNumberValue: Int?,
        val secondaryNumberValue: Int?,
        val labelHint: String?
    )

    fun encodeRecords(
        result: NumerologyReadingResult
    ): List<DrawnItemRecord> {
        val p = result.primaryProfile
        val s = result.secondaryProfile
        val w = result.wordVibration

        val kv = linkedMapOf(
            "m" to result.mode.id,
            "yv" to if (result.yAsVowel) "1" else "0",
            "rm" to if (result.reduceMastersInCycles) "1" else "0",
            "ry" to (p?.referenceYear ?: 2026).toString(),
            "rmt" to (p?.referenceMonth ?: 1).toString(),
            "rd" to (p?.referenceDay ?: 1).toString()
        )

        p?.let { calc ->
            kv["pN"] = esc(calc.input.displayName)
            kv["pF"] = esc(calc.input.firstNames)
            kv["pU"] = esc(calc.input.usualFirstName)
            kv["pL"] = esc(calc.input.birthLastName)
            kv["pY"] = calc.input.birthYear.toString()
            kv["pM"] = calc.input.birthMonth.toString()
            kv["pD"] = calc.input.birthDay.toString()
            kv["lp"] = calc.lifePath.number.value.toString()
            kv["ex"] = calc.expression.number.value.toString()
            kv["su"] = calc.soulUrge.number.value.toString()
            kv["pe"] = calc.personality.number.value.toString()
            kv["py"] = calc.personalYear.number.value.toString()
            kv["inc"] = (1..9).joinToString(",") { digit ->
                (calc.inclusionGrid.firstOrNull { it.digit == digit }?.count ?: 0).toString()
            }
        }

        s?.let { calcB ->
            kv["sN"] = esc(calcB.input.displayName)
            kv["sF"] = esc(calcB.input.firstNames)
            kv["sU"] = esc(calcB.input.usualFirstName)
            kv["sL"] = esc(calcB.input.birthLastName)
            kv["sY"] = calcB.input.birthYear.toString()
            kv["sM"] = calcB.input.birthMonth.toString()
            kv["sD"] = calcB.input.birthDay.toString()
        }

        w?.let { wordRes ->
            kv["w"] = esc(wordRes.rawText)
            wordRes.guideNumber?.let { kv["gn"] = it.value.toString() }
            kv["lp"] = wordRes.totalValue.number.value.toString()
            kv["su"] = wordRes.vowelsValue.number.value.toString()
            kv["pe"] = wordRes.consonantsValue.number.value.toString()
            kv["inc"] = (1..9).joinToString(",") { digit ->
                (wordRes.inclusionCounts[digit] ?: 0).toString()
            }
        }

        val zoneMeta = kv.entries.joinToString(";") { "${it.key}=${it.value}" }
        val primarySymbolId = result.synthesis.highlightKeyNumber.id

        return listOf(
            DrawnItemRecord(
                slotIndex = 0,
                symbolId = primarySymbolId,
                isReversed = false,
                zone = zoneMeta
            )
        )
    }

    fun decodeRecords(records: List<DrawnItemRecord>): DecodedNumerologyPayload? {
        val first = records.firstOrNull() ?: return null
        val zone = first.zone ?: return null
        val map = mutableMapOf<String, String>()
        zone.split(';').forEach { part ->
            val idx = part.indexOf('=')
            if (idx > 0) {
                map[part.substring(0, idx)] = part.substring(idx + 1)
            }
        }
        val mode = map["m"]?.let { NumerologyMode.fromId(it) } ?: return null
        val yAsVowel = map["yv"] != "0"
        val reduceMasters = map["rm"] != "0"
        val refYear = map["ry"]?.toIntOrNull() ?: 2026
        val refMonth = map["rmt"]?.toIntOrNull() ?: 1
        val refDay = map["rd"]?.toIntOrNull() ?: 1

        val primaryInput = if (map.containsKey("pY")) {
            NumerologyProfileInput(
                displayName = unesc(map["pN"].orEmpty()),
                firstNames = unesc(map["pF"].orEmpty()),
                usualFirstName = unesc(map["pU"].orEmpty()),
                birthLastName = unesc(map["pL"].orEmpty()),
                birthYear = map["pY"]?.toIntOrNull() ?: 1990,
                birthMonth = map["pM"]?.toIntOrNull() ?: 1,
                birthDay = map["pD"]?.toIntOrNull() ?: 1
            )
        } else null

        val secondaryInput = if (map.containsKey("sY")) {
            NumerologyProfileInput(
                displayName = unesc(map["sN"].orEmpty()),
                firstNames = unesc(map["sF"].orEmpty()),
                usualFirstName = unesc(map["sU"].orEmpty()),
                birthLastName = unesc(map["sL"].orEmpty()),
                birthYear = map["sY"]?.toIntOrNull() ?: 1990,
                birthMonth = map["sM"]?.toIntOrNull() ?: 1,
                birthDay = map["sD"]?.toIntOrNull() ?: 1
            )
        } else null

        val wordInput = unesc(map["w"].orEmpty())
        val guideNumber = map["gn"]?.toIntOrNull()?.let { NumerologyNumber.fromValue(it) }

        val incCounts = mutableMapOf<Int, Int>()
        val incParts = map["inc"]?.split(',')?.mapNotNull { it.toIntOrNull() }.orEmpty()
        (1..9).forEach { digit ->
            incCounts[digit] = incParts.getOrNull(digit - 1) ?: 0
        }

        return DecodedNumerologyPayload(
            mode = mode,
            yAsVowel = yAsVowel,
            reduceMastersInCycles = reduceMasters,
            referenceYear = refYear,
            referenceMonth = refMonth,
            referenceDay = refDay,
            primaryInput = primaryInput,
            secondaryInput = secondaryInput,
            wordInput = wordInput,
            guideNumber = guideNumber,
            lifePathValue = map["lp"]?.toIntOrNull(),
            expressionValue = map["ex"]?.toIntOrNull(),
            soulUrgeValue = map["su"]?.toIntOrNull(),
            personalityValue = map["pe"]?.toIntOrNull(),
            personalYearValue = map["py"]?.toIntOrNull(),
            inclusionCounts = incCounts
        )
    }

    fun formatLaunchLogResult(result: NumerologyReadingResult): String = buildString {
        append(result.mode.id)
        append(':')
        when (result.mode) {
            NumerologyMode.FULL_PROFILE -> {
                val p = result.primaryProfile
                if (p != null) {
                    append("LP=${p.lifePath.number.value},")
                    append("EX=${p.expression.number.value},")
                    append("PY=${p.personalYear.number.value}")
                }
            }
            NumerologyMode.PERSONAL_WEATHER -> {
                val p = result.primaryProfile
                if (p != null) {
                    append("PY=${p.personalYear.number.value},")
                    append("PM=${p.personalMonth.number.value},")
                    append("PD=${p.personalDay.number.value}")
                }
            }
            NumerologyMode.COMPATIBILITY -> {
                val c = result.compatibility
                if (c != null) {
                    append("SCORE=${c.harmonyScorePercent},")
                    append("LP1=${c.lifePathPair.first.value},")
                    append("LP2=${c.lifePathPair.second.value}")
                }
            }
            NumerologyMode.WORD_VIBRATION -> {
                val w = result.wordVibration
                if (w != null) {
                    append("WORD=${w.totalValue.number.value}")
                    w.guideNumber?.let { append(",GUIDE=${it.value}") }
                }
            }
        }
    }

    fun parseLaunchLogResult(raw: String): ParsedLaunchLog {
        val parts = raw.split(':')
        val mode = parts.getOrNull(0)?.trim()?.let { NumerologyMode.fromId(it) }
        val tokens = parts.getOrNull(1)?.split(',')?.map { it.trim() }.orEmpty()
        var primaryVal: Int? = null
        var secondaryVal: Int? = null
        var hint: String? = null

        tokens.forEach { token ->
            when {
                token.startsWith("LP=") -> primaryVal = token.removePrefix("LP=").toIntOrNull()
                token.startsWith("EX=") -> secondaryVal = token.removePrefix("EX=").toIntOrNull()
                token.startsWith("PY=") && primaryVal == null -> primaryVal = token.removePrefix("PY=").toIntOrNull()
                token.startsWith("PM=") && secondaryVal == null -> secondaryVal = token.removePrefix("PM=").toIntOrNull()
                token.startsWith("SCORE=") -> primaryVal = token.removePrefix("SCORE=").toIntOrNull()
                token.startsWith("WORD=") -> primaryVal = token.removePrefix("WORD=").toIntOrNull()
                token.startsWith("GUIDE=") -> secondaryVal = token.removePrefix("GUIDE=").toIntOrNull()
                token.startsWith("PD=") -> hint = token.removePrefix("PD=")
            }
        }
        return ParsedLaunchLog(
            mode = mode,
            primaryNumberValue = primaryVal,
            secondaryNumberValue = secondaryVal,
            labelHint = hint
        )
    }

    private fun esc(s: String): String =
        s.replace("%", "%25").replace(";", "%3B").replace("=", "%3D")

    private fun unesc(s: String): String =
        s.replace("%3D", "=").replace("%3B", ";").replace("%25", "%")
}
