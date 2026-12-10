package siasat.model;

public class Dosen extends Person {

    private String nidn;

    public Dosen() {
    }

    public Dosen(String nidn, int idProdi, String nama, String email) {
        super(idProdi, nama, email);
        this.nidn = nidn;
    }

    public String getNidn() {
        return nidn;
    }

    public void setNidn(String nidn) {
        this.nidn = nidn;
    }

    @Override
    public String toString() {
        return nidn + " - " + nama;
    }
}
