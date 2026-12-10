package siasat.dao;

import siasat.model.Dosen;
import siasat.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DosenDao implements GenericDao<Dosen, String> {

    @Override
    public boolean insert(Dosen d) throws SQLException {
        String sql = "INSERT INTO dosen (nidn, id_prodi, nama, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getNidn());
            ps.setInt(2, d.getIdProdi());
            ps.setString(3, d.getNama());
            ps.setString(4, d.getEmail());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Dosen d) throws SQLException {
        String sql = "UPDATE dosen SET id_prodi = ?, nama = ?, email = ? WHERE nidn = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, d.getIdProdi());
            ps.setString(2, d.getNama());
            ps.setString(3, d.getEmail());
            ps.setString(4, d.getNidn());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(String nidn) throws SQLException {
        String sql = "DELETE FROM dosen WHERE nidn = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nidn);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Dosen findById(String nidn) throws SQLException {
        String sql = "SELECT d.nidn, d.id_prodi, d.nama, d.email, p.nama_prodi "
                + "FROM dosen d JOIN prodi p ON d.id_prodi = p.id_prodi "
                + "WHERE d.nidn = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nidn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Dosen> findAll() throws SQLException {
        String sql = "SELECT d.nidn, d.id_prodi, d.nama, d.email, p.nama_prodi "
                + "FROM dosen d JOIN prodi p ON d.id_prodi = p.id_prodi "
                + "ORDER BY d.nidn";
        List<Dosen> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Dosen> search(String keyword) throws SQLException {
        String sql = "SELECT d.nidn, d.id_prodi, d.nama, d.email, p.nama_prodi "
                + "FROM dosen d JOIN prodi p ON d.id_prodi = p.id_prodi "
                + "WHERE d.nidn LIKE ? OR d.nama LIKE ? OR d.email LIKE ? OR p.nama_prodi LIKE ? "
                + "ORDER BY d.nidn";
        List<Dosen> list = new ArrayList<>();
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

    private Dosen mapRow(ResultSet rs) throws SQLException {
        Dosen d = new Dosen(
                rs.getString("nidn"),
                rs.getInt("id_prodi"),
                rs.getString("nama"),
                rs.getString("email")
        );
        d.setNamaProdi(rs.getString("nama_prodi"));
        return d;
    }
}
