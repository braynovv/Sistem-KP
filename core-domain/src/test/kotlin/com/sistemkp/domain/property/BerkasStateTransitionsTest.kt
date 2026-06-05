package com.sistemkp.domain.property

import com.sistemkp.domain.Result
import com.sistemkp.domain.model.StatusVerifikasi
import com.sistemkp.domain.statemachine.StatusVerifikasiStateMachine
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.property.Arb
import io.kotest.property.arbitrary.element
import io.kotest.property.checkAll

/**
 * Property 25: Berkas State Transitions
 *
 * Validates: Requirements R10.2, R10.3, R10.4, R10.5
 */
class BerkasStateTransitionsTest : FunSpec({
    test("Property 25: MENUNGGU can transition to DIVERIFIKASI, DITOLAK, REVISI") {
        val validTargets = listOf(StatusVerifikasi.DIVERIFIKASI, StatusVerifikasi.DITOLAK, StatusVerifikasi.REVISI)
        checkAll(Arb.element(validTargets)) { target ->
            StatusVerifikasiStateMachine.transition(StatusVerifikasi.MENUNGGU, target).shouldBeInstanceOf<Result.Success<*>>()
        }
    }

    test("Property 25: DIVERIFIKASI is terminal — no transitions allowed") {
        checkAll(Arb.element(StatusVerifikasi.entries)) { target ->
            StatusVerifikasiStateMachine.transition(StatusVerifikasi.DIVERIFIKASI, target).shouldBeInstanceOf<Result.Error>()
        }
    }

    test("Property 25: REVISI can only go back to MENUNGGU") {
        StatusVerifikasiStateMachine.transition(StatusVerifikasi.REVISI, StatusVerifikasi.MENUNGGU).shouldBeInstanceOf<Result.Success<*>>()
        StatusVerifikasiStateMachine.transition(StatusVerifikasi.REVISI, StatusVerifikasi.DIVERIFIKASI).shouldBeInstanceOf<Result.Error>()
    }

    test("Property 25: DITOLAK can only go back to MENUNGGU") {
        StatusVerifikasiStateMachine.transition(StatusVerifikasi.DITOLAK, StatusVerifikasi.MENUNGGU).shouldBeInstanceOf<Result.Success<*>>()
        StatusVerifikasiStateMachine.transition(StatusVerifikasi.DITOLAK, StatusVerifikasi.DIVERIFIKASI).shouldBeInstanceOf<Result.Error>()
    }
})
