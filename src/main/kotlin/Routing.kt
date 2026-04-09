package org.delcom.plugins

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.delcom.data.AppException
import org.delcom.data.ErrorResponse
import org.delcom.helpers.parseMessageToMap
import org.delcom.services.PahlawanService
import org.delcom.services.PlantService
import org.delcom.services.ProfileService
import org.koin.ktor.ext.inject

fun Application.configureRouting() {
    // Injeksi Service menggunakan Koin
    val pahlawanService: PahlawanService by inject()
    val plantService: PlantService by inject()
    val profileService: ProfileService by inject()

    install(StatusPages) {
        // Menangkap error kustom (AppException) dari logika bisnis
        exception<AppException> { call, cause ->
            val dataMap: Map<String, List<String>> = parseMessageToMap(cause.message)

            call.respond(
                status = HttpStatusCode.fromValue(cause.code),
                message = ErrorResponse(
                    status = "fail",
                    message = if (dataMap.isEmpty()) cause.message else "Data yang dikirimkan tidak valid!",
                    data = if (dataMap.isEmpty()) null else dataMap.toString()
                )
            )
        }

        // Menangkap error umum (500 Internal Server Error)
        exception<Throwable> { call, cause ->
            call.respond(
                status = HttpStatusCode.InternalServerError,
                message = ErrorResponse(
                    status = "error",
                    message = cause.message ?: "Terjadi kesalahan pada server",
                    data = ""
                )
            )
        }
    }

    routing {
        // Endpoint utama untuk mengecek status API
        get("/") {
            call.respondText("API Pahlawan Nasional telah berjalan. Dibuat oleh Aisah Sipahutar.")
        }

        // Kelompok Route untuk Data Pahlawan
        route("/pahlawan") {
            // GET /pahlawan?search=...
            get {
                pahlawanService.getAllPahlawans(call)
            }
            // POST /pahlawan (Multipart: data + gambar)
            post {
                pahlawanService.createPahlawan(call)
            }
            // GET /pahlawan/{id}
            get("/{id}") {
                pahlawanService.getPahlawanById(call)
            }
            // PUT /pahlawan/{id}
            put("/{id}") {
                pahlawanService.updatePahlawan(call)
            }
            // DELETE /pahlawan/{id}
            delete("/{id}") {
                pahlawanService.deletePahlawan(call)
            }
            // GET /pahlawan/{id}/image (Menampilkan gambar pahlawan)
            get("/{id}/image") {
                pahlawanService.getPahlawanImage(call)
            }
        }

        // Kelompok Route untuk Data Tumbuhan
        route("/plants") {
            // GET /plants?search=...
            get {
                plantService.getAllPlants(call)
            }
            // POST /plants (Multipart: data + gambar)
            post {
                plantService.createPlant(call)
            }
            // GET /plants/{id}
            get("/{id}") {
                plantService.getPlantById(call)
            }
            // PUT /plants/{id}
            put("/{id}") {
                plantService.updatePlant(call)
            }
            // DELETE /plants/{id}
            delete("/{id}") {
                plantService.deletePlant(call)
            }
            // GET /plants/{id}/image (Menampilkan gambar tumbuhan)
            get("/{id}/image") {
                plantService.getPlantImage(call)
            }
        }

        // Kelompok Route untuk Profil Pengguna
        route("/profile") {
            get {
                profileService.getProfile(call)
            }
            get("/photo") {
                profileService.getProfilePhoto(call)
            }
        }
    }
}