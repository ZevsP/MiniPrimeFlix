package com.miniprimeflix.service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio para gestionar el historial de visualizacion de peliculas.
 * Registra que peliculas ha visto cada usuario.
 */
public class HistoryService {
    private static final String HISTORY_FILE = "data/history.txt";

    /**
     * Registra una visualizacion de pelicula para un usuario.
     */
    public synchronized String recordWatch(String username, String movieTitle) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HISTORY_FILE, true))) {
            writer.write(username + ";" + movieTitle + ";" + System.currentTimeMillis());
            writer.newLine();
            return "OK;Visualizacion registrada";
        } catch (IOException e) {
            return "ERROR;No se pudo registrar la visualizacion: " + e.getMessage();
        }
    }

    /**
     * Obtiene el historial de visualizacion de un usuario.
     */
    public synchronized String getHistory(String username) {
        List<String> entries = new ArrayList<>();
        File file = new File(HISTORY_FILE);
        if (!file.exists()) {
            return "OK;Sin historial";
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty() && line.startsWith(username + ";")) {
                    String[] parts = line.split(";");
                    if (parts.length >= 2) {
                        entries.add(parts[1]); // titulo de la pelicula
                    }
                }
            }
        } catch (IOException e) {
            return "ERROR;No se pudo leer el historial: " + e.getMessage();
        }
        if (entries.isEmpty()) {
            return "OK;Sin historial";
        }
        StringBuilder sb = new StringBuilder("OK;Historial de " + username + "#");
        for (int i = 0; i < entries.size(); i++) {
            sb.append(i + 1).append(". ").append(entries.get(i));
            if (i < entries.size() - 1) {
                sb.append("#");
            }
        }
        return sb.toString();
    }
}
