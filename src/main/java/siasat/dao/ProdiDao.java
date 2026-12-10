package siasat.dao;

import siasat.model.Prodi;
import siasat.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProdiDao implements GenericDao<Prodi, Integer> {

    @Override
    public boolean insert(Prodi p) throws SQLException {
        String sql = "INSERT INTO prodi (id_fakultas, nama_prodi, jenjang) VALUES (?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getIdFakultas());
            ps.setString(2, p.getNamaProdi());
            ps.setString(3, p.getJenjang());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        p.setIdProdi(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean update(Prodi p) throws SQLException {
        String sql = "UPDATE prodi SET id_fakultas = ?, nama_prodi = ?, jenjang = ? WHERE id_prodi = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getIdFakultas());
            ps.setString(2, p.getNamaProdi());
            ps.setString(3, p.getJenjang());
            ps.setInt(4, p.getIdProdi());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM prodi WHERE id_prodi = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Prodi findById(Integer id) throws SQLException {
        String sql = "SELECT p.id_prodi, p.id_fakultas, p.nama_prodi, p.jenjang, f.nama_fakultas "
                + "FROM prodi p JOIN fakultas f ON p.id_fakultas = f.id_fakultas "
                + "WHERE p.id_prodi = ?";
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
    public List<Prodi> findAll() throws SQLException {
        String sql = "SELECT p.id_prodi, p.id_fakultas, p.nama_prodi, p.jenjang, f.nama_fakultas "
                + "FROM prodi p JOIN fakultas f ON p.id_fakultas = f.id_fakultas "
                + "ORDER BY p.id_prodi";
        List<Prodi> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Prodi> search(String keyword) throws SQLException {
        String sql = "SELECT p.id_prodi, p.id_fakultas, p.nama_prodi, p.jenjang, f.nama_fakultas "
                + "FROM prodi p JOIN fakultas f ON p.id_fakultas = f.id_fakultas "
                + "WHERE p.nama_prodi LIKE ? OR f.nama_fakultas LIKE ? OR p.jenjang LIKE ? "
                + "ORDER BY p.id_prodi";
        List<Prodi> list = new ArrayList<>();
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

    private Prodi mapRow(ResultSet rs) throws SQLException {
        Prodi p = new Prodi(
                rs.getInt("id_prodi"),
                rs.getInt("id_fakultas"),
                rs.getString("nama_prodi"),
                rs.getString("jenjang")
        );
        p.setNamaFakultas(rs.getString("nama_fakultas"));
        return p;
    }
}
