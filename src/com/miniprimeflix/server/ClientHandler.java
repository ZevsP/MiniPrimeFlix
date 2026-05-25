package com.miniprimeflix.server;

import com.miniprimeflix.model.Movie;
import com.miniprimeflix.model.User;
import com.miniprimeflix.service.*;

import java.io.*;
import java.net.*;
import java.util.List;

/**
 * Manejador de cliente que procesa los comandos TCP.
 * Cada cliente es atendido en un hilo separado.
 */
public class ClientHandler implements Runnable {
    private final Socket socket;
    private final UserService userService;
    private final MovieService movieService;
    private final HistoryService historyService;
    private final EmailService emailService;
    private final UdpStreamingService udpService;

    public ClientHandler(Socket socket, UserService userService, MovieService movieService,
                         HistoryService historyService, EmailService emailService,
                         UdpStreamingService udpService) {
        this.socket = socket;
        this.userService = userService;
        this.movieService = movieService;
        this.historyService = historyService;
        this.emailService = emailService;
        this.udpService = udpService;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            String clientAddress = socket.getInetAddress().getHostAddress();
            System.out.println("[TCP] Cliente conectado: " + clientAddress);

            String message;
            while ((message = in.readLine()) != null) {
                System.out.println("[TCP] Comando recibido: " + message);
                String response = processMessage(message);
                out.println(response);
            }

            System.out.println("[TCP] Cliente desconectado: " + clientAddress);

        } catch (IOException e) {
            System.err.println("[TCP] Error en la conexion: " + e.getMessage());
        }
    }

    /**
     * Procesa un mensaje recibido del cliente.
     */
    private String processMessage(String message) {
        String[] parts = message.split(";");
        String command = parts[0].toUpperCase();

        switch (command) {
            case "REGISTER":
                return handleRegister(parts);
            case "LOGIN":
                return handleLogin(parts);
            case "LIST_MOVIES":
                return handleListMovies();
            case "SEARCH_MOVIE":
                return handleSearchMovie(parts);
            case "WATCH":
                return handleWatch(parts);
            case "HISTORY":
                return handleHistory(parts);
            case "EXIT":
                return "OK;Adios!";
            default:
                return "ERROR;Comando desconocido: " + command;
        }
    }

    private String handleRegister(String[] parts) {
        if (parts.length < 4) {
            return "ERROR;Formato incorrecto. Uso: REGISTER;usuario;correo;contrasena";
        }
        String username = parts[1];
        String email = parts[2];
        String password = parts[3];
        String result = userService.register(username, email, password);
        if (result.startsWith("OK")) {
            emailService.sendWelcomeEmail(username, email);
        }
        return result;
    }

    private String handleLogin(String[] parts) {
        if (parts.length < 3) {
            return "ERROR;Formato incorrecto. Uso: LOGIN;usuario;contrasena";
        }
        return userService.login(parts[1], parts[2]);
    }

    private String handleListMovies() {
        List<Movie> movies = movieService.getAllMovies();
        return movieService.formatMovieList(movies);
    }

    private String handleSearchMovie(String[] parts) {
        if (parts.length < 2) {
            return "ERROR;Formato incorrecto. Uso: SEARCH_MOVIE;busqueda";
        }
        List<Movie> results = movieService.searchMovies(parts[1]);
        return movieService.formatMovieList(results);
    }

    private String handleWatch(String[] parts) {
        if (parts.length < 4) {
            return "ERROR;Formato incorrecto. Uso: WATCH;usuario;idPelicula;puertoUDP";
        }
        String username = parts[1];
        int movieId = Integer.parseInt(parts[2]);
        int clientUdpPort = Integer.parseInt(parts[3]);

        Movie movie = movieService.findMovieById(movieId);
        if (movie == null) {
            return "ERROR;Pelicula no encontrada: " + movieId;
        }

        String clientAddress = socket.getInetAddress().getHostAddress();

        // Iniciar streaming UDP en un hilo separado
        new Thread(() -> {
            udpService.startStreaming(clientAddress, clientUdpPort, movie, username);
        }).start();

        return "OK;Iniciando: " + movie.getTitle() + "|STREAM_UDP;" + UdpStreamingService.UDP_PORT
                + ";" + movie.getTitle() + ";" + movie.getDuration();
    }

    private String handleHistory(String[] parts) {
        if (parts.length < 2) {
            return "ERROR;Formato incorrecto. Uso: HISTORY;usuario";
        }
        return historyService.getHistory(parts[1]);
    }
}
