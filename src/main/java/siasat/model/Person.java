package siasat.model;

/**
 * Superclass untuk entitas individu (Dosen dan Mahasiswa).
 */
public abstract class Person {

    protected int idProdi;
    protected String nama;
    protected String email;
    protected String namaProdi;

    protected Person() {
    }

    protected Person(int idProdi, String nama, String email) {
        this.idProdi = idProdi;
        this.nama = nama;
        this.email = email;
    }

    public int getIdProdi() {
        return idProdi;
    }

    public void setIdProdi(int idProdi) {
        this.idProdi = idProdi;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNamaProdi() {
        return namaProdi;
    }

    public void setNamaProdi(String namaProdi) {
        this.namaProdi = namaProdi;
    }
}
