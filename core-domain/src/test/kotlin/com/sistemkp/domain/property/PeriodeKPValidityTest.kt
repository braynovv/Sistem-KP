package com.sistemkp.domain.property

import com.sistemkp.domain.model.PeriodeKP
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.checkAll
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/**
 * Property 11: Periode KP Validity
 *
 * Validates: Requirements R6.4
 */
class PeriodeKPValidityTest : FunSpec({
    test("Property 11: selesai > mulai always creates valid PeriodeKP") {
        checkAll(
            Arb.int(2020, 2030),  // year
            Arb.int(1, 12),       // month
            Arb.int(1, 28),       // day
            Arb.int(1, 90)        // offset days
        ) { year, month, day, offsetDays ->
            val mulai = LocalDate(year, month, day)
            val selesai = mulai.plus(offsetDays, DateTimeUnit.DAY)
            // Should not throw
            val periode = PeriodeKP(mulai, selesai)
            periode.mulai shouldBe mulai
            periode.selesai shouldBe selesai
        }
    }

    test("Property 11: selesai <= mulai throws IllegalArgumentException") {
        checkAll(
            Arb.int(2020, 2030),
            Arb.int(1, 12),
            Arb.int(1, 28)
        ) { year, month, day ->
            val date = LocalDate(year, month, day)
            shouldThrow<IllegalArgumentException> {
                PeriodeKP(date, date)  // same date — selesai not > mulai
            }
        }
    }
})
