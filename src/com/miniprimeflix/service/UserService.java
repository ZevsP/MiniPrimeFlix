package com.miniprimeflix.service;

import com.miniprimeflix.model.User;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio para gestionar usuarios: registro, inicio de sesion y persistencia.
 * Los datos se almacenan en un archivo de texto.
 */
public class UserService {
    private static final String USERS_FILE = "data/users.txt";

    /**
     * Registra un nuevo usuario si no existe.
     */
    public synchronized String register(String username, String email, String password) {
        if (userExists(username)) {
            return "ERROR;El usuario ya existe: " + username;
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE, true))) {
            writer.write(username + ";" + email + ";" + password);
            writer.newLine();
            return "OK;Usuario registrado: " + username;
        } catch (IOException e) {
            return "ERROR;No se pudo registrar el usuario: " + e.getMessage();
        }
    }

    /**
     * Inicia sesion verificando las credenciales.
     */
    public synchronized String login(String username, String password) {
        User user = findUser(username);
        if (user == null) {
            return "ERROR;Usuario no encontrado: " + username;
        }
        if (!user.getPassword().equals(password)) {
            return "ERROR;Contrasena incorrecta";
        }
        return "OK;Inicio de sesion exitoso: " + username;
    }

    /**
     * Busca un usuario por su nombre.
     */
    public synchronized User findUser(String username) {
        List<User> users = loadUsers();
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }
        return null;
    }

    /**
     * Verifica si un usuario ya existe.
     */
    private boolean userExists(String username) {
        return findUser(username) != null;
    }

    /**
     * Carga todos los usuarios desde el archivo.
     */
    private List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            return users;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    users.add(User.fromString(line));
                }
            }
        } catch (IOException e) {
            System.err.println("Error al cargar usuarios: " + e.getMessage());
        }
        return users;
    }
}
