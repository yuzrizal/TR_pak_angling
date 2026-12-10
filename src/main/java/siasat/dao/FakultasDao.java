package siasat.dao;

import siasat.model.Fakultas;
import siasat.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class FakultasDao implements GenericDao<Fakultas, Integer> {

    @Override
    public boolean insert(Fakultas f) throws SQLException {
        String sql = "INSERT INTO fakultas (nama_fakultas) VALUES (?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, f.getNamaFakultas());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        f.setIdFakultas(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean update(Fakultas f) throws SQLException {
        String sql = "UPDATE fakultas SET nama_fakultas = ? WHERE id_fakultas = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getNamaFakultas());
            ps.setInt(2, f.getIdFakultas());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM fakultas WHERE id_fakultas = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Fakultas findById(Integer id) throws SQLException {
        String sql = "SELECT id_fakultas, nama_fakultas FROM fakultas WHERE id_fakultas = ?";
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
    public List<Fakultas> findAll() throws SQLException {
        String sql = "SELECT id_fakultas, nama_fakultas FROM fakultas ORDER BY id_fakultas";
        List<Fakultas> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Fakultas> search(String keyword) throws SQLException {
        String sql = "SELECT id_fakultas, nama_fakultas FROM fakultas WHERE nama_fakultas LIKE ? ORDER BY id_fakultas";
        List<Fakultas> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Fakultas mapRow(ResultSet rs) throws SQLException {
        return new Fakultas(rs.getInt("id_fakultas"), rs.getString("nama_fakultas"));
    }
}
