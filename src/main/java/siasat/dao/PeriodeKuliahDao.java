package siasat.dao;

import siasat.model.PeriodeKuliah;
import siasat.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PeriodeKuliahDao implements GenericDao<PeriodeKuliah, Integer> {

    @Override
    public boolean insert(PeriodeKuliah p) throws SQLException {
        String sql = "INSERT INTO periode_kuliah (tahun_ajaran, semester, aktif) VALUES (?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getTahunAjaran());
            ps.setString(2, p.getSemester());
            ps.setBoolean(3, p.isAktif());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        p.setIdPeriode(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean update(PeriodeKuliah p) throws SQLException {
        String sql = "UPDATE periode_kuliah SET tahun_ajaran = ?, semester = ?, aktif = ? WHERE id_periode = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getTahunAjaran());
            ps.setString(2, p.getSemester());
            ps.setBoolean(3, p.isAktif());
            ps.setInt(4, p.getIdPeriode());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM periode_kuliah WHERE id_periode = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public PeriodeKuliah findById(Integer id) throws SQLException {
        String sql = "SELECT id_periode, tahun_ajaran, semester, aktif FROM periode_kuliah WHERE id_periode = ?";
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
    public List<PeriodeKuliah> findAll() throws SQLException {
        String sql = "SELECT id_periode, tahun_ajaran, semester, aktif FROM periode_kuliah ORDER BY id_periode DESC";
        List<PeriodeKuliah> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public PeriodeKuliah findActive() throws SQLException {
        String sql = "SELECT id_periode, tahun_ajaran, semester, aktif FROM periode_kuliah WHERE aktif = TRUE LIMIT 1";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return mapRow(rs);
            }
        }
        return null;
    }

    public List<PeriodeKuliah> search(String keyword) throws SQLException {
        String sql = "SELECT id_periode, tahun_ajaran, semester, aktif FROM periode_kuliah "
                + "WHERE tahun_ajaran LIKE ? OR semester LIKE ? ORDER BY id_periode DESC";
        List<PeriodeKuliah> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private PeriodeKuliah mapRow(ResultSet rs) throws SQLException {
        return new PeriodeKuliah(
                rs.getInt("id_periode"),
                rs.getString("tahun_ajaran"),
                rs.getString("semester"),
                rs.getBoolean("aktif")
        );
    }
}
