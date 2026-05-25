package com.miniprimeflix.model;

/**
 * Representa un usuario en el sistema MiniPrimeFlix.
 * Contiene informacion basica como nombre de usuario, correo electronico y contrasena.
 */
public class User {
    private String username;
    private String email;
    private String password;

    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return username + ";" + email + ";" + password;
    }

    /**
     * Crea un usuario a partir de una linea de texto con formato CSV.
     */
    public static User fromString(String line) {
        String[] parts = line.split(";");
        return new User(parts[0], parts[1], parts[2]);
    }
}
