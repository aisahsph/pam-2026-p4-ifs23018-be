-- 1. Tabel Plants (Sudah ada, tetap dipertahankan)
CREATE TABLE IF NOT EXISTS plants (
                                      id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nama VARCHAR(100) NOT NULL,
    path_gambar VARCHAR(255) NOT NULL,
    deskripsi TEXT NOT NULL,
    manfaat TEXT NOT NULL,
    efek_samping TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

-- 2. Menambahkan Tabel Pahlawan
CREATE TABLE IF NOT EXISTS pahlawan (
                                        id UUID PRIMARY KEY DEFAULT gen_random_uuid(), -- ID unik otomatis
    nama VARCHAR(100) NOT NULL,
    path_gambar VARCHAR(255) NOT NULL, -- Lokasi file foto pahlawan di server
    asal_daerah VARCHAR(100) NOT NULL, -- Field khusus pahlawan
    deskripsi TEXT NOT NULL,
    perjuangan_utama TEXT NOT NULL, -- Field khusus pahlawan
    masa_hidup VARCHAR(100) NOT NULL, -- Field khusus pahlawan
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
    );