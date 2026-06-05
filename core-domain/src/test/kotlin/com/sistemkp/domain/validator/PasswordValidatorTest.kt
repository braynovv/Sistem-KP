package com.sistemkp.domain.validator

import com.sistemkp.domain.Result
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class PasswordValidatorTest : FunSpec({
    test("password with 8 chars returns Success") {
        PasswordValidator.validate("12345678") shouldBe Result.Success(Unit)
    }
    test("password with more than 8 chars returns Success") {
        PasswordValidator.validate("password123") shouldBe Result.Success(Unit)
    }
    test("password with 7 chars returns Error") {
        PasswordValidator.validate("1234567").shouldBeInstanceOf<Result.Error>()
    }
    test("empty password returns Error") {
        PasswordValidator.validate("").shouldBeInstanceOf<Result.Error>()
    }
})
