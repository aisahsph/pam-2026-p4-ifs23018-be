package org.delcom.services

import io.ktor.http.*
import io.ktor.http.content.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.util.cio.*
import io.ktor.utils.io.*
import org.delcom.data.AppException
import org.delcom.data.DataResponse
import org.delcom.data.PahlawanRequest
import org.delcom.helpers.ValidatorHelper
import org.delcom.repositories.IPahlawanRepository
import java.io.File
import java.util.*

class PahlawanService(private val pahlawanRepository: IPahlawanRepository) {

    // Mengambil semua data pahlawan
    suspend fun getAllPahlawans(call: ApplicationCall) {
        val search = call.request.queryParameters["search"] ?: ""
        val pahlawans = pahlawanRepository.getPahlawans(search)

        val response = DataResponse(
            "success",
            "Berhasil mengambil daftar pahlawan nasional",
            mapOf(Pair("pahlawans", pahlawans))
        )
        call.respond(response)
    }

    // Mengambil data pahlawan berdasarkan id
    suspend fun getPahlawanById(call: ApplicationCall) {
        val id = call.parameters["id"]
            ?: throw AppException(400, "ID pahlawan tidak boleh kosong!")

        val pahlawan = pahlawanRepository.getPahlawanById(id)
            ?: throw AppException(404, "Data pahlawan tidak tersedia!")

        val response = DataResponse(
            "success",
            "Berhasil mengambil data pahlawan",
            mapOf(Pair("pahlawan", pahlawan))
        )
        call.respond(response)
    }

    // Ambil data request multipart (teks dan file)
    private suspend fun getPahlawanRequest(call: ApplicationCall): PahlawanRequest {
        val pahlawanReq = PahlawanRequest()
        val multipartData = call.receiveMultipart(formFieldLimit = 1024 * 1024 * 5)

        multipartData.forEachPart { part ->
            when (part) {
                is PartData.FormItem -> {
                    when (part.name) {
                        "nama" -> pahlawanReq.nama = part.value.trim()
                        "asalDaerah" -> pahlawanReq.asalDaerah = part.value
                        "deskripsi" -> pahlawanReq.deskripsi = part.value
                        "perjuanganUtama" -> pahlawanReq.perjuanganUtama = part.value
                        "masaHidup" -> pahlawanReq.masaHidup = part.value
                    }
                }

                is PartData.FileItem -> {
                    val ext = part.originalFileName?.substringAfterLast('.', "")
                        ?.let { if (it.isNotEmpty()) ".$it" else "" } ?: ""

                    val fileName = UUID.randomUUID().toString() + ext
                    val filePath = "uploads/pahlawan/$fileName"

                    val file = File(filePath)
                    file.parentFile.mkdirs()

                    part.provider().copyAndClose(file.writeChannel())
                    pahlawanReq.pathGambar = filePath
                }
                else -> {}
            }
            part.dispose()
        }
        return pahlawanReq
    }

    // Validasi input data pahlawan
    private fun validatePahlawanRequest(pahlawanReq: PahlawanRequest) {
        val validatorHelper = ValidatorHelper(pahlawanReq.toMap())
        validatorHelper.required("nama", "Nama pahlawan tidak boleh kosong")
        validatorHelper.required("asalDaerah", "Asal daerah tidak boleh kosong")
        validatorHelper.required("deskripsi", "Deskripsi tidak boleh kosong")
        validatorHelper.required("perjuanganUtama", "Perjuangan utama tidak boleh kosong")
        validatorHelper.required("masaHidup", "Masa hidup tidak boleh kosong")
        validatorHelper.required("pathGambar", "Gambar pahlawan harus diunggah")
        validatorHelper.validate()

        val file = File(pahlawanReq.pathGambar)
        if (!file.exists()) {
            throw AppException(400, "Gagal mengunggah gambar pahlawan!")
        }
    }

    // Menambahkan pahlawan baru
    suspend fun createPahlawan(call: ApplicationCall) {
        val pahlawanReq = getPahlawanRequest(call)
        validatePahlawanRequest(pahlawanReq)

        // Periksa duplikasi nama
        val existPahlawan = pahlawanRepository.getPahlawanByName(pahlawanReq.nama)
        if (existPahlawan != null) {
            File(pahlawanReq.pathGambar).delete()
            throw AppException(409, "Pahlawan dengan nama ini sudah terdaftar!")
        }

        val pahlawanId = pahlawanRepository.addPahlawan(pahlawanReq.toEntity())

        val response = DataResponse(
            "success",
            "Berhasil menambahkan data pahlawan nasional",
            mapOf(Pair("pahlawanId", pahlawanId))
        )
        call.respond(response)
    }

    // Mengubah data pahlawan
    suspend fun updatePahlawan(call: ApplicationCall) {
        val id = call.parameters["id"]
            ?: throw AppException(400, "ID pahlawan tidak boleh kosong!")

        val oldPahlawan = pahlawanRepository.getPahlawanById(id)
            ?: throw AppException(404, "Data pahlawan tidak tersedia!")

        val pahlawanReq = getPahlawanRequest(call)

        // Gunakan gambar lama jika tidak ada unggahan baru
        if (pahlawanReq.pathGambar.isEmpty()) {
            pahlawanReq.pathGambar = oldPahlawan.pathGambar
        }

        validatePahlawanRequest(pahlawanReq)

        // Hapus gambar lama jika ada pergantian file
        if (pahlawanReq.pathGambar != oldPahlawan.pathGambar) {
            val oldFile = File(oldPahlawan.pathGambar)
            if (oldFile.exists()) oldFile.delete()
        }

        val isUpdated = pahlawanRepository.updatePahlawan(id, pahlawanReq.toEntity())
        if (!isUpdated) throw AppException(400, "Gagal memperbarui data pahlawan!")

        call.respond(DataResponse("success", "Berhasil mengubah data pahlawan", null))
    }

    // Menghapus data pahlawan dan filenya
    suspend fun deletePahlawan(call: ApplicationCall) {
        val id = call.parameters["id"]
            ?: throw AppException(400, "ID pahlawan tidak boleh kosong!")

        val pahlawan = pahlawanRepository.getPahlawanById(id)
            ?: throw AppException(404, "Data pahlawan tidak tersedia!")

        val file = File(pahlawan.pathGambar)
        val isDeleted = pahlawanRepository.removePahlawan(id)

        if (!isDeleted) throw AppException(400, "Gagal menghapus data pahlawan!")
        if (file.exists()) file.delete()

        call.respond(DataResponse("success", "Berhasil menghapus data pahlawan", null))
    }

    // Menampilkan gambar pahlawan
    suspend fun getPahlawanImage(call: ApplicationCall) {
        val id = call.parameters["id"] ?: return call.respond(HttpStatusCode.BadRequest)
        val pahlawan = pahlawanRepository.getPahlawanById(id) ?: return call.respond(HttpStatusCode.NotFound)

        val file = File(pahlawan.pathGambar)
        if (!file.exists()) return call.respond(HttpStatusCode.NotFound)

        call.respondFile(file)
    }
}