package org.pam_tema13_rencana_wisata_lampung.project

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PlanValidationTest {
    @Test
    fun emptyTitleIsRejected() {
        assertEquals(
            PlanValidationError.TITLE_REQUIRED,
            PlanValidation.validate("", "2026-12-10", destinationExists = true),
        )
    }

    @Test
    fun whitespaceTitleIsRejected() {
        assertEquals(
            PlanValidationError.TITLE_REQUIRED,
            PlanValidation.validate("   ", "2026-12-10", destinationExists = true),
        )
    }

    @Test
    fun missingDateIsRejected() {
        assertEquals(
            PlanValidationError.DATE_INVALID,
            PlanValidation.validate("Liburan", "", destinationExists = true),
        )
    }

    @Test
    fun dateMustUseIsoFormat() {
        assertFalse(PlanValidation.isValidDate("10/12/2026"))
        assertFalse(PlanValidation.isValidDate("2026-2-03"))
    }

    @Test
    fun leapDayIsValidInLeapYear() {
        assertTrue(PlanValidation.isValidDate("2024-02-29"))
    }

    @Test
    fun leapDayIsRejectedInCommonYear() {
        assertFalse(PlanValidation.isValidDate("2025-02-29"))
    }

    @Test
    fun centuryYearMustBeDivisibleByFourHundredToBeLeapYear() {
        assertFalse(PlanValidation.isValidDate("1900-02-29"))
        assertTrue(PlanValidation.isValidDate("2000-02-29"))
    }

    @Test
    fun monthOutsideRangeIsRejected() {
        assertFalse(PlanValidation.isValidDate("2026-13-01"))
        assertFalse(PlanValidation.isValidDate("2026-00-01"))
    }

    @Test
    fun dayOutsideMonthRangeIsRejected() {
        assertFalse(PlanValidation.isValidDate("2026-04-31"))
        assertFalse(PlanValidation.isValidDate("2026-01-00"))
    }

    @Test
    fun validPlanInputPasses() {
        assertNull(PlanValidation.validate("Liburan ke Pahawang", "2026-12-10", destinationExists = true))
    }

    @Test
    fun unknownDestinationIsRejected() {
        assertEquals(
            PlanValidationError.DESTINATION_REQUIRED,
            PlanValidation.validate("Liburan", "2026-12-10", destinationExists = false),
        )
    }
}
