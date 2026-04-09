package org.delcom.repositories

import org.delcom.entities.Pahlawan

interface IPahlawanRepository {
    // Mengambil semua data pahlawan atau mencari berdasarkan nama/deskripsi
    suspend fun getPahlawans(search: String): List<Pahlawan>

    // Mengambil data spesifik pahlawan berdasarkan ID (UUID String)
    suspend fun getPahlawanById(id: String): Pahlawan?

    // Mengambil data spesifik pahlawan berdasarkan Nama Lengkap
    suspend fun getPahlawanByName(name: String): Pahlawan?

    // Menambahkan pahlawan baru dan mengembalikan ID-nya
    suspend fun addPahlawan(pahlawan: Pahlawan): String

    // Memperbarui data pahlawan yang sudah ada
    suspend fun updatePahlawan(id: String, newPahlawan: Pahlawan): Boolean

    // Menghapus data pahlawan dari database
    suspend fun removePahlawan(id: String): Boolean
}