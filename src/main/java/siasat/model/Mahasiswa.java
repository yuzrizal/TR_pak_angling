package siasat.model;

public class Mahasiswa extends Person {

    private String nim;
    private int angkatan;

    public Mahasiswa() {
    }

    public Mahasiswa(String nim, int idProdi, String nama, int angkatan, String email) {
        super(idProdi, nama, email);
        this.nim = nim;
        this.angkatan = angkatan;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    public int getAngkatan() {
        return angkatan;
    }

    public void setAngkatan(int angkatan) {
        this.angkatan = angkatan;
    }

    @Override
    public String toString() {
        return nim + " - " + nama;
    }
}
