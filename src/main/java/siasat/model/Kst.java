package siasat.model;

import java.time.LocalDate;

public class Kst {

    private int idKst;
    private String nim;
    private int idPeriode;
    private LocalDate tglIsi;

    // Field tambahan untuk tampilan
    private String namaMahasiswa;
    private String periodeLabel;

    public Kst() {
    }

    public Kst(int idKst, String nim, int idPeriode, LocalDate tglIsi) {
        this.idKst = idKst;
        this.nim = nim;
        this.idPeriode = idPeriode;
        this.tglIsi = tglIsi;
    }

    public int getIdKst() {
        return idKst;
    }

    public void setIdKst(int idKst) {
        this.idKst = idKst;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    public int getIdPeriode() {
        return idPeriode;
    }

    public void setIdPeriode(int idPeriode) {
        this.idPeriode = idPeriode;
    }

    public LocalDate getTglIsi() {
        return tglIsi;
    }

    public void setTglIsi(LocalDate tglIsi) {
        this.tglIsi = tglIsi;
    }

    public String getNamaMahasiswa() {
        return namaMahasiswa;
    }

    public void setNamaMahasiswa(String namaMahasiswa) {
        this.namaMahasiswa = namaMahasiswa;
    }

    public String getPeriodeLabel() {
        return periodeLabel;
    }

    public void setPeriodeLabel(String periodeLabel) {
        this.periodeLabel = periodeLabel;
    }
}
