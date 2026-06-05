package com.sistemkp.domain.model

import kotlinx.datetime.Instant

/**
 * Keputusan plotting Dosen Pembimbing oleh Koordinator KP.
 *
 * Invariant: [dosbingUtamaId] harus berbeda dari [dosbingPendampingId].
 * Pelanggaran melempar [IllegalArgumentException].
 *
 * Validates: Requirement 11.5
 */
data class PlottingDosbing(
    val dosbingUtamaId: String,
    val dosbingPendampingId: String,
    val plottedAt: Instant
) {
    init {
        require(dosbingUtamaId != dosbingPendampingId) { "Dosbing Utama ≠ Dosbing Pendamping" }
    }
}
