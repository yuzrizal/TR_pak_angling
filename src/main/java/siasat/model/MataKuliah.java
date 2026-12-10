package siasat.model;

public class MataKuliah {

    private String kodeMk;
    private int idProdi;
    private String namaMk;
    private int sks;
    private int semester;
    private String namaProdi;
    private String jenjang;

    public MataKuliah() {
    }

    public MataKuliah(String kodeMk, int idProdi, String namaMk, int sks, int semester) {
        this.kodeMk = kodeMk;
        this.idProdi = idProdi;
        this.namaMk = namaMk;
        this.sks = sks;
        this.semester = semester;
    }

    public String getKodeMk() {
        return kodeMk;
    }

    public void setKodeMk(String kodeMk) {
        this.kodeMk = kodeMk;
    }

    public int getIdProdi() {
        return idProdi;
    }

    public void setIdProdi(int idProdi) {
        this.idProdi = idProdi;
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

    @Override
    public String toString() {
        return kodeMk + " - " + namaMk;
    }
}
