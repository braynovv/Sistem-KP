package com.sistemkp.domain.model

/**
 * Referensi ke berkas fisik di Firebase Storage.
 *
 * @param storagePath Path kanonik dalam bucket, mis. "kp/{ownerId}/{permohonanId}/{uuid}.{ext}"
 * @param downloadUrl URL akses (tokenized) yang dihasilkan oleh Firebase Storage
 */
data class StorageRef(
    val storagePath: String,
    val downloadUrl: String
)
