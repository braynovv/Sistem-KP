package com.sistemkp.domain.property

import com.sistemkp.domain.Result
import com.sistemkp.domain.validator.BerkasValidator
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.property.Arb
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll

/**
 * Property 17: MIME Type Whitelist
 *
 * Validates: Requirements R7.2, R7.3
 */
class MimeTypeWhitelistTest : FunSpec({
    test("Property 17: allowed MIME types always pass validation") {
        val allowedMimes = listOf("application/pdf", "image/jpeg", "image/png")
        checkAll(Arb.element(allowedMimes)) { mime ->
            BerkasValidator.validateMime(mime) shouldBe Result.Success(Unit)
        }
    }

    test("Property 17: disallowed MIME types always fail validation") {
        val disallowedMimes = listOf("text/plain", "video/mp4", "application/zip", "image/gif", "application/octet-stream")
        checkAll(Arb.element(disallowedMimes)) { mime ->
            BerkasValidator.validateMime(mime).shouldBeInstanceOf<Result.Error>()
        }
    }

    test("Property 17: arbitrary strings not in whitelist fail validation") {
        checkAll(Arb.string(1, 50)) { mime ->
            if (mime !in BerkasValidator.ALLOWED_MIME_TYPES) {
                BerkasValidator.validateMime(mime).shouldBeInstanceOf<Result.Error>()
            }
        }
    }
})
