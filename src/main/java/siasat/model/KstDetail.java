package siasat.model;

import java.time.LocalTime;

public class KstDetail {

    private int idKstDetail;
    private int idKst;
    private int idJadwal;
    private Double nilaiAngka;

    // Field tambahan untuk tampilan
    private String nim;
    private String namaMahasiswa;
    private String namaProdi;
    private String emailMahasiswa;
    private String kodeMk;
    private String namaMk;
    private int sks;
    private int semester;
    private String kelas;
    private String hari;
    private LocalTime jamMulai;
    private LocalTime jamSelesai;
    private String ruang;
    private String nidn;
    private String namaDosen;
    private int kapasitas;
    private int terisi;
    private Double rataNilaiTugas;

    public KstDetail() {
    }

    public KstDetail(int idKstDetail, int idKst, int idJadwal, Double nilaiAngka) {
        this.idKstDetail = idKstDetail;
        this.idKst = idKst;
        this.idJadwal = idJadwal;
        this.nilaiAngka = nilaiAngka;
    }

    public int getIdKstDetail() {
        return idKstDetail;
    }

    public void setIdKstDetail(int idKstDetail) {
        this.idKstDetail = idKstDetail;
    }

    public int getIdKst() {
        return idKst;
    }

    public void setIdKst(int idKst) {
        this.idKst = idKst;
    }

    public int getIdJadwal() {
        return idJadwal;
    }

    public void setIdJadwal(int idJadwal) {
        this.idJadwal = idJadwal;
    }

    public Double getNilaiAngka() {
        return nilaiAngka;
    }

    public void setNilaiAngka(Double nilaiAngka) {
        this.nilaiAngka = nilaiAngka;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    public String getNamaMahasiswa() {
        return namaMahasiswa;
    }

    public void setNamaMahasiswa(String namaMahasiswa) {
        this.namaMahasiswa = namaMahasiswa;
    }

    public String getNamaProdi() {
        return namaProdi;
    }

    public void setNamaProdi(String namaProdi) {
        this.namaProdi = namaProdi;
    }

    public String getEmailMahasiswa() {
        return emailMahasiswa;
    }

    public void setEmailMahasiswa(String emailMahasiswa) {
        this.emailMahasiswa = emailMahasiswa;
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

    public String getNidn() {
        return nidn;
    }

    public void setNidn(String nidn) {
        this.nidn = nidn;
    }

    public String getNamaDosen() {
        return namaDosen;
    }

    public void setNamaDosen(String namaDosen) {
        this.namaDosen = namaDosen;
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public void setKapasitas(int kapasitas) {
        this.kapasitas = kapasitas;
    }

    public int getTerisi() {
        return terisi;
    }

    public void setTerisi(int terisi) {
        this.terisi = terisi;
    }

    public Double getRataNilaiTugas() {
        return rataNilaiTugas;
    }

    public void setRataNilaiTugas(Double rataNilaiTugas) {
        this.rataNilaiTugas = rataNilaiTugas;
    }

    public String getJamFormatted() {
        if (jamMulai == null && jamSelesai == null) {
            return "";
        }
        String mulai = jamMulai != null ? jamMulai.toString() : "";
        String selesai = jamSelesai != null ? jamSelesai.toString() : "";
        return mulai + " - " + selesai;
    }
}
