package org.delcom.helpers

import kotlinx.coroutines.Dispatchers
import org.delcom.dao.PahlawanDAO
import org.delcom.dao.PlantDAO
import org.delcom.entities.Pahlawan
import org.delcom.entities.Plant
import org.jetbrains.exposed.sql.Transaction
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

/**
 * Menjalankan transaksi database di thread Dispatchers.IO (Background Thread)
 */
suspend fun <T> suspendTransaction(block: Transaction.() -> T): T =
    newSuspendedTransaction(Dispatchers.IO, statement = block)

/**
 * Mengonversi objek PahlawanDAO (Database Entity) menjadi model Pahlawan (Plain Kotlin Object)
 * untuk mempermudah manipulasi data di level aplikasi.
 */
fun daoToModel(dao: PahlawanDAO) = Pahlawan(
    id = dao.id.value.toString(),
    nama = dao.nama,
    asalDaerah = dao.asalDaerah,
    pathGambar = dao.pathGambar,
    deskripsi = dao.deskripsi,
    perjuanganUtama = dao.perjuanganUtama,
    masaHidup = dao.masaHidup,
    createdAt = dao.createdAt,
    updatedAt = dao.updatedAt
)

/**
 * Mengonversi objek PlantDAO (Database Entity) menjadi model Plant (Plain Kotlin Object)
 * untuk mempermudah manipulasi data di level aplikasi.
 */
fun daoToModel(dao: PlantDAO) = Plant(
    id = dao.id.value.toString(),
    nama = dao.nama,
    pathGambar = dao.pathGambar,
    deskripsi = dao.deskripsi,
    manfaat = dao.manfaat,
    efekSamping = dao.efekSamping,
    createdAt = dao.createdAt,
    updatedAt = dao.updatedAt
)