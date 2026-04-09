package org.delcom

import io.github.cdimascio.dotenv.dotenv
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import org.delcom.module.appModule
import org.delcom.helpers.configureDatabases
import org.delcom.plugins.configureRouting
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun main(args: Array<String>) {
    // Memuat variabel dari file .env di root project
    val dotenv = dotenv {
        directory = "."
        ignoreIfMissing = false
    }

    // Mendaftarkan variabel .env ke System Property agar bisa dibaca oleh DatabaseFactory
    dotenv.entries().forEach {
        System.setProperty(it.key, it.value)
    }

    // Menjalankan Netty menggunakan konfigurasi dari application.yaml/conf
    EngineMain.main(args)
}

fun Application.module() {
    // Pengaturan CORS agar API bisa diakses dari berbagai host (misal: aplikasi mobile/web)
    install(CORS) {
        anyHost()
        allowHeader(io.ktor.http.HttpHeaders.ContentType)
        allowMethod(io.ktor.http.HttpMethod.Options)
        allowMethod(io.ktor.http.HttpMethod.Put)
        allowMethod(io.ktor.http.HttpMethod.Delete)
        allowMethod(io.ktor.http.HttpMethod.Patch)
    }

    // Konfigurasi JSON untuk pengiriman data API pahlawan
    install(ContentNegotiation) {
        json(
            Json {
                explicitNulls = false
                prettyPrint = true
                ignoreUnknownKeys = true
            }
        )
    }

    // Inisialisasi Koin untuk Dependency Injection (Repository & Service)
    install(Koin) {
        slf4jLogger()
        modules(appModule)
    }

    // Inisialisasi Database PostgreSQL dan pembuatan tabel PahlawanTable
    configureDatabases()

    // Registrasi endpoint API pahlawan nasional
    configureRouting()
}