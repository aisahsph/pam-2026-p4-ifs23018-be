package org.delcom.repositories

import org.delcom.dao.PahlawanDAO
import org.delcom.entities.Pahlawan
import org.delcom.helpers.daoToModel
import org.delcom.helpers.suspendTransaction
import org.delcom.tables.PahlawanTable
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.lowerCase
import java.util.UUID

class PahlawanRepository : IPahlawanRepository {

    // Mengambil daftar pahlawan, bisa dengan pencarian nama
    override suspend fun getPahlawans(search: String): List<Pahlawan> = suspendTransaction {
        if (search.isBlank()) {
            PahlawanDAO.all()
                .orderBy(PahlawanTable.createdAt to SortOrder.DESC)
                .limit(20)
                .map(::daoToModel)
        } else {
            val keyword = "%${search.lowercase()}%"

            PahlawanDAO
                .find {
                    PahlawanTable.nama.lowerCase() like keyword
                }
                .orderBy(PahlawanTable.nama to SortOrder.ASC)
                .limit(20)
                .map(::daoToModel)
        }
    }

    // Mengambil satu pahlawan berdasarkan ID UUID
    override suspend fun getPahlawanById(id: String): Pahlawan? = suspendTransaction {
        PahlawanDAO
            .find { (PahlawanTable.id eq UUID.fromString(id)) }
            .limit(1)
            .map(::daoToModel)
            .firstOrNull()
    }

    // Mengambil satu pahlawan berdasarkan Nama Lengkap
    override suspend fun getPahlawanByName(name: String): Pahlawan? = suspendTransaction {
        PahlawanDAO
            .find { (PahlawanTable.nama eq name) }
            .limit(1)
            .map(::daoToModel)
            .firstOrNull()
    }

    // Menambahkan data pahlawan baru ke database
    override suspend fun addPahlawan(pahlawan: Pahlawan): String = suspendTransaction {
        val pahlawanDAO = PahlawanDAO.new {
            nama = pahlawan.nama
            asalDaerah = pahlawan.asalDaerah
            pathGambar = pahlawan.pathGambar
            deskripsi = pahlawan.deskripsi
            perjuanganUtama = pahlawan.perjuanganUtama
            masaHidup = pahlawan.masaHidup
            createdAt = pahlawan.createdAt
            updatedAt = pahlawan.updatedAt
        }

        pahlawanDAO.id.value.toString()
    }

    // Memperbarui data pahlawan yang sudah ada
    override suspend fun updatePahlawan(id: String, newPahlawan: Pahlawan): Boolean = suspendTransaction {
        val pahlawanDAO = PahlawanDAO
            .find { PahlawanTable.id eq UUID.fromString(id) }
            .limit(1)
            .firstOrNull()

        if (pahlawanDAO != null) {
            pahlawanDAO.nama = newPahlawan.nama
            pahlawanDAO.asalDaerah = newPahlawan.asalDaerah
            pahlawanDAO.pathGambar = newPahlawan.pathGambar
            pahlawanDAO.deskripsi = newPahlawan.deskripsi
            pahlawanDAO.perjuanganUtama = newPahlawan.perjuanganUtama
            pahlawanDAO.masaHidup = newPahlawan.masaHidup
            pahlawanDAO.updatedAt = newPahlawan.updatedAt
            true
        } else {
            false
        }
    }

    // Menghapus data pahlawan berdasarkan ID
    override suspend fun removePahlawan(id: String): Boolean = suspendTransaction {
        val rowsDeleted = PahlawanTable.deleteWhere {
            PahlawanTable.id eq UUID.fromString(id)
        }
        rowsDeleted == 1
    }
}