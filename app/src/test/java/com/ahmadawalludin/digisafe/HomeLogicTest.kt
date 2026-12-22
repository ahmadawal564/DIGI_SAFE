package com.ahmadawalludin.digisafe

import com.ahmadawalludin.digisafe.ui.home.HomeLogic
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeLogicTest {

    @Test
    fun percent() {
        assertEquals(30, HomeLogic.percent(6, 20))
        assertEquals(0, HomeLogic.percent(0, 20))
        assertEquals(100, HomeLogic.percent(20, 20))
        assertEquals(0, HomeLogic.percent(5, 0))
        assertEquals(100, HomeLogic.percent(25, 20))
        assertEquals(0, HomeLogic.percent(-3, 20))
        assertEquals(33, HomeLogic.percent(1, 3))
    }

    @Test
    fun firstName() {
        assertEquals("Ahmad", HomeLogic.firstName("ahmad awalludin"))
        assertEquals("Awal", HomeLogic.firstName("awal.dev"))
        assertEquals("Budi", HomeLogic.firstName("  Budi  "))
        assertEquals("Siti", HomeLogic.firstName("siti_nur"))
        assertEquals("", HomeLogic.firstName(""))
        assertEquals("", HomeLogic.firstName(null))
        assertEquals("", HomeLogic.firstName(" . "))
    }
}
