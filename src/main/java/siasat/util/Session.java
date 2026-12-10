package siasat.util;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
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

    // Status presensi sementara di memori selama aplikasi berjalan (tidak ada tabel presensi di ERD)
    private static final Set<Integer> PRESENSI_TERBUKA = new HashSet<>();
    private static final Set<String> SUDAH_PRESENSI_SESI = new HashSet<>();
    private static final Map<String, Integer> KEHADIRAN_MAHASISWA = new HashMap<>();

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

    public static boolean isPresensiTerbuka(int idJadwal) {
        return PRESENSI_TERBUKA.contains(idJadwal);
    }

    public static void setPresensiTerbuka(int idJadwal, boolean terbuka) {
        if (terbuka) {
            PRESENSI_TERBUKA.add(idJadwal);
            String prefix = idJadwal + ":";
            SUDAH_PRESENSI_SESI.removeIf(key -> key.startsWith(prefix));
        } else {
            PRESENSI_TERBUKA.remove(idJadwal);
        }
    }

    public static boolean hasPresensiSesiIni(int idJadwal, String nim) {
        return SUDAH_PRESENSI_SESI.contains(idJadwal + ":" + nim);
    }

    public static int catatPresensiMahasiswa(int idJadwal, String nim) {
        String key = idJadwal + ":" + nim;
        SUDAH_PRESENSI_SESI.add(key);
        int next = KEHADIRAN_MAHASISWA.getOrDefault(key, 0) + 1;
        KEHADIRAN_MAHASISWA.put(key, next);
        return next;
    }

    public static int getJumlahKehadiran(int idJadwal, String nim) {
        return KEHADIRAN_MAHASISWA.getOrDefault(idJadwal + ":" + nim, 0);
    }

    public static int tambahKehadiran(int idJadwal, String nim) {
        return catatPresensiMahasiswa(idJadwal, nim);
    }

    public static void setKehadiran(int idJadwal, String nim, int jumlah) {
        String key = idJadwal + ":" + nim;
        if (jumlah <= 0) {
            KEHADIRAN_MAHASISWA.remove(key);
        } else {
            KEHADIRAN_MAHASISWA.put(key, jumlah);
        }
    }

    public static void clear() {
        currentUser = null;
        currentMahasiswa = null;
        currentDosen = null;
    }
}
