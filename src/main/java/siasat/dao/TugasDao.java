package siasat.dao;

import siasat.model.PengumpulanTugas;
import siasat.model.Tugas;
import siasat.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TugasDao implements GenericDao<Tugas, Integer> {

    private static final String TUGAS_SELECT =
            "SELECT t.id_tugas, t.id_jadwal, t.judul, t.deskripsi, t.batas_kumpul, "
            + "j.kode_mk, mk.nama_mk, j.kelas "
            + "FROM tugas t "
            + "JOIN jadwal j ON t.id_jadwal = j.id_jadwal "
            + "JOIN mata_kuliah mk ON j.kode_mk = mk.kode_mk ";

    @Override
    public boolean insert(Tugas t) throws SQLException {
        String sql = "INSERT INTO tugas (id_jadwal, judul, deskripsi, batas_kumpul) VALUES (?, ?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, t.getIdJadwal());
            ps.setString(2, t.getJudul());
            ps.setString(3, t.getDeskripsi());
            ps.setTimestamp(4, t.getBatasKumpul() != null ? Timestamp.valueOf(t.getBatasKumpul()) : null);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        t.setIdTugas(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean update(Tugas t) throws SQLException {
        String sql = "UPDATE tugas SET id_jadwal = ?, judul = ?, deskripsi = ?, batas_kumpul = ? WHERE id_tugas = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, t.getIdJadwal());
            ps.setString(2, t.getJudul());
            ps.setString(3, t.getDeskripsi());
            ps.setTimestamp(4, t.getBatasKumpul() != null ? Timestamp.valueOf(t.getBatasKumpul()) : null);
            ps.setInt(5, t.getIdTugas());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM tugas WHERE id_tugas = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Tugas findById(Integer id) throws SQLException {
        String sql = TUGAS_SELECT + "WHERE t.id_tugas = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapTugas(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Tugas> findAll() throws SQLException {
        String sql = TUGAS_SELECT + "ORDER BY t.id_tugas DESC";
        List<Tugas> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapTugas(rs));
            }
        }
        return list;
    }

    public List<Tugas> search(String keyword) throws SQLException {
        String sql = TUGAS_SELECT
                + "WHERE t.judul LIKE ? OR t.deskripsi LIKE ? OR mk.nama_mk LIKE ? "
                + "ORDER BY t.id_tugas DESC";
        List<Tugas> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTugas(rs));
                }
            }
        }
        return list;
    }

    public List<Tugas> findByDosen(String nidn) throws SQLException {
        String sql = TUGAS_SELECT + "WHERE j.nidn = ? ORDER BY t.batas_kumpul DESC";
        List<Tugas> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nidn);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTugas(rs));
                }
            }
        }
        return list;
    }

    public List<Tugas> findByMahasiswa(String nim) throws SQLException {
        String sql = TUGAS_SELECT
                + "JOIN kst_detail kd ON kd.id_jadwal = j.id_jadwal "
                + "JOIN kst k ON kd.id_kst = k.id_kst "
                + "WHERE k.nim = ? "
                + "ORDER BY t.batas_kumpul ASC";
        List<Tugas> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTugas(rs));
                }
            }
        }
        return list;
    }

    // ==================== PENGUMPULAN TUGAS OPERATIONS ====================

    private static final String PENGUMPULAN_SELECT =
            "SELECT pt.id_pengumpulan, pt.id_tugas, pt.id_kst_detail, pt.waktu_kumpul, pt.jawaban, pt.nilai_tugas, "
            + "t.judul AS judul_tugas, mk.nama_mk, k.nim, m.nama AS nama_mhs, k.id_kst "
            + "FROM pengumpulan_tugas pt "
            + "JOIN tugas t ON pt.id_tugas = t.id_tugas "
            + "JOIN jadwal j ON t.id_jadwal = j.id_jadwal "
            + "JOIN mata_kuliah mk ON j.kode_mk = mk.kode_mk "
            + "JOIN kst_detail kd ON pt.id_kst_detail = kd.id_kst_detail "
            + "JOIN kst k ON kd.id_kst = k.id_kst "
            + "JOIN mahasiswa m ON k.nim = m.nim ";

    public boolean insertPengumpulan(PengumpulanTugas pt) throws SQLException {
        String sql = "INSERT INTO pengumpulan_tugas (id_tugas, id_kst_detail, waktu_kumpul, jawaban, nilai_tugas) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pt.getIdTugas());
            ps.setInt(2, pt.getIdKstDetail());
            LocalDateTime waktu = pt.getWaktuKumpul() != null ? pt.getWaktuKumpul() : LocalDateTime.now();
            ps.setTimestamp(3, Timestamp.valueOf(waktu));
            ps.setString(4, pt.getJawaban());
            if (pt.getNilaiTugas() != null) {
                ps.setDouble(5, pt.getNilaiTugas());
            } else {
                ps.setNull(5, Types.DECIMAL);
            }
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        pt.setIdPengumpulan(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public boolean updatePengumpulan(PengumpulanTugas pt) throws SQLException {
        String sql = "UPDATE pengumpulan_tugas SET id_tugas = ?, id_kst_detail = ?, waktu_kumpul = ?, "
                + "jawaban = ?, nilai_tugas = ? WHERE id_pengumpulan = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pt.getIdTugas());
            ps.setInt(2, pt.getIdKstDetail());
            LocalDateTime waktu = pt.getWaktuKumpul() != null ? pt.getWaktuKumpul() : LocalDateTime.now();
            ps.setTimestamp(3, Timestamp.valueOf(waktu));
            ps.setString(4, pt.getJawaban());
            if (pt.getNilaiTugas() != null) {
                ps.setDouble(5, pt.getNilaiTugas());
            } else {
                ps.setNull(5, Types.DECIMAL);
            }
            ps.setInt(6, pt.getIdPengumpulan());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deletePengumpulan(int idPengumpulan) throws SQLException {
        String sql = "DELETE FROM pengumpulan_tugas WHERE id_pengumpulan = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPengumpulan);
            return ps.executeUpdate() > 0;
        }
    }

    public List<PengumpulanTugas> findAllPengumpulan() throws SQLException {
        String sql = PENGUMPULAN_SELECT + "ORDER BY pt.id_pengumpulan DESC";
        List<PengumpulanTugas> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapPengumpulan(rs));
            }
        }
        return list;
    }

    public List<PengumpulanTugas> searchPengumpulan(String keyword) throws SQLException {
        String sql = PENGUMPULAN_SELECT
                + "WHERE t.judul LIKE ? OR mk.nama_mk LIKE ? OR k.nim LIKE ? OR m.nama LIKE ? OR pt.jawaban LIKE ? "
                + "ORDER BY pt.id_pengumpulan DESC";
        List<PengumpulanTugas> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) {
                ps.setString(i, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPengumpulan(rs));
                }
            }
        }
        return list;
    }

    public List<PengumpulanTugas> findPengumpulanByNim(String nim) throws SQLException {
        String sql = PENGUMPULAN_SELECT + "WHERE k.nim = ? ORDER BY pt.waktu_kumpul DESC";
        List<PengumpulanTugas> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPengumpulan(rs));
                }
            }
        }
        return list;
    }

    public List<PengumpulanTugas> findPengumpulanByTugas(int idTugas) throws SQLException {
        String sql = PENGUMPULAN_SELECT + "WHERE pt.id_tugas = ? ORDER BY k.nim";
        List<PengumpulanTugas> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTugas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPengumpulan(rs));
                }
            }
        }
        return list;
    }

    public boolean updateNilaiTugas(int idPengumpulan, Double nilaiTugas) throws SQLException {
        String sql = "UPDATE pengumpulan_tugas SET nilai_tugas = ? WHERE id_pengumpulan = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (nilaiTugas != null) {
                ps.setDouble(1, nilaiTugas);
            } else {
                ps.setNull(1, Types.DECIMAL);
            }
            ps.setInt(2, idPengumpulan);
            return ps.executeUpdate() > 0;
        }
    }

    public PengumpulanTugas findPengumpulanByTugasAndDetail(int idTugas, int idKstDetail) throws SQLException {
        String sql = PENGUMPULAN_SELECT + "WHERE pt.id_tugas = ? AND pt.id_kst_detail = ? LIMIT 1";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTugas);
            ps.setInt(2, idKstDetail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPengumpulan(rs);
                }
            }
        }
        return null;
    }

    private Tugas mapTugas(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("batas_kumpul");
        Tugas t = new Tugas(
                rs.getInt("id_tugas"),
                rs.getInt("id_jadwal"),
                rs.getString("judul"),
                rs.getString("deskripsi"),
                ts != null ? ts.toLocalDateTime() : null
        );
        t.setKodeMk(rs.getString("kode_mk"));
        t.setNamaMk(rs.getString("nama_mk"));
        t.setKelas(rs.getString("kelas"));
        t.setJadwalLabel(rs.getString("kode_mk") + " (" + rs.getString("kelas") + ") - " + rs.getString("nama_mk"));
        return t;
    }

    private PengumpulanTugas mapPengumpulan(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("waktu_kumpul");
        Double nilai = rs.getObject("nilai_tugas") != null ? rs.getDouble("nilai_tugas") : null;
        PengumpulanTugas pt = new PengumpulanTugas(
                rs.getInt("id_pengumpulan"),
                rs.getInt("id_tugas"),
                rs.getInt("id_kst_detail"),
                ts != null ? ts.toLocalDateTime() : null,
                rs.getString("jawaban"),
                nilai
        );
        pt.setJudulTugas(rs.getString("judul_tugas"));
        pt.setNamaMk(rs.getString("nama_mk"));
        pt.setNim(rs.getString("nim"));
        pt.setNamaMahasiswa(rs.getString("nama_mhs"));
        pt.setIdKst(rs.getInt("id_kst"));
        return pt;
    }
}
