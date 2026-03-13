package org.crocy.parser

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class Srd3Header(
    val domain: String,
    val time: LocalDateTime,
    val ncellX: Int,
    val ncellY: Int,
    val nodata: Int,
    val offset: Int,
    val start: Double,
    val slope: Double
)

class Srd3Parser {
    fun parse(content: String): Pair<Srd3Header, ByteArray> {
        val lines = content.lines()
        val headerMap = mutableMapOf<String, String>()
        var dataStartIndex = -1

        for (i in lines.indices) {
            val line = lines[i].trim()
            if (line == "DATA") {
                dataStartIndex = i + 1
                break
            }
            if (line.startsWith("#") || line.isEmpty()) continue

            val parts = line.split(Regex("\\s+"), 2)
            if (parts.size == 2) {
                headerMap[parts[0]] = parts[1]
            }
        }

        if (dataStartIndex == -1) throw IllegalArgumentException("DATA marker not found")

        val timeParts = headerMap["time"]?.split(Regex("\\s+")) ?: throw IllegalArgumentException("Time not found")
        // time      2016 11 06 10 30
        val timeStr = "${timeParts[0]}-${timeParts[1].padStart(2, '0')}-${timeParts[2].padStart(2, '0')}T${timeParts[3].padStart(2, '0')}:${timeParts[4].padStart(2, '0')}"
        val time = LocalDateTime.parse(timeStr)

        val ncellParts = headerMap["ncell"]?.split(Regex("\\s+")) ?: throw IllegalArgumentException("ncell not found")
        val ncellX = ncellParts[0].toInt()
        val ncellY = ncellParts[1].toInt()

        val header = Srd3Header(
            domain = headerMap["domain"] ?: "",
            time = time,
            ncellX = ncellX,
            ncellY = ncellY,
            nodata = headerMap["nodata"]?.toInt() ?: 126,
            offset = headerMap["offset"]?.toInt() ?: 64,
            start = headerMap["start"]?.toDouble() ?: 0.0,
            slope = headerMap["slope"]?.toDouble() ?: 1.0
        )

        // The data part starts at dataStartIndex. It's multi-line ASCII.
        // We join lines back but be careful with EOLs if they are part of the data.
        // Actually the spec says "Each pixel in the raster matrix is coded in 8-bit ASCII coding."
        // And "End-of-line is denoted with ASCII 'LF'".
        // The data is basically a sequence of characters.
        
        val dataString = lines.subList(dataStartIndex, lines.size).joinToString("")
        val dataBytes = dataString.toByteArray(Charsets.US_ASCII)

        return Pair(header, dataBytes)
    }
}
