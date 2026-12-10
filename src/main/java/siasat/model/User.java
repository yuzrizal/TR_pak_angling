package siasat.model;

public class User {

    private int idUser;
    private String username;
    private String passwordHash;
    private String role;
    private String nim;
    private String nidn;
    private String email;

    public User() {
    }

    public User(int idUser, String username, String passwordHash, String role, String nim, String nidn) {
        this.idUser = idUser;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.nim = nim;
        this.nidn = nidn;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    public String getNidn() {
        return nidn;
    }

    public void setNidn(String nidn) {
        this.nidn = nidn;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
