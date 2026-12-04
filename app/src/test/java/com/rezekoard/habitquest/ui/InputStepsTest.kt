package com.rezekoard.habitquest.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class InputStepsTest {
    @Test fun dialWrapsAtBothEnds() {
        assertEquals(0, dialStep(23, 24, 1, forward = true))
        assertEquals(23, dialStep(0, 24, 1, forward = false))
        assertEquals(0, dialStep(55, 60, 5, forward = true))
        assertEquals(55, dialStep(0, 60, 5, forward = false))
    }

    @Test fun minutesTypedBetweenStepsSnapToTheNeighbouringStep() {
        assertEquals(10, dialStep(7, 60, 5, forward = true))
        assertEquals(5, dialStep(7, 60, 5, forward = false))
        assertEquals(0, dialStep(58, 60, 5, forward = true))
        assertEquals(0, dialStep(3, 60, 5, forward = false))
    }

    @Test fun quickAmountScalesWithTheTarget() {
        assertEquals(5, quickAmount(15))
        assertEquals(50, quickAmount(100))
        assertEquals(500, quickAmount(2_000))
        assertEquals(1_000, quickAmount(10_000))
    }
}
