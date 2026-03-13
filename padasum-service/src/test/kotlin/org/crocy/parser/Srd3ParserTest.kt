package org.crocy.parser

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

class Srd3ParserTest {

    @Test
    fun testParse() {
        val content = """
            SRD-3
            domain    SI0
            nrc       2
            rc        SI1 SI2
            time      2026 02 07 21 45
            fdim      2
            ncell     4 3
            cellsize  1.0 1.0
            nodata    126
            offset    64
            start     -8.0
            slope     2.0
            DATA
            ABCD
            EFGH
            IJKL
        """.trimIndent()

        val parser = Srd3Parser()
        val (header, data) = parser.parse(content)

        assertEquals("SI0", header.domain)
        assertEquals(LocalDateTime.of(2026, 2, 7, 21, 45), header.time)
        assertEquals(4, header.ncellX)
        assertEquals(3, header.ncellY)
        assertEquals(126, header.nodata)
        assertEquals(64, header.offset)
        assertEquals(-8.0, header.start)
        assertEquals(2.0, header.slope)
        
        // Data is ABCD + EFGH + IJKL (newlines stripped in joinToString(""))
        // Total 12 chars
        assertEquals(12, data.size)
        assertEquals('A'.toByte(), data[0])
        assertEquals('L'.toByte(), data[11])
    }
}
