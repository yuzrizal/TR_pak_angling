package siasat.model;

import java.time.LocalTime;

public class Jadwal {

    private int idJadwal;
    private String kodeMk;
    private String nidn;
    private int idPeriode;
    private String kelas;
    private String hari;
    private LocalTime jamMulai;
    private LocalTime jamSelesai;
    private String ruang;
    private int kapasitas;

    // Field tambahan hasil JOIN untuk tampilan
    private String namaMk;
    private int sks;
    private int semester;
    private String namaDosen;
    private String periodeLabel;
    private int terisi;

    public Jadwal() {
    }

    public Jadwal(int idJadwal, String kodeMk, String nidn, int idPeriode, String kelas,
                  String hari, LocalTime jamMulai, LocalTime jamSelesai, String ruang, int kapasitas) {
        this.idJadwal = idJadwal;
        this.kodeMk = kodeMk;
        this.nidn = nidn;
        this.idPeriode = idPeriode;
        this.kelas = kelas;
        this.hari = hari;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
        this.ruang = ruang;
        this.kapasitas = kapasitas;
    }

    public int getIdJadwal() {
        return idJadwal;
    }

    public void setIdJadwal(int idJadwal) {
        this.idJadwal = idJadwal;
    }

    public String getKodeMk() {
        return kodeMk;
    }

    public void setKodeMk(String kodeMk) {
        this.kodeMk = kodeMk;
    }

    public String getNidn() {
        return nidn;
    }

    public void setNidn(String nidn) {
        this.nidn = nidn;
    }

    public int getIdPeriode() {
        return idPeriode;
    }

    public void setIdPeriode(int idPeriode) {
        this.idPeriode = idPeriode;
    }

    public String getKelas() {
        return kelas;
    }

    public void setKelas(String kelas) {
        this.kelas = kelas;
    }

    public String getHari() {
        return hari;
    }

    public void setHari(String hari) {
        this.hari = hari;
    }

    public LocalTime getJamMulai() {
        return jamMulai;
    }

    public void setJamMulai(LocalTime jamMulai) {
        this.jamMulai = jamMulai;
    }

    public LocalTime getJamSelesai() {
        return jamSelesai;
    }

    public void setJamSelesai(LocalTime jamSelesai) {
        this.jamSelesai = jamSelesai;
    }

    public String getRuang() {
        return ruang;
    }

    public void setRuang(String ruang) {
        this.ruang = ruang;
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public void setKapasitas(int kapasitas) {
        this.kapasitas = kapasitas;
    }

    public String getNamaMk() {
        return namaMk;
    }

    public void setNamaMk(String namaMk) {
        this.namaMk = namaMk;
    }

    public int getSks() {
        return sks;
    }

    public void setSks(int sks) {
        this.sks = sks;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public String getNamaDosen() {
        return namaDosen;
    }

    public void setNamaDosen(String namaDosen) {
        this.namaDosen = namaDosen;
    }

    public String getPeriodeLabel() {
        return periodeLabel;
    }

    public void setPeriodeLabel(String periodeLabel) {
        this.periodeLabel = periodeLabel;
    }

    public int getTerisi() {
        return terisi;
    }

    public void setTerisi(int terisi) {
        this.terisi = terisi;
    }

    public String getJamFormatted() {
        if (jamMulai == null && jamSelesai == null) {
            return "";
        }
        String mulai = jamMulai != null ? jamMulai.toString() : "";
        String selesai = jamSelesai != null ? jamSelesai.toString() : "";
        return mulai + " - " + selesai;
    }

    public int getSisaKuota() {
        return Math.max(0, kapasitas - terisi);
    }

    @Override
    public String toString() {
        return (kodeMk != null ? kodeMk : "") + " (" + (kelas != null ? kelas : "") + ") - "
                + (namaMk != null ? namaMk : "");
    }
}
