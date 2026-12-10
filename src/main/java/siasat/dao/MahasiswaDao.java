package siasat.dao;

import siasat.model.Mahasiswa;
import siasat.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MahasiswaDao implements GenericDao<Mahasiswa, String> {

    @Override
    public boolean insert(Mahasiswa m) throws SQLException {
        String sql = "INSERT INTO mahasiswa (nim, id_prodi, nama, angkatan, email) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNim());
            ps.setInt(2, m.getIdProdi());
            ps.setString(3, m.getNama());
            ps.setInt(4, m.getAngkatan());
            ps.setString(5, m.getEmail());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Mahasiswa m) throws SQLException {
        String sql = "UPDATE mahasiswa SET id_prodi = ?, nama = ?, angkatan = ?, email = ? WHERE nim = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getIdProdi());
            ps.setString(2, m.getNama());
            ps.setInt(3, m.getAngkatan());
            ps.setString(4, m.getEmail());
            ps.setString(5, m.getNim());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(String nim) throws SQLException {
        String sql = "DELETE FROM mahasiswa WHERE nim = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Mahasiswa findById(String nim) throws SQLException {
        String sql = "SELECT m.nim, m.id_prodi, m.nama, m.angkatan, m.email, p.nama_prodi "
                + "FROM mahasiswa m JOIN prodi p ON m.id_prodi = p.id_prodi "
                + "WHERE m.nim = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Mahasiswa> findAll() throws SQLException {
        String sql = "SELECT m.nim, m.id_prodi, m.nama, m.angkatan, m.email, p.nama_prodi "
                + "FROM mahasiswa m JOIN prodi p ON m.id_prodi = p.id_prodi "
                + "ORDER BY m.nim";
        List<Mahasiswa> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Mahasiswa> search(String keyword) throws SQLException {
        String sql = "SELECT m.nim, m.id_prodi, m.nama, m.angkatan, m.email, p.nama_prodi "
                + "FROM mahasiswa m JOIN prodi p ON m.id_prodi = p.id_prodi "
                + "WHERE m.nim LIKE ? OR m.nama LIKE ? OR m.email LIKE ? OR p.nama_prodi LIKE ? "
                + "ORDER BY m.nim";
        List<Mahasiswa> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Mahasiswa> findByDosen(String nidn) throws SQLException {
        String sql = "SELECT DISTINCT m.nim, m.id_prodi, m.nama, m.angkatan, m.email, p.nama_prodi "
                + "FROM mahasiswa m "
                + "JOIN prodi p ON m.id_prodi = p.id_prodi "
                + "JOIN kst k ON m.nim = k.nim "
                + "JOIN kst_detail kd ON k.id_kst = kd.id_kst "
                + "JOIN jadwal j ON kd.id_jadwal = j.id_jadwal "
                + "WHERE j.nidn = ? "
                + "ORDER BY m.nim";
        List<Mahasiswa> list = new ArrayList<>();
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

    private Mahasiswa mapRow(ResultSet rs) throws SQLException {
        Mahasiswa m = new Mahasiswa(
                rs.getString("nim"),
                rs.getInt("id_prodi"),
                rs.getString("nama"),
                rs.getInt("angkatan"),
                rs.getString("email")
        );
        m.setNamaProdi(rs.getString("nama_prodi"));
        return m;
    }
}
