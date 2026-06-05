package com.sistemkp.domain.validator

import com.sistemkp.domain.Result
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class EmailValidatorTest : FunSpec({
    test("valid email returns Success") {
        EmailValidator.validate("user@example.com") shouldBe Result.Success(Unit)
    }
    test("blank email returns Error") {
        EmailValidator.validate("").shouldBeInstanceOf<Result.Error>()
    }
    test("email without @ returns Error") {
        EmailValidator.validate("userexample.com").shouldBeInstanceOf<Result.Error>()
    }
    test("email without domain returns Error") {
        EmailValidator.validate("user@").shouldBeInstanceOf<Result.Error>()
    }
    test("email with spaces returns Error") {
        EmailValidator.validate("user @example.com").shouldBeInstanceOf<Result.Error>()
    }
})
