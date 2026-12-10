package siasat.viewmodel;

import siasat.dao.JadwalDao;
import siasat.dao.KstDao;
import siasat.dao.PeriodeKuliahDao;
import siasat.model.Jadwal;
import siasat.model.Kst;
import siasat.model.KstDetail;
import siasat.model.PeriodeKuliah;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class KstViewModel {

    private final KstDao kstDao = new KstDao();
    private final JadwalDao jadwalDao = new JadwalDao();
    private final PeriodeKuliahDao periodeDao = new PeriodeKuliahDao();

    public Kst getOrCreateActiveKst(String nim) throws SQLException {
        PeriodeKuliah active = periodeDao.findActive();
        if (active == null) {
            throw new IllegalStateException("Tidak ada periode kuliah yang aktif.");
        }
        Kst kst = kstDao.findByNimAndPeriode(nim, active.getIdPeriode());
        if (kst == null) {
            kst = new Kst();
            kst.setNim(nim);
            kst.setIdPeriode(active.getIdPeriode());
            kst.setTglIsi(LocalDate.now());
            kstDao.insert(kst);
        }
        return kst;
    }

    public String ambilJadwal(String nim, int idJadwal) throws SQLException {
        Kst kst = getOrCreateActiveKst(nim);
        if (kstDao.existsDetail(kst.getIdKst(), idJadwal)) {
            return "Mata kuliah/jadwal ini sudah Anda ambil pada KRS.";
        }
        Jadwal jadwal = jadwalDao.findById(idJadwal);
        if (jadwal == null) {
            return "Jadwal tidak ditemukan.";
        }
        if (jadwal.getSisaKuota() <= 0) {
            return "Kuota kelas sudah penuh.";
        }
        List<KstDetail> krsAktif = kstDao.findDetailsByNimActivePeriode(nim);
        int totalSks = hitungTotalSks(krsAktif);
        if (totalSks + jadwal.getSks() > 24) {
            return "Total SKS melebihi batas maksimal 24 SKS.";
        }
        for (KstDetail kd : krsAktif) {
            if (kd.getKodeMk() != null && kd.getKodeMk().equalsIgnoreCase(jadwal.getKodeMk())) {
                return "Anda sudah mengambil mata kuliah " + jadwal.getNamaMk() + " pada kelas lain.";
            }
            if (isJadwalBentrok(kd, jadwal)) {
                return "Jadwal bentrok dengan mata kuliah " + kd.getNamaMk() + " (" + kd.getHari() + " " + kd.getJamFormatted() + ").";
            }
        }
        KstDetail detail = new KstDetail();
        detail.setIdKst(kst.getIdKst());
        detail.setIdJadwal(idJadwal);
        kstDao.insertDetail(detail);
        return null; // null berarti sukses
    }

    private boolean isJadwalBentrok(KstDetail kd, Jadwal jadwal) {
        if (kd.getHari() == null || jadwal.getHari() == null) {
            return false;
        }
        if (!kd.getHari().equalsIgnoreCase(jadwal.getHari())) {
            return false;
        }
        if (kd.getJamMulai() == null || kd.getJamSelesai() == null
                || jadwal.getJamMulai() == null || jadwal.getJamSelesai() == null) {
            return false;
        }
        return kd.getJamMulai().isBefore(jadwal.getJamSelesai())
                && jadwal.getJamMulai().isBefore(kd.getJamSelesai());
    }

    public boolean batalkanJadwal(String nim, int idJadwal) throws SQLException {
        PeriodeKuliah active = periodeDao.findActive();
        if (active == null) {
            return false;
        }
        Kst kst = kstDao.findByNimAndPeriode(nim, active.getIdPeriode());
        if (kst == null) {
            return false;
        }
        return kstDao.deleteDetailByKstAndJadwal(kst.getIdKst(), idJadwal);
    }

    public List<KstDetail> getKrsAktifMahasiswa(String nim) throws SQLException {
        return kstDao.findDetailsByNimActivePeriode(nim);
    }

    public List<KstDetail> getAllKstDetailsByNim(String nim) throws SQLException {
        return kstDao.findDetailsByNim(nim);
    }

    public int hitungTotalSks(List<KstDetail> details) {
        int total = 0;
        for (KstDetail kd : details) {
            total += kd.getSks();
        }
        return total;
    }

    public double hitungIpk(List<KstDetail> details) {
        double totalBobot = 0;
        int totalSks = 0;
        for (KstDetail kd : details) {
            if (kd.getNilaiAngka() != null && kd.getSks() > 0) {
                double bobot = konversiNilaiKeBobot(kd.getNilaiAngka());
                totalBobot += bobot * kd.getSks();
                totalSks += kd.getSks();
            }
        }
        return totalSks > 0 ? totalBobot / totalSks : 0.0;
    }

    public static double konversiNilaiKeBobot(double nilaiAngka) {
        if (nilaiAngka >= 85) return 4.0;
        if (nilaiAngka >= 80) return 3.7;
        if (nilaiAngka >= 75) return 3.3;
        if (nilaiAngka >= 70) return 3.0;
        if (nilaiAngka >= 65) return 2.7;
        if (nilaiAngka >= 60) return 2.3;
        if (nilaiAngka >= 55) return 2.0;
        if (nilaiAngka >= 40) return 1.0;
        return 0.0;
    }
}
