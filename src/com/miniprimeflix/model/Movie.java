package com.miniprimeflix.model;

/**
 * Representa una pelicula en el sistema MiniPrimeFlix.
 * Contiene informacion basica como id, titulo, genero, duracion y ano.
 */
public class Movie {
    private int id;
    private String title;
    private String genre;
    private int duration; // duracion en minutos
    private int year;

    public Movie(int id, String title, String genre, int duration, int year) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.duration = duration;
        this.year = year;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    @Override
    public String toString() {
        return id + ";" + title + ";" + genre + ";" + duration + ";" + year;
    }

    /**
     * Crea una pelicula a partir de una linea de texto con formato CSV.
     */
    public static Movie fromString(String line) {
        String[] parts = line.split(";");
        return new Movie(
                Integer.parseInt(parts[0]),
                parts[1],
                parts[2],
                Integer.parseInt(parts[3]),
                Integer.parseInt(parts[4])
        );
    }
}
