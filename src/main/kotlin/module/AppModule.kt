package org.delcom.module

import org.delcom.repositories.IPahlawanRepository
import org.delcom.repositories.IPlantRepository
import org.delcom.repositories.PahlawanRepository
import org.delcom.repositories.PlantRepository
import org.delcom.services.PahlawanService
import org.delcom.services.PlantService
import org.delcom.services.ProfileService
import org.koin.dsl.module

val appModule = module {
    // Pahlawan Repository
    // Mendaftarkan interface IPahlawanRepository dengan implementasi PahlawanRepository
    single<IPahlawanRepository> {
        PahlawanRepository()
    }

    // Pahlawan Service
    // Mengambil (get()) IPahlawanRepository yang sudah didaftarkan di atas
    single {
        PahlawanService(get())
    }

    // Plant Repository
    // Mendaftarkan interface IPlantRepository dengan implementasi PlantRepository
    single<IPlantRepository> {
        PlantRepository()
    }

    // Plant Service
    // Mengambil (get()) IPlantRepository yang sudah didaftarkan di atas
    single {
        PlantService(get())
    }

    // Profile Service
    // Layanan untuk mengelola data profil pengguna/mahasiswa
    single {
        ProfileService()
    }
}