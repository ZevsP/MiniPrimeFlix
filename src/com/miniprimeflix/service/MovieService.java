package com.miniprimeflix.service;

import com.miniprimeflix.model.Movie;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio para gestionar el catalogo de peliculas.
 * Permite listar, buscar y obtener peliculas por ID.
 */
public class MovieService {
    private static final String MOVIES_FILE = "data/movies.txt";

    /**
     * Obtiene todas las peliculas del catalogo.
     */
    public synchronized List<Movie> getAllMovies() {
        return loadMovies();
    }

    /**
     * Busca una pelicula por su ID.
     */
    public synchronized Movie findMovieById(int id) {
        List<Movie> movies = loadMovies();
        for (Movie movie : movies) {
            if (movie.getId() == id) {
                return movie;
            }
        }
        return null;
    }

    /**
     * Busca peliculas por titulo o genero.
     */
    public synchronized List<Movie> searchMovies(String query) {
        List<Movie> results = new ArrayList<>();
        List<Movie> movies = loadMovies();
        String lowerQuery = query.toLowerCase();
        for (Movie movie : movies) {
            if (movie.getTitle().toLowerCase().contains(lowerQuery) ||
                movie.getGenre().toLowerCase().contains(lowerQuery)) {
                results.add(movie);
            }
        }
        return results;
    }

    /**
     * Formatea la lista de peliculas para enviar al cliente.
     */
    public synchronized String formatMovieList(List<Movie> movies) {
        if (movies.isEmpty()) {
            return "OK;No se encontraron peliculas";
        }
        StringBuilder sb = new StringBuilder("OK;");
        for (int i = 0; i < movies.size(); i++) {
            Movie m = movies.get(i);
            sb.append(m.getId()).append("|").append(m.getTitle()).append("|").append(m.getGenre())
             .append("|").append(m.getDuration()).append("|").append(m.getYear());
            if (i < movies.size() - 1) {
                sb.append("#");
            }
        }
        return sb.toString();
    }

    /**
     * Carga todas las peliculas desde el archivo.
     */
    private List<Movie> loadMovies() {
        List<Movie> movies = new ArrayList<>();
        File file = new File(MOVIES_FILE);
        if (!file.exists()) {
            return movies;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    movies.add(Movie.fromString(line));
                }
            }
        } catch (IOException e) {
            System.err.println("Error al cargar peliculas: " + e.getMessage());
        }
        return movies;
    }
}
