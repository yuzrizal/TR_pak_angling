package siasat.viewmodel;

import siasat.dao.DosenDao;
import siasat.dao.MahasiswaDao;
import siasat.dao.UserDao;
import siasat.model.Dosen;
import siasat.model.Mahasiswa;
import siasat.model.User;
import siasat.util.PasswordHasher;
import siasat.util.Session;

import java.sql.SQLException;

public class LoginViewModel {

    private final UserDao userDao = new UserDao();
    private final MahasiswaDao mahasiswaDao = new MahasiswaDao();
    private final DosenDao dosenDao = new DosenDao();

    public User login(String usernameOrId, String password) throws SQLException {
        if (usernameOrId == null || usernameOrId.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return null;
        }
        User user = userDao.findByUsernameOrIdentity(usernameOrId.trim());
        if (user == null || !PasswordHasher.verify(password, user.getPasswordHash())) {
            return null;
        }

        Session.clear();
        Session.setCurrentUser(user);

        if ("Mahasiswa".equalsIgnoreCase(user.getRole()) && user.getNim() != null) {
            Mahasiswa mhs = mahasiswaDao.findById(user.getNim());
            Session.setCurrentMahasiswa(mhs);
        } else if ("Dosen".equalsIgnoreCase(user.getRole()) && user.getNidn() != null) {
            Dosen dosen = dosenDao.findById(user.getNidn());
            Session.setCurrentDosen(dosen);
        }
        return user;
    }

    public void logout() {
        Session.clear();
    }
}
