package com.sistemkp.domain.property

import com.sistemkp.domain.Result
import com.sistemkp.domain.validator.BerkasValidator
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.property.Arb
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll

/**
 * Property 18: Berkas Size Limit
 *
 * Validates: Requirements R7.4
 */
class BerkasSizeLimitTest : FunSpec({
    val maxSize = BerkasValidator.MAX_SIZE_BYTES

    test("Property 18: size <= 5MB always passes") {
        checkAll(Arb.long(0L, maxSize)) { size ->
            BerkasValidator.validateSize(size) shouldBe Result.Success(Unit)
        }
    }

    test("Property 18: size > 5MB always fails") {
        checkAll(Arb.long(maxSize + 1, maxSize * 2)) { size ->
            BerkasValidator.validateSize(size).shouldBeInstanceOf<Result.Error>()
        }
    }

    test("Property 18: exactly 5MB passes") {
        BerkasValidator.validateSize(maxSize) shouldBe Result.Success(Unit)
    }

    test("Property 18: 5MB + 1 byte fails") {
        BerkasValidator.validateSize(maxSize + 1).shouldBeInstanceOf<Result.Error>()
    }
})
