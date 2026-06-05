package com.sistemkp.domain.model

// Peran
//
// Catatan terminologi role Dosen (lihat juga subseksi "Terminologi Role Dosen"
// pada Components and Interfaces → Domain Layer):
// - `Role.DOSEN` adalah peran fungsional bagi pengguna Dosen biasa (non-Koordinator).
// - `Role.KOORDINATOR` adalah peran fungsional bagi Dosen yang ditandai
//   `isKoordinator = true` pada record `Dosen`. Koordinator BUKAN entity terpisah,
//   melainkan Dosen dengan flag tambahan.
// - "Dosbing" (Dosen Pembimbing) BUKAN nilai `Role`. Dosbing adalah peran
//   relasional yang diturunkan dari record `PlottingDosbing` pada permohonan,
//   bukan dari field `role`.
enum class Role { MAHASISWA, DOSEN, KOORDINATOR, TENDIK, ADMIN }
