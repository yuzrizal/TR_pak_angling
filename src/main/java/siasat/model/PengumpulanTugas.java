package siasat.model;

import java.time.LocalDateTime;

public class PengumpulanTugas {

    private int idPengumpulan;
    private int idTugas;
    private int idKstDetail;
    private LocalDateTime waktuKumpul;
    private String jawaban;
    private Double nilaiTugas;

    // Field tambahan untuk tampilan
    private String judulTugas;
    private String namaMk;
    private String nim;
    private String namaMahasiswa;
    private int idKst;

    public PengumpulanTugas() {
    }

    public PengumpulanTugas(int idPengumpulan, int idTugas, int idKstDetail,
                            LocalDateTime waktuKumpul, String jawaban, Double nilaiTugas) {
        this.idPengumpulan = idPengumpulan;
        this.idTugas = idTugas;
        this.idKstDetail = idKstDetail;
        this.waktuKumpul = waktuKumpul;
        this.jawaban = jawaban;
        this.nilaiTugas = nilaiTugas;
    }

    public int getIdPengumpulan() {
        return idPengumpulan;
    }

    public void setIdPengumpulan(int idPengumpulan) {
        this.idPengumpulan = idPengumpulan;
    }

    public int getIdTugas() {
        return idTugas;
    }

    public void setIdTugas(int idTugas) {
        this.idTugas = idTugas;
    }

    public int getIdKstDetail() {
        return idKstDetail;
    }

    public void setIdKstDetail(int idKstDetail) {
        this.idKstDetail = idKstDetail;
    }

    public LocalDateTime getWaktuKumpul() {
        return waktuKumpul;
    }

    public void setWaktuKumpul(LocalDateTime waktuKumpul) {
        this.waktuKumpul = waktuKumpul;
    }

    public String getJawaban() {
        return jawaban;
    }

    public void setJawaban(String jawaban) {
        this.jawaban = jawaban;
    }

    public Double getNilaiTugas() {
        return nilaiTugas;
    }

    public void setNilaiTugas(Double nilaiTugas) {
        this.nilaiTugas = nilaiTugas;
    }

    public String getJudulTugas() {
        return judulTugas;
    }

    public void setJudulTugas(String judulTugas) {
        this.judulTugas = judulTugas;
    }

    public String getNamaMk() {
        return namaMk;
    }

    public void setNamaMk(String namaMk) {
        this.namaMk = namaMk;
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

    public int getIdKst() {
        return idKst;
    }

    public void setIdKst(int idKst) {
        this.idKst = idKst;
    }
}
