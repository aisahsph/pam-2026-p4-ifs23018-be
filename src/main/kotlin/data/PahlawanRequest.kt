package org.delcom.data

import kotlinx.serialization.Serializable
import org.delcom.entities.Pahlawan

@Serializable
data class PahlawanRequest(
    var nama: String = "",
    var asalDaerah: String = "",
    var deskripsi: String = "",
    var perjuanganUtama: String = "",
    var masaHidup: String = "",
    var pathGambar: String = "",
) {
    // Mengubah data request menjadi Map untuk keperluan update atau logging
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "nama" to nama,
            "asalDaerah" to asalDaerah,
            "deskripsi" to deskripsi,
            "perjuanganUtama" to perjuanganUtama,
            "masaHidup" to masaHidup,
            "pathGambar" to pathGambar
        )
    }

    // Mengubah data request menjadi objek Entity Pahlawan
    fun toEntity(): Pahlawan {
        return Pahlawan(
            nama = nama,
            asalDaerah = asalDaerah,
            deskripsi = deskripsi,
            perjuanganUtama = perjuanganUtama,
            masaHidup = masaHidup,
            pathGambar = pathGambar,
        )
    }
}