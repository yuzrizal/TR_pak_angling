package siasat.viewmodel;

import siasat.dao.KstDao;
import siasat.dao.MahasiswaDao;
import siasat.dao.TugasDao;
import siasat.model.KstDetail;
import siasat.model.Mahasiswa;
import siasat.model.PengumpulanTugas;
import siasat.model.Tugas;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class PenilaianViewModel {

    private final KstDao kstDao = new KstDao();
    private final TugasDao tugasDao = new TugasDao();
    private final MahasiswaDao mahasiswaDao = new MahasiswaDao();

    public List<Mahasiswa> getMahasiswaByDosen(String nidn) throws SQLException {
        return mahasiswaDao.findByDosen(nidn);
    }

    public List<KstDetail> getPesertaJadwal(int idJadwal) throws SQLException {
        return kstDao.findDetailsByJadwal(idJadwal);
    }

    public boolean simpanNilaiAkhir(int idKstDetail, Double nilaiAngka) throws SQLException {
        return kstDao.updateNilaiAngka(idKstDetail, nilaiAngka);
    }

    public List<Tugas> getTugasByDosen(String nidn) throws SQLException {
        return tugasDao.findByDosen(nidn);
    }

    public List<Tugas> getTugasByMahasiswa(String nim) throws SQLException {
        return tugasDao.findByMahasiswa(nim);
    }

    public boolean tambahTugas(Tugas tugas) throws SQLException {
        return tugasDao.insert(tugas);
    }

    public boolean hapusTugas(int idTugas) throws SQLException {
        return tugasDao.delete(idTugas);
    }

    public List<PengumpulanTugas> getPengumpulanByNim(String nim) throws SQLException {
        return tugasDao.findPengumpulanByNim(nim);
    }

    public List<PengumpulanTugas> getPengumpulanByTugas(int idTugas) throws SQLException {
        return tugasDao.findPengumpulanByTugas(idTugas);
    }

    public boolean simpanNilaiTugas(int idPengumpulan, Double nilaiTugas) throws SQLException {
        return tugasDao.updateNilaiTugas(idPengumpulan, nilaiTugas);
    }

    public String kumpulkanTugas(String nim, int idTugas, String jawaban) throws SQLException {
        Tugas tugas = tugasDao.findById(idTugas);
        if (tugas == null) {
            return "Tugas tidak ditemukan.";
        }
        KstDetail detail = kstDao.findDetailByNimAndJadwal(nim, tugas.getIdJadwal());
        if (detail == null) {
            return "Anda tidak terdaftar pada kelas mata kuliah untuk tugas ini.";
        }
        PengumpulanTugas existing = tugasDao.findPengumpulanByTugasAndDetail(idTugas, detail.getIdKstDetail());
        if (existing != null) {
            existing.setJawaban(jawaban);
            existing.setWaktuKumpul(LocalDateTime.now());
            tugasDao.updatePengumpulan(existing);
        } else {
            PengumpulanTugas pt = new PengumpulanTugas();
            pt.setIdTugas(idTugas);
            pt.setIdKstDetail(detail.getIdKstDetail());
            pt.setWaktuKumpul(LocalDateTime.now());
            pt.setJawaban(jawaban);
            tugasDao.insertPengumpulan(pt);
        }
        return null;
    }
}
