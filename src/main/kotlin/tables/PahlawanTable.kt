package org.delcom.tables

import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.kotlin.datetime.timestamp

object PahlawanTable : UUIDTable("pahlawan") {
    // Nama pahlawan (contoh: "Tuanku Imam Bonjol")
    val nama = varchar("nama", 255)

    // Daerah asal (contoh: "Sumatera Barat")
    val asalDaerah = varchar("asal_daerah", 255)

    // Lokasi penyimpanan file gambar di server
    val pathGambar = varchar("path_gambar", 255)

    // Penjelasan detail mengenai sosok pahlawan
    val deskripsi = text("deskripsi")

    // Fokus utama perlawanan/perjuangan
    val perjuanganUtama = text("perjuangan_utama")

    // Rentang tahun hidup (contoh: "1772 - 1864")
    val masaHidup = varchar("masa_hidup", 100)

    // Audit data untuk mencatat waktu pembuatan dan pembaruan
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")
}