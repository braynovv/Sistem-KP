package com.sistemkp.domain.validator

import com.sistemkp.domain.Result
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class KuotaValidatorTest : FunSpec({
    test("kuota 1 returns Success") {
        KuotaValidator.validate(1) shouldBe Result.Success(Unit)
    }
    test("kuota 10 returns Success") {
        KuotaValidator.validate(10) shouldBe Result.Success(Unit)
    }
    test("kuota 0 returns Error") {
        KuotaValidator.validate(0).shouldBeInstanceOf<Result.Error>()
    }
    test("kuota negative returns Error") {
        KuotaValidator.validate(-1).shouldBeInstanceOf<Result.Error>()
    }
})
