package siasat.model;

public class Prodi {

    private int idProdi;
    private int idFakultas;
    private String namaProdi;
    private String jenjang;
    private String namaFakultas;

    public Prodi() {
    }

    public Prodi(int idProdi, int idFakultas, String namaProdi, String jenjang) {
        this.idProdi = idProdi;
        this.idFakultas = idFakultas;
        this.namaProdi = namaProdi;
        this.jenjang = jenjang;
    }

    public int getIdProdi() {
        return idProdi;
    }

    public void setIdProdi(int idProdi) {
        this.idProdi = idProdi;
    }

    public int getIdFakultas() {
        return idFakultas;
    }

    public void setIdFakultas(int idFakultas) {
        this.idFakultas = idFakultas;
    }

    public String getNamaProdi() {
        return namaProdi;
    }

    public void setNamaProdi(String namaProdi) {
        this.namaProdi = namaProdi;
    }

    public String getJenjang() {
        return jenjang;
    }

    public void setJenjang(String jenjang) {
        this.jenjang = jenjang;
    }

    public String getNamaFakultas() {
        return namaFakultas;
    }

    public void setNamaFakultas(String namaFakultas) {
        this.namaFakultas = namaFakultas;
    }

    @Override
    public String toString() {
        if (namaProdi == null) {
            return "";
        }
        return jenjang != null && !jenjang.isEmpty() ? jenjang + " - " + namaProdi : namaProdi;
    }
}
