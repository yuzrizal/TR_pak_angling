package siasat.util;

import siasat.model.Dosen;
import siasat.model.Mahasiswa;
import siasat.model.User;

/**
 * Menyimpan informasi sesi pengguna yang sedang login.
 */
public class Session {

    private static User currentUser;
    private static Mahasiswa currentMahasiswa;
    private static Dosen currentDosen;

    private Session() {
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static Mahasiswa getCurrentMahasiswa() {
        return currentMahasiswa;
    }

    public static void setCurrentMahasiswa(Mahasiswa mahasiswa) {
        currentMahasiswa = mahasiswa;
    }

    public static Dosen getCurrentDosen() {
        return currentDosen;
    }

    public static void setCurrentDosen(Dosen dosen) {
        currentDosen = dosen;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static void clear() {
        currentUser = null;
        currentMahasiswa = null;
        currentDosen = null;
    }
}
