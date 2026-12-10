FCREATE DATABASE IF NOT EXISTS siasat;
USE siasat;

CREATE TABLE IF NOT EXISTS fakultas (
    id_fakultas INT AUTO_INCREMENT PRIMARY KEY,
    nama_fakultas VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS prodi (
    id_prodi INT AUTO_INCREMENT PRIMARY KEY,
    id_fakultas INT NOT NULL,
    nama_prodi VARCHAR(100) NOT NULL,
    jenjang VARCHAR(20) NOT NULL,
    CONSTRAINT fk_prodi_fakultas FOREIGN KEY (id_fakultas) REFERENCES fakultas(id_fakultas) ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS mata_kuliah (
    kode_mk VARCHAR(20) PRIMARY KEY,
    id_prodi INT NOT NULL,
    nama_mk VARCHAR(120) NOT NULL,
    sks INT NOT NULL,
    semester INT NOT NULL,
    CONSTRAINT fk_mk_prodi FOREIGN KEY (id_prodi) REFERENCES prodi(id_prodi) ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS dosen (
    nidn VARCHAR(20) PRIMARY KEY,
    id_prodi INT NOT NULL,
    nama VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    CONSTRAINT fk_dosen_prodi FOREIGN KEY (id_prodi) REFERENCES prodi(id_prodi) ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS mahasiswa (
    nim VARCHAR(20) PRIMARY KEY,
    id_prodi INT NOT NULL,
    nama VARCHAR(100) NOT NULL,
    angkatan INT NOT NULL,
    email VARCHAR(100),
    CONSTRAINT fk_mhs_prodi FOREIGN KEY (id_prodi) REFERENCES prodi(id_prodi) ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS periode_kuliah (
    id_periode INT AUTO_INCREMENT PRIMARY KEY,
    tahun_ajaran VARCHAR(20) NOT NULL,
    semester VARCHAR(20) NOT NULL,
    aktif BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS jadwal (
    id_jadwal INT AUTO_INCREMENT PRIMARY KEY,
    kode_mk VARCHAR(20) NOT NULL,
    nidn VARCHAR(20) NOT NULL,
    id_periode INT NOT NULL,
    kelas VARCHAR(10) NOT NULL,
    hari VARCHAR(20) NOT NULL,
    jam_mulai TIME NOT NULL,
    jam_selesai TIME NOT NULL,
    ruang VARCHAR(30) NOT NULL,
    kapasitas INT NOT NULL DEFAULT 40,
    CONSTRAINT fk_jadwal_mk FOREIGN KEY (kode_mk) REFERENCES mata_kuliah(kode_mk) ON UPDATE CASCADE,
    CONSTRAINT fk_jadwal_dosen FOREIGN KEY (nidn) REFERENCES dosen(nidn) ON UPDATE CASCADE,
    CONSTRAINT fk_jadwal_periode FOREIGN KEY (id_periode) REFERENCES periode_kuliah(id_periode) ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS users (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL,
    role VARCHAR(20) NOT NULL,
    nim VARCHAR(20) NULL,
    nidn VARCHAR(20) NULL,
    CONSTRAINT fk_users_mhs FOREIGN KEY (nim) REFERENCES mahasiswa(nim) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_users_dosen FOREIGN KEY (nidn) REFERENCES dosen(nidn) ON DELETE SET NULL ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS kst (
    id_kst INT AUTO_INCREMENT PRIMARY KEY,
    nim VARCHAR(20) NOT NULL,
    id_periode INT NOT NULL,
    tgl_isi DATE NOT NULL,
    CONSTRAINT fk_kst_mhs FOREIGN KEY (nim) REFERENCES mahasiswa(nim) ON UPDATE CASCADE,
    CONSTRAINT fk_kst_periode FOREIGN KEY (id_periode) REFERENCES periode_kuliah(id_periode) ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS kst_detail (
    id_kst_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_kst INT NOT NULL,
    id_jadwal INT NOT NULL,
    nilai_angka DECIMAL(5,2) NULL,
    CONSTRAINT fk_kstd_kst FOREIGN KEY (id_kst) REFERENCES kst(id_kst) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_kstd_jadwal FOREIGN KEY (id_jadwal) REFERENCES jadwal(id_jadwal) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS tugas (
    id_tugas INT AUTO_INCREMENT PRIMARY KEY,
    id_jadwal INT NOT NULL,
    judul VARCHAR(150) NOT NULL,
    deskripsi TEXT,
    batas_kumpul DATETIME NOT NULL,
    CONSTRAINT fk_tugas_jadwal FOREIGN KEY (id_jadwal) REFERENCES jadwal(id_jadwal) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS pengumpulan_tugas (
    id_pengumpulan INT AUTO_INCREMENT PRIMARY KEY,
    id_tugas INT NOT NULL,
    id_kst_detail INT NOT NULL,
    waktu_kumpul DATETIME NOT NULL,
    jawaban TEXT,
    nilai_tugas DECIMAL(5,2) NULL,
    CONSTRAINT fk_pt_tugas FOREIGN KEY (id_tugas) REFERENCES tugas(id_tugas) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_pt_kstd FOREIGN KEY (id_kst_detail) REFERENCES kst_detail(id_kst_detail) ON DELETE CASCADE ON UPDATE CASCADE
);

-- Data awal (seed) untuk pengujian
INSERT INTO fakultas (id_fakultas, nama_fakultas) VALUES
(1, 'Fakultas Teknologi Informasi');

INSERT INTO prodi (id_prodi, id_fakultas, nama_prodi, jenjang) VALUES
(1, 1, 'Teknik Informatika', 'S1'),
(2, 1, 'Sistem Informasi', 'S1');

INSERT INTO mata_kuliah (kode_mk, id_prodi, nama_mk, sks, semester) VALUES
('TI101', 1, 'Pemrograman Berorientasi Objek', 3, 3),
('TI102', 1, 'Basis Data', 3, 3),
('SI201', 2, 'Analisis Perancangan Sistem', 3, 4);

INSERT INTO dosen (nidn, id_prodi, nama, email) VALUES
('0610108901', 1, 'Dr. Angling Pratama', 'angling@uksw.edu');

INSERT INTO mahasiswa (nim, id_prodi, nama, angkatan, email) VALUES
('672023001', 1, 'Budi Santoso', 2023, '672023001@student.uksw.edu');

INSERT INTO periode_kuliah (id_periode, tahun_ajaran, semester, aktif) VALUES
(1, '2026/2027', 'Ganjil', TRUE);

INSERT INTO jadwal (id_jadwal, kode_mk, nidn, id_periode, kelas, hari, jam_mulai, jam_selesai, ruang, kapasitas) VALUES
(1, 'TI101', '0610108901', 1, 'A', 'Senin', '08:00:00', '10:30:00', 'FTI-301', 40),
(2, 'TI102', '0610108901', 1, 'B', 'Rabu', '10:30:00', '13:00:00', 'FTI-302', 40);

INSERT INTO users (username, password_hash, role, nim, nidn) VALUES
('admin', SHA2('admin123', 256), 'Admin', NULL, NULL),
('0610108901', SHA2('dosen123', 256), 'Dosen', NULL, '0610108901'),
('672023001', SHA2('mhs123', 256), 'Mahasiswa', '672023001', NULL);
