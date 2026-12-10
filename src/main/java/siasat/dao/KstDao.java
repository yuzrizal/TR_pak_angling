package siasat.dao;

import siasat.model.Kst;
import siasat.model.KstDetail;
import siasat.util.DbConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class KstDao implements GenericDao<Kst, Integer> {

    @Override
    public boolean insert(Kst k) throws SQLException {
        String sql = "INSERT INTO kst (nim, id_periode, tgl_isi) VALUES (?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, k.getNim());
            ps.setInt(2, k.getIdPeriode());
            ps.setDate(3, k.getTglIsi() != null ? Date.valueOf(k.getTglIsi()) : new Date(System.currentTimeMillis()));
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        k.setIdKst(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean update(Kst k) throws SQLException {
        String sql = "UPDATE kst SET nim = ?, id_periode = ?, tgl_isi = ? WHERE id_kst = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.getNim());
            ps.setInt(2, k.getIdPeriode());
            ps.setDate(3, k.getTglIsi() != null ? Date.valueOf(k.getTglIsi()) : new Date(System.currentTimeMillis()));
            ps.setInt(4, k.getIdKst());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM kst WHERE id_kst = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Kst findById(Integer id) throws SQLException {
        String sql = "SELECT k.id_kst, k.nim, k.id_periode, k.tgl_isi, m.nama AS nama_mhs, "
                + "CONCAT(pk.tahun_ajaran, ' ', pk.semester) AS periode_label "
                + "FROM kst k "
                + "JOIN mahasiswa m ON k.nim = m.nim "
                + "JOIN periode_kuliah pk ON k.id_periode = pk.id_periode "
                + "WHERE k.id_kst = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapKst(rs);
                }
            }
        }
        return null;
    }

    public Kst findByNimAndPeriode(String nim, int idPeriode) throws SQLException {
        String sql = "SELECT k.id_kst, k.nim, k.id_periode, k.tgl_isi, m.nama AS nama_mhs, "
                + "CONCAT(pk.tahun_ajaran, ' ', pk.semester) AS periode_label "
                + "FROM kst k "
                + "JOIN mahasiswa m ON k.nim = m.nim "
                + "JOIN periode_kuliah pk ON k.id_periode = pk.id_periode "
                + "WHERE k.nim = ? AND k.id_periode = ? LIMIT 1";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            ps.setInt(2, idPeriode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapKst(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Kst> findAll() throws SQLException {
        String sql = "SELECT k.id_kst, k.nim, k.id_periode, k.tgl_isi, m.nama AS nama_mhs, "
                + "CONCAT(pk.tahun_ajaran, ' ', pk.semester) AS periode_label "
                + "FROM kst k "
                + "JOIN mahasiswa m ON k.nim = m.nim "
                + "JOIN periode_kuliah pk ON k.id_periode = pk.id_periode "
                + "ORDER BY k.id_kst DESC";
        List<Kst> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapKst(rs));
            }
        }
        return list;
    }

    public List<Kst> search(String keyword) throws SQLException {
        String sql = "SELECT k.id_kst, k.nim, k.id_periode, k.tgl_isi, m.nama AS nama_mhs, "
                + "CONCAT(pk.tahun_ajaran, ' ', pk.semester) AS periode_label "
                + "FROM kst k "
                + "JOIN mahasiswa m ON k.nim = m.nim "
                + "JOIN periode_kuliah pk ON k.id_periode = pk.id_periode "
                + "WHERE k.nim LIKE ? OR m.nama LIKE ? OR pk.tahun_ajaran LIKE ? "
                + "ORDER BY k.id_kst DESC";
        List<Kst> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapKst(rs));
                }
            }
        }
        return list;
    }

    // ==================== KST DETAIL OPERATIONS ====================

    private static final String DETAIL_SELECT =
            "SELECT kd.id_kst_detail, kd.id_kst, kd.id_jadwal, kd.nilai_angka, "
            + "k.nim, m.nama AS nama_mhs, p.nama_prodi, m.email AS email_mhs, "
            + "j.kode_mk, mk.nama_mk, mk.sks, mk.semester, j.kelas, j.hari, "
            + "j.jam_mulai, j.jam_selesai, j.ruang, j.nidn, d.nama AS nama_dosen, j.kapasitas, "
            + "(SELECT COUNT(*) FROM kst_detail kd2 WHERE kd2.id_jadwal = j.id_jadwal) AS terisi, "
            + "(SELECT AVG(pt.nilai_tugas) FROM pengumpulan_tugas pt WHERE pt.id_kst_detail = kd.id_kst_detail) AS rata_tugas "
            + "FROM kst_detail kd "
            + "JOIN kst k ON kd.id_kst = k.id_kst "
            + "JOIN mahasiswa m ON k.nim = m.nim "
            + "JOIN prodi p ON m.id_prodi = p.id_prodi "
            + "JOIN jadwal j ON kd.id_jadwal = j.id_jadwal "
            + "JOIN mata_kuliah mk ON j.kode_mk = mk.kode_mk "
            + "JOIN dosen d ON j.nidn = d.nidn ";

    public boolean insertDetail(KstDetail kd) throws SQLException {
        String sql = "INSERT INTO kst_detail (id_kst, id_jadwal, nilai_angka) VALUES (?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, kd.getIdKst());
            ps.setInt(2, kd.getIdJadwal());
            if (kd.getNilaiAngka() != null) {
                ps.setDouble(3, kd.getNilaiAngka());
            } else {
                ps.setNull(3, Types.DECIMAL);
            }
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        kd.setIdKstDetail(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public boolean updateDetail(KstDetail kd) throws SQLException {
        String sql = "UPDATE kst_detail SET id_kst = ?, id_jadwal = ?, nilai_angka = ? WHERE id_kst_detail = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kd.getIdKst());
            ps.setInt(2, kd.getIdJadwal());
            if (kd.getNilaiAngka() != null) {
                ps.setDouble(3, kd.getNilaiAngka());
            } else {
                ps.setNull(3, Types.DECIMAL);
            }
            ps.setInt(4, kd.getIdKstDetail());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateNilaiAngka(int idKstDetail, Double nilaiAngka) throws SQLException {
        String sql = "UPDATE kst_detail SET nilai_angka = ? WHERE id_kst_detail = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (nilaiAngka != null) {
                ps.setDouble(1, nilaiAngka);
            } else {
                ps.setNull(1, Types.DECIMAL);
            }
            ps.setInt(2, idKstDetail);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteDetail(int idKstDetail) throws SQLException {
        String sql = "DELETE FROM kst_detail WHERE id_kst_detail = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKstDetail);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteDetailByKstAndJadwal(int idKst, int idJadwal) throws SQLException {
        String sql = "DELETE FROM kst_detail WHERE id_kst = ? AND id_jadwal = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKst);
            ps.setInt(2, idJadwal);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean existsDetail(int idKst, int idJadwal) throws SQLException {
        String sql = "SELECT 1 FROM kst_detail WHERE id_kst = ? AND id_jadwal = ? LIMIT 1";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKst);
            ps.setInt(2, idJadwal);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<KstDetail> findAllDetails() throws SQLException {
        String sql = DETAIL_SELECT + "ORDER BY kd.id_kst_detail DESC";
        List<KstDetail> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapDetail(rs));
            }
        }
        return list;
    }

    public List<KstDetail> searchDetails(String keyword) throws SQLException {
        String sql = DETAIL_SELECT
                + "WHERE k.nim LIKE ? OR m.nama LIKE ? OR mk.kode_mk LIKE ? OR mk.nama_mk LIKE ? "
                + "ORDER BY kd.id_kst_detail DESC";
        List<KstDetail> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapDetail(rs));
                }
            }
        }
        return list;
    }

    public List<KstDetail> findDetailsByNim(String nim) throws SQLException {
        String sql = DETAIL_SELECT + "WHERE k.nim = ? ORDER BY j.hari, j.jam_mulai";
        List<KstDetail> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapDetail(rs));
                }
            }
        }
        return list;
    }

    public List<KstDetail> findDetailsByNimActivePeriode(String nim) throws SQLException {
        String sql = DETAIL_SELECT
                + "JOIN periode_kuliah pk ON k.id_periode = pk.id_periode "
                + "WHERE k.nim = ? AND pk.aktif = TRUE "
                + "ORDER BY j.hari, j.jam_mulai";
        List<KstDetail> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapDetail(rs));
                }
            }
        }
        return list;
    }

    public List<KstDetail> findDetailsByJadwal(int idJadwal) throws SQLException {
        String sql = DETAIL_SELECT + "WHERE kd.id_jadwal = ? ORDER BY k.nim";
        List<KstDetail> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idJadwal);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapDetail(rs));
                }
            }
        }
        return list;
    }

    public KstDetail findDetailByNimAndJadwal(String nim, int idJadwal) throws SQLException {
        String sql = DETAIL_SELECT + "WHERE k.nim = ? AND kd.id_jadwal = ? LIMIT 1";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            ps.setInt(2, idJadwal);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapDetail(rs);
                }
            }
        }
        return null;
    }

    private Kst mapKst(ResultSet rs) throws SQLException {
        Date d = rs.getDate("tgl_isi");
        Kst k = new Kst(
                rs.getInt("id_kst"),
                rs.getString("nim"),
                rs.getInt("id_periode"),
                d != null ? d.toLocalDate() : null
        );
        k.setNamaMahasiswa(rs.getString("nama_mhs"));
        k.setPeriodeLabel(rs.getString("periode_label"));
        return k;
    }

    private KstDetail mapDetail(ResultSet rs) throws SQLException {
        Double nilai = rs.getObject("nilai_angka") != null ? rs.getDouble("nilai_angka") : null;
        KstDetail kd = new KstDetail(
                rs.getInt("id_kst_detail"),
                rs.getInt("id_kst"),
                rs.getInt("id_jadwal"),
                nilai
        );
        kd.setNim(rs.getString("nim"));
        kd.setNamaMahasiswa(rs.getString("nama_mhs"));
        kd.setNamaProdi(rs.getString("nama_prodi"));
        kd.setEmailMahasiswa(rs.getString("email_mhs"));
        kd.setKodeMk(rs.getString("kode_mk"));
        kd.setNamaMk(rs.getString("nama_mk"));
        kd.setSks(rs.getInt("sks"));
        kd.setSemester(rs.getInt("semester"));
        kd.setKelas(rs.getString("kelas"));
        kd.setHari(rs.getString("hari"));
        Time mulai = rs.getTime("jam_mulai");
        Time selesai = rs.getTime("jam_selesai");
        kd.setJamMulai(mulai != null ? mulai.toLocalTime() : null);
        kd.setJamSelesai(selesai != null ? selesai.toLocalTime() : null);
        kd.setRuang(rs.getString("ruang"));
        kd.setNidn(rs.getString("nidn"));
        kd.setNamaDosen(rs.getString("nama_dosen"));
        kd.setKapasitas(rs.getInt("kapasitas"));
        kd.setTerisi(rs.getInt("terisi"));
        Double rata = rs.getObject("rata_tugas") != null ? rs.getDouble("rata_tugas") : null;
        kd.setRataNilaiTugas(rata);
        return kd;
    }
}
