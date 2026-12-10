package siasat.model;

public class PeriodeKuliah {

    private int idPeriode;
    private String tahunAjaran;
    private String semester;
    private boolean aktif;

    public PeriodeKuliah() {
    }

    public PeriodeKuliah(int idPeriode, String tahunAjaran, String semester, boolean aktif) {
        this.idPeriode = idPeriode;
        this.tahunAjaran = tahunAjaran;
        this.semester = semester;
        this.aktif = aktif;
    }

    public int getIdPeriode() {
        return idPeriode;
    }

    public void setIdPeriode(int idPeriode) {
        this.idPeriode = idPeriode;
    }

    public String getTahunAjaran() {
        return tahunAjaran;
    }

    public void setTahunAjaran(String tahunAjaran) {
        this.tahunAjaran = tahunAjaran;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    @Override
    public String toString() {
        return tahunAjaran + " " + semester;
    }
}
