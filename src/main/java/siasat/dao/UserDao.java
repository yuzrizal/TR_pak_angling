package siasat.dao;

import siasat.model.User;
import siasat.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class UserDao implements GenericDao<User, Integer> {

    @Override
    public boolean insert(User u) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, role, nim, nidn) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getRole());
            if (u.getNim() != null && !u.getNim().isEmpty()) {
                ps.setString(4, u.getNim());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            if (u.getNidn() != null && !u.getNidn().isEmpty()) {
                ps.setString(5, u.getNidn());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        u.setIdUser(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean update(User u) throws SQLException {
        String sql = "UPDATE users SET username = ?, password_hash = ?, role = ?, nim = ?, nidn = ? WHERE id_user = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getRole());
            if (u.getNim() != null && !u.getNim().isEmpty()) {
                ps.setString(4, u.getNim());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            if (u.getNidn() != null && !u.getNidn().isEmpty()) {
                ps.setString(5, u.getNidn());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            ps.setInt(6, u.getIdUser());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateCredentials(int idUser, String username, String passwordHash) throws SQLException {
        String sql = "UPDATE users SET username = ?, password_hash = ? WHERE id_user = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setInt(3, idUser);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM users WHERE id_user = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public User findById(Integer id) throws SQLException {
        String sql = "SELECT u.id_user, u.username, u.password_hash, u.role, u.nim, u.nidn, "
                + "COALESCE(m.email, d.email, '') AS email "
                + "FROM users u "
                + "LEFT JOIN mahasiswa m ON u.nim = m.nim "
                + "LEFT JOIN dosen d ON u.nidn = d.nidn "
                + "WHERE u.id_user = ?";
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

    public User findByUsernameOrIdentity(String loginId) throws SQLException {
        String sql = "SELECT u.id_user, u.username, u.password_hash, u.role, u.nim, u.nidn, "
                + "COALESCE(m.email, d.email, '') AS email "
                + "FROM users u "
                + "LEFT JOIN mahasiswa m ON u.nim = m.nim "
                + "LEFT JOIN dosen d ON u.nidn = d.nidn "
                + "WHERE u.username = ? OR u.nim = ? OR u.nidn = ? "
                + "LIMIT 1";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loginId);
            ps.setString(2, loginId);
            ps.setString(3, loginId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<User> findAll() throws SQLException {
        String sql = "SELECT u.id_user, u.username, u.password_hash, u.role, u.nim, u.nidn, "
                + "COALESCE(m.email, d.email, '') AS email "
                + "FROM users u "
                + "LEFT JOIN mahasiswa m ON u.nim = m.nim "
                + "LEFT JOIN dosen d ON u.nidn = d.nidn "
                + "ORDER BY u.id_user";
        List<User> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<User> search(String keyword, String roleFilter) throws SQLException {
        String sql = "SELECT u.id_user, u.username, u.password_hash, u.role, u.nim, u.nidn, "
                + "COALESCE(m.email, d.email, '') AS email "
                + "FROM users u "
                + "LEFT JOIN mahasiswa m ON u.nim = m.nim "
                + "LEFT JOIN dosen d ON u.nidn = d.nidn "
                + "WHERE (u.username LIKE ? OR COALESCE(u.nim,'') LIKE ? OR COALESCE(u.nidn,'') LIKE ?) "
                + (roleFilter != null && !roleFilter.isEmpty() ? "AND u.role = ? " : "")
                + "ORDER BY u.id_user";
        List<User> list = new ArrayList<>();
        String pattern = "%" + (keyword != null ? keyword : "") + "%";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            if (roleFilter != null && !roleFilter.isEmpty()) {
                ps.setString(4, roleFilter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User(
                rs.getInt("id_user"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("role"),
                rs.getString("nim"),
                rs.getString("nidn")
        );
        u.setEmail(rs.getString("email"));
        return u;
    }
}
