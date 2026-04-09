package org.delcom.dao

import org.delcom.tables.PahlawanTable
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.dao.Entity
import org.jetbrains.exposed.dao.EntityClass
import java.util.UUID

class PahlawanDAO(id: EntityID<UUID>) : Entity<UUID>(id) {
    companion object : EntityClass<UUID, PahlawanDAO>(PahlawanTable)

    // Properti ini disesuaikan dengan data pahlawan nasional
    var nama by PahlawanTable.nama
    var asalDaerah by PahlawanTable.asalDaerah
    var pathGambar by PahlawanTable.pathGambar
    var deskripsi by PahlawanTable.deskripsi
    var perjuanganUtama by PahlawanTable.perjuanganUtama
    var masaHidup by PahlawanTable.masaHidup

    // Kolom audit (opsional, pastikan ada di PahlawanTable)
    var createdAt by PahlawanTable.createdAt
    var updatedAt by PahlawanTable.updatedAt
}