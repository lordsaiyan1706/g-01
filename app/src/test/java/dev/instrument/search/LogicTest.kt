package dev.instrument.search

import org.junit.Assert.assertEquals
import org.junit.Test

class LogicTest {

    @Test fun searchUrlEncodesQuery() {
        assertEquals("https://www.google.com/search?q=teenage+engineering+ep-133",
            GoogleActions.searchUrl("  teenage engineering ep-133 "))
        assertEquals("https://www.google.com/search?q=a%26b%3Dc%3F%23",
            GoogleActions.searchUrl("a&b=c?#"))
        assertEquals("https://www.google.com/search?q=%E6%9D%B1%E4%BA%AC",
            GoogleActions.searchUrl("東京"))
    }

    @Test fun layoutForWidth() {
        assertEquals(WidgetLayout.FULL, WidgetLayout.forWidth(0))
        assertEquals(WidgetLayout.COMPACT, WidgetLayout.forWidth(150))
        assertEquals(WidgetLayout.COMPACT, WidgetLayout.forWidth(249))
        assertEquals(WidgetLayout.MEDIUM, WidgetLayout.forWidth(250))
        assertEquals(WidgetLayout.MEDIUM, WidgetLayout.forWidth(339))
        assertEquals(WidgetLayout.FULL, WidgetLayout.forWidth(340))
        assertEquals(WidgetLayout.FULL, WidgetLayout.forWidth(480))
    }
}
