package com.lazycoder.expensemonitor.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class DashboardWidgetTest {

    @Test
    fun aSavedChoiceIsReadBackAndAnythingElseIsTheDefault() {
        DashboardWidget.entries.forEach { assertEquals(it, DashboardWidget.fromId(it.name)) }
        assertEquals(DashboardWidget.SPENDING_PACE, DashboardWidget.fromId(null))
        assertEquals(DashboardWidget.SPENDING_PACE, DashboardWidget.fromId("removed"))
    }
}
