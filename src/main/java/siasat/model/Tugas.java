package siasat.model;

import java.time.LocalDateTime;

public class Tugas {

    private int idTugas;
    private int idJadwal;
    private String judul;
    private String deskripsi;
    private LocalDateTime batasKumpul;

    // Field tambahan untuk tampilan
    private String kodeMk;
    private String namaMk;
    private String kelas;
    private String jadwalLabel;

    public Tugas() {
    }

    public Tugas(int idTugas, int idJadwal, String judul, String deskripsi, LocalDateTime batasKumpul) {
        this.idTugas = idTugas;
        this.idJadwal = idJadwal;
        this.judul = judul;
        this.deskripsi = deskripsi;
        this.batasKumpul = batasKumpul;
    }

    public int getIdTugas() {
        return idTugas;
    }

    public void setIdTugas(int idTugas) {
        this.idTugas = idTugas;
    }

    public int getIdJadwal() {
        return idJadwal;
    }

    public void setIdJadwal(int idJadwal) {
        this.idJadwal = idJadwal;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public LocalDateTime getBatasKumpul() {
        return batasKumpul;
    }

    public void setBatasKumpul(LocalDateTime batasKumpul) {
        this.batasKumpul = batasKumpul;
    }

    public String getKodeMk() {
        return kodeMk;
    }

    public void setKodeMk(String kodeMk) {
        this.kodeMk = kodeMk;
    }

    public String getNamaMk() {
        return namaMk;
    }

    public void setNamaMk(String namaMk) {
        this.namaMk = namaMk;
    }

    public String getKelas() {
        return kelas;
    }

    public void setKelas(String kelas) {
        this.kelas = kelas;
    }

    public String getJadwalLabel() {
        return jadwalLabel;
    }

    public void setJadwalLabel(String jadwalLabel) {
        this.jadwalLabel = jadwalLabel;
    }

    @Override
    public String toString() {
        return judul != null ? judul : "";
    }
}
