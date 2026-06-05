package com.sistemkp.domain.property

import com.sistemkp.domain.Result
import com.sistemkp.domain.model.StatusPermohonan
import com.sistemkp.domain.statemachine.StatusPermohonanStateMachine
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.property.Arb
import io.kotest.property.arbitrary.element
import io.kotest.property.checkAll

/**
 * Property 27: Status Monotonicity
 *
 * Validates: Requirements R10.6, R10.7, R11.4
 */
class StatusMonotonicityTest : FunSpec({
    test("Property 27: terminal states DITOLAK and SELESAI have no valid transitions") {
        val terminalStates = listOf(StatusPermohonan.DITOLAK, StatusPermohonan.SELESAI)
        checkAll(
            Arb.element(terminalStates),
            Arb.element(StatusPermohonan.entries)
        ) { terminal, target ->
            StatusPermohonanStateMachine.transition(terminal, target).shouldBeInstanceOf<Result.Error>()
        }
    }

    test("Property 27: each non-terminal state has at least one valid transition") {
        val nonTerminal = StatusPermohonan.entries.filter {
            it != StatusPermohonan.DITOLAK && it != StatusPermohonan.SELESAI
        }
        nonTerminal.forEach { state ->
            val transitions = StatusPermohonanStateMachine.legalTransitions[state]
            transitions shouldNotBe null
            transitions!!.size shouldBeGreaterThan 0
        }
    }

    test("Property 27: DIAJUKAN can only go to SEDANG_DIVERIFIKASI") {
        StatusPermohonanStateMachine.transition(StatusPermohonan.DIAJUKAN, StatusPermohonan.SEDANG_DIVERIFIKASI).shouldBeInstanceOf<Result.Success<*>>()
        StatusPermohonanStateMachine.transition(StatusPermohonan.DIAJUKAN, StatusPermohonan.SAH).shouldBeInstanceOf<Result.Error>()
        StatusPermohonanStateMachine.transition(StatusPermohonan.DIAJUKAN, StatusPermohonan.DITOLAK).shouldBeInstanceOf<Result.Error>()
    }
})
