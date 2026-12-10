package siasat.viewmodel;

import siasat.dao.JadwalDao;
import siasat.dao.MataKuliahDao;
import siasat.dao.PeriodeKuliahDao;
import siasat.model.Jadwal;
import siasat.model.MataKuliah;
import siasat.model.PeriodeKuliah;

import java.sql.SQLException;
import java.util.List;

public class JadwalViewModel {

    private final JadwalDao jadwalDao = new JadwalDao();
    private final PeriodeKuliahDao periodeDao = new PeriodeKuliahDao();
    private final MataKuliahDao mataKuliahDao = new MataKuliahDao();

    public List<Jadwal> getAllJadwal() throws SQLException {
        return jadwalDao.findAll();
    }

    public List<Jadwal> searchJadwal(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return jadwalDao.findAll();
        }
        return jadwalDao.search(keyword.trim());
    }

    public List<Jadwal> getJadwalAktif() throws SQLException {
        return jadwalDao.findByActivePeriode();
    }

    public List<Jadwal> getJadwalByDosen(String nidn) throws SQLException {
        return jadwalDao.findByDosen(nidn);
    }

    public List<Jadwal> getJadwalByDosenAndPeriode(String nidn, int idPeriode) throws SQLException {
        return jadwalDao.findByDosenAndPeriode(nidn, idPeriode);
    }

    public List<PeriodeKuliah> getAllPeriode() throws SQLException {
        return periodeDao.findAll();
    }

    public PeriodeKuliah getActivePeriode() throws SQLException {
        return periodeDao.findActive();
    }

    public List<MataKuliah> getMataKuliahByDosen(String nidn) throws SQLException {
        return mataKuliahDao.findByDosen(nidn);
    }

    public boolean saveJadwal(Jadwal jadwal) throws SQLException {
        if (jadwal.getIdJadwal() > 0) {
            return jadwalDao.update(jadwal);
        }
        return jadwalDao.insert(jadwal);
    }

    public boolean deleteJadwal(int idJadwal) throws SQLException {
        return jadwalDao.delete(idJadwal);
    }
}
