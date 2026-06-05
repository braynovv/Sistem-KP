@file:Suppress("RESULT_CLASS_WITH_NULLABLE_OPERATOR")

package com.sistemkp.domain

/**
 * Wrapper hasil operasi domain yang menggantikan `kotlin.Result` bawaan.
 *
 * Tiga state:
 * - [Success] — operasi berhasil; membawa nilai [T].
 * - [Error]   — operasi gagal; membawa [AppError] yang mendeskripsikan kegagalan.
 * - [Loading] — operasi sedang berjalan (opsional; berguna untuk StateFlow di ViewModel).
 *
 * Nama kelas ini adalah `Result` dalam package `com.sistemkp.domain`. Karena
 * berada di package yang berbeda dari `kotlin.Result`, tidak ada konflik nama
 * selama kedua kelas tidak diimpor bersamaan dalam satu file. Gunakan import
 * eksplisit `com.sistemkp.domain.Result` bila diperlukan.
 *
 * Contoh penggunaan:
 * ```kotlin
 * val result: Result<User> = loginUseCase(email, password)
 * result
 *     .onSuccess { user -> navigateToDashboard(user) }
 *     .onError   { error -> showError(error.message) }
 * ```
 */
sealed class Result<out T> {

    /** Operasi berhasil; [value] adalah data yang dikembalikan. */
    data class Success<T>(val value: T) : Result<T>()

    /** Operasi gagal; [cause] mendeskripsikan jenis dan pesan kegagalan. */
    data class Error(val cause: AppError) : Result<Nothing>()

    /**
     * Operasi sedang berjalan.
     * Digunakan sebagai nilai awal [kotlinx.coroutines.flow.StateFlow] di
     * ViewModel sebelum hasil pertama tiba.
     */
    data object Loading : Result<Nothing>()
}

// =============================================================================
// Extension functions — ergonomic API
// =============================================================================

/**
 * Menjalankan [action] jika `this` adalah [Result.Success], lalu mengembalikan
 * `this` untuk chaining.
 */
inline fun <T> Result<T>.onSuccess(action: (T) -> Unit): Result<T> {
    if (this is Result.Success) action(value)
    return this
}

/**
 * Menjalankan [action] jika `this` adalah [Result.Error], lalu mengembalikan
 * `this` untuk chaining.
 */
inline fun <T> Result<T>.onError(action: (AppError) -> Unit): Result<T> {
    if (this is Result.Error) action(cause)
    return this
}

/**
 * Alias untuk [onError] agar konsisten dengan konvensi Kotlin stdlib.
 */
inline fun <T> Result<T>.onFailure(action: (AppError) -> Unit): Result<T> = onError(action)

/**
 * Mentransformasi nilai [Result.Success] menggunakan [transform].
 * [Result.Error] dan [Result.Loading] diteruskan tanpa perubahan.
 */
inline fun <T, R> Result<T>.map(transform: (T) -> R): Result<R> = when (this) {
    is Result.Success -> Result.Success(transform(value))
    is Result.Error   -> this
    is Result.Loading -> this
}

/**
 * Mengembalikan nilai jika [Result.Success], atau `null` untuk state lainnya.
 */
fun <T> Result<T>.getOrNull(): T? = (this as? Result.Success)?.value

/**
 * Mengembalikan nilai jika [Result.Success], atau melempar [IllegalStateException]
 * yang membungkus pesan [AppError] untuk state [Result.Error], atau melempar
 * [IllegalStateException] dengan pesan "Result is still Loading" untuk [Result.Loading].
 */
fun <T> Result<T>.getOrThrow(): T = when (this) {
    is Result.Success -> value
    is Result.Error   -> throw IllegalStateException(cause.message)
    is Result.Loading -> throw IllegalStateException("Result is still Loading")
}

/**
 * Mengembalikan `true` jika `this` adalah [Result.Success].
 */
val <T> Result<T>.isSuccess: Boolean get() = this is Result.Success

/**
 * Mengembalikan `true` jika `this` adalah [Result.Error].
 */
val <T> Result<T>.isError: Boolean get() = this is Result.Error

/**
 * Mengembalikan `true` jika `this` adalah [Result.Loading].
 */
val <T> Result<T>.isLoading: Boolean get() = this is Result.Loading
