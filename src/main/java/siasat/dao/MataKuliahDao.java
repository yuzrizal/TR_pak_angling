package siasat.dao;

import siasat.model.MataKuliah;
import siasat.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MataKuliahDao implements GenericDao<MataKuliah, String> {

    @Override
    public boolean insert(MataKuliah mk) throws SQLException {
        String sql = "INSERT INTO mata_kuliah (kode_mk, id_prodi, nama_mk, sks, semester) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mk.getKodeMk());
            ps.setInt(2, mk.getIdProdi());
            ps.setString(3, mk.getNamaMk());
            ps.setInt(4, mk.getSks());
            ps.setInt(5, mk.getSemester());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(MataKuliah mk) throws SQLException {
        String sql = "UPDATE mata_kuliah SET id_prodi = ?, nama_mk = ?, sks = ?, semester = ? WHERE kode_mk = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mk.getIdProdi());
            ps.setString(2, mk.getNamaMk());
            ps.setInt(3, mk.getSks());
            ps.setInt(4, mk.getSemester());
            ps.setString(5, mk.getKodeMk());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(String kodeMk) throws SQLException {
        String sql = "DELETE FROM mata_kuliah WHERE kode_mk = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeMk);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public MataKuliah findById(String kodeMk) throws SQLException {
        String sql = "SELECT mk.kode_mk, mk.id_prodi, mk.nama_mk, mk.sks, mk.semester, p.nama_prodi, p.jenjang "
                + "FROM mata_kuliah mk JOIN prodi p ON mk.id_prodi = p.id_prodi "
                + "WHERE mk.kode_mk = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeMk);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<MataKuliah> findAll() throws SQLException {
        String sql = "SELECT mk.kode_mk, mk.id_prodi, mk.nama_mk, mk.sks, mk.semester, p.nama_prodi, p.jenjang "
                + "FROM mata_kuliah mk JOIN prodi p ON mk.id_prodi = p.id_prodi "
                + "ORDER BY mk.kode_mk";
        List<MataKuliah> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<MataKuliah> search(String keyword) throws SQLException {
        String sql = "SELECT mk.kode_mk, mk.id_prodi, mk.nama_mk, mk.sks, mk.semester, p.nama_prodi, p.jenjang "
                + "FROM mata_kuliah mk JOIN prodi p ON mk.id_prodi = p.id_prodi "
                + "WHERE mk.kode_mk LIKE ? OR mk.nama_mk LIKE ? OR p.nama_prodi LIKE ? "
                + "ORDER BY mk.kode_mk";
        List<MataKuliah> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<MataKuliah> findByDosen(String nidn) throws SQLException {
        String sql = "SELECT DISTINCT mk.kode_mk, mk.id_prodi, mk.nama_mk, mk.sks, mk.semester, p.nama_prodi, p.jenjang "
                + "FROM mata_kuliah mk "
                + "JOIN prodi p ON mk.id_prodi = p.id_prodi "
                + "JOIN jadwal j ON mk.kode_mk = j.kode_mk "
                + "WHERE j.nidn = ? "
                + "ORDER BY mk.kode_mk";
        List<MataKuliah> list = new ArrayList<>();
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

    private MataKuliah mapRow(ResultSet rs) throws SQLException {
        MataKuliah mk = new MataKuliah(
                rs.getString("kode_mk"),
                rs.getInt("id_prodi"),
                rs.getString("nama_mk"),
                rs.getInt("sks"),
                rs.getInt("semester")
        );
        mk.setNamaProdi(rs.getString("nama_prodi"));
        mk.setJenjang(rs.getString("jenjang"));
        return mk;
    }
}
