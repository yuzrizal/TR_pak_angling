package siasat.dao;

import siasat.model.Jadwal;
import siasat.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class JadwalDao implements GenericDao<Jadwal, Integer> {

    private static final String BASE_SELECT =
            "SELECT j.id_jadwal, j.kode_mk, j.nidn, j.id_periode, j.kelas, j.hari, "
            + "j.jam_mulai, j.jam_selesai, j.ruang, j.kapasitas, "
            + "mk.nama_mk, mk.sks, mk.semester, d.nama AS nama_dosen, "
            + "CONCAT(pk.tahun_ajaran, ' ', pk.semester) AS periode_label, "
            + "(SELECT COUNT(*) FROM kst_detail kd WHERE kd.id_jadwal = j.id_jadwal) AS terisi "
            + "FROM jadwal j "
            + "JOIN mata_kuliah mk ON j.kode_mk = mk.kode_mk "
            + "JOIN dosen d ON j.nidn = d.nidn "
            + "JOIN periode_kuliah pk ON j.id_periode = pk.id_periode ";

    @Override
    public boolean insert(Jadwal j) throws SQLException {
        String sql = "INSERT INTO jadwal (kode_mk, nidn, id_periode, kelas, hari, jam_mulai, jam_selesai, ruang, kapasitas) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, j.getKodeMk());
            ps.setString(2, j.getNidn());
            ps.setInt(3, j.getIdPeriode());
            ps.setString(4, j.getKelas());
            ps.setString(5, j.getHari());
            ps.setTime(6, j.getJamMulai() != null ? Time.valueOf(j.getJamMulai()) : null);
            ps.setTime(7, j.getJamSelesai() != null ? Time.valueOf(j.getJamSelesai()) : null);
            ps.setString(8, j.getRuang());
            ps.setInt(9, j.getKapasitas());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        j.setIdJadwal(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean update(Jadwal j) throws SQLException {
        String sql = "UPDATE jadwal SET kode_mk = ?, nidn = ?, id_periode = ?, kelas = ?, hari = ?, "
                + "jam_mulai = ?, jam_selesai = ?, ruang = ?, kapasitas = ? WHERE id_jadwal = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, j.getKodeMk());
            ps.setString(2, j.getNidn());
            ps.setInt(3, j.getIdPeriode());
            ps.setString(4, j.getKelas());
            ps.setString(5, j.getHari());
            ps.setTime(6, j.getJamMulai() != null ? Time.valueOf(j.getJamMulai()) : null);
            ps.setTime(7, j.getJamSelesai() != null ? Time.valueOf(j.getJamSelesai()) : null);
            ps.setString(8, j.getRuang());
            ps.setInt(9, j.getKapasitas());
            ps.setInt(10, j.getIdJadwal());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM jadwal WHERE id_jadwal = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Jadwal findById(Integer id) throws SQLException {
        String sql = BASE_SELECT + "WHERE j.id_jadwal = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Jadwal> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY j.id_jadwal DESC";
        List<Jadwal> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Jadwal> search(String keyword) throws SQLException {
        String sql = BASE_SELECT
                + "WHERE j.kode_mk LIKE ? OR mk.nama_mk LIKE ? OR d.nama LIKE ? OR j.hari LIKE ? OR j.kelas LIKE ? "
                + "ORDER BY j.id_jadwal DESC";
        List<Jadwal> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) {
                ps.setString(i, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Jadwal> findByDosen(String nidn) throws SQLException {
        String sql = BASE_SELECT + "WHERE j.nidn = ? ORDER BY j.hari, j.jam_mulai";
        List<Jadwal> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nidn);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Jadwal> findByDosenAndPeriode(String nidn, int idPeriode) throws SQLException {
        String sql = BASE_SELECT + "WHERE j.nidn = ? AND j.id_periode = ? ORDER BY j.hari, j.jam_mulai";
        List<Jadwal> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nidn);
            ps.setInt(2, idPeriode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Jadwal> findByActivePeriode() throws SQLException {
        String sql = BASE_SELECT + "WHERE pk.aktif = TRUE ORDER BY mk.semester, mk.kode_mk, j.kelas";
        List<Jadwal> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Jadwal mapRow(ResultSet rs) throws SQLException {
        Time mulai = rs.getTime("jam_mulai");
        Time selesai = rs.getTime("jam_selesai");
        Jadwal j = new Jadwal(
                rs.getInt("id_jadwal"),
                rs.getString("kode_mk"),
                rs.getString("nidn"),
                rs.getInt("id_periode"),
                rs.getString("kelas"),
                rs.getString("hari"),
                mulai != null ? mulai.toLocalTime() : null,
                selesai != null ? selesai.toLocalTime() : null,
                rs.getString("ruang"),
                rs.getInt("kapasitas")
        );
        j.setNamaMk(rs.getString("nama_mk"));
        j.setSks(rs.getInt("sks"));
        j.setSemester(rs.getInt("semester"));
        j.setNamaDosen(rs.getString("nama_dosen"));
        j.setPeriodeLabel(rs.getString("periode_label"));
        j.setTerisi(rs.getInt("terisi"));
        return j;
    }
}
