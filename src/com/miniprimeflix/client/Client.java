package com.miniprimeflix.client;

import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * Cliente principal de MiniPrimeFlix.
 * Conecta al servidor TCP y proporciona una interfaz interactiva de menu.
 */
public class Client {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5000;
    private String currentUser = null;

    public static void main(String[] args) {
        new Client().start();
    }

    public void start() {
        System.out.println("=========================================");
        System.out.println("     MiniPrimeFlix - Cliente");
        System.out.println("=========================================");

        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("[Cliente] Conectado al servidor " + SERVER_HOST + ":" + SERVER_PORT);
            System.out.println("-----------------------------------------");

            boolean running = true;
            while (running) {
                printMenu();
                System.out.print("Seleccione una opcion: ");
                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1":
                        register(scanner, in, out);
                        break;
                    case "2":
                        login(scanner, in, out);
                        break;
                    case "3":
                        listMovies(in, out);
                        break;
                    case "4":
                        searchMovie(scanner, in, out);
                        break;
                    case "5":
                        watchMovie(scanner, in, out);
                        break;
                    case "6":
                        showHistory(in, out);
                        break;
                    case "7":
                        running = false;
                        out.println("EXIT");
                        System.out.println("[Cliente] Desconectando...");
                        break;
                    default:
                        System.out.println("Opcion invalida. Intente de nuevo.");
                }
                System.out.println();
            }

        } catch (IOException e) {
            System.err.println("[Cliente] Error de conexion: " + e.getMessage());
        }
    }

    private void printMenu() {
        System.out.println("------------- MENU -------------");
        System.out.println("1. Registrarse");
        System.out.println("2. Iniciar sesion");
        System.out.println("3. Ver catalogo de peliculas");
        System.out.println("4. Buscar pelicula");
        System.out.println("5. Ver pelicula (streaming)");
        System.out.println("6. Ver historial");
        System.out.println("7. Salir");
        System.out.println("--------------------------------");
    }

    private void register(Scanner scanner, BufferedReader in, PrintWriter out) throws IOException {
        System.out.print("Nombre de usuario: ");
        String username = scanner.nextLine().trim();
        System.out.print("Correo electronico: ");
        String email = scanner.nextLine().trim();
        System.out.print("Contrasena: ");
        String password = scanner.nextLine().trim();

        out.println("REGISTER;" + username + ";" + email + ";" + password);
        String response = in.readLine();
        System.out.println("[Servidor] " + response);
    }

    private void login(Scanner scanner, BufferedReader in, PrintWriter out) throws IOException {
        System.out.print("Nombre de usuario: ");
        String username = scanner.nextLine().trim();
        System.out.print("Contrasena: ");
        String password = scanner.nextLine().trim();

        out.println("LOGIN;" + username + ";" + password);
        String response = in.readLine();
        System.out.println("[Servidor] " + response);

        if (response.startsWith("OK")) {
            currentUser = username;
            System.out.println("[Cliente] Sesion iniciada como: " + username);
        }
    }

    private void listMovies(BufferedReader in, PrintWriter out) throws IOException {
        out.println("LIST_MOVIES");
        String response = in.readLine();
        printMovies(response);
    }

    private void searchMovie(Scanner scanner, BufferedReader in, PrintWriter out) throws IOException {
        System.out.print("Buscar (titulo o genero): ");
        String query = scanner.nextLine().trim();
        out.println("SEARCH_MOVIE;" + query);
        String response = in.readLine();
        printMovies(response);
    }

    private void printMovies(String response) {
        if (!response.startsWith("OK")) {
            System.out.println("[Servidor] " + response);
            return;
        }
        String data = response.substring(3); // quitar "OK;"
        if (data.startsWith("No se encontraron")) {
            System.out.println("[Servidor] " + data);
            return;
        }
        String[] movies = data.split("#");
        System.out.println("\n--------- CATALOGO DE PELICULAS ---------");
        System.out.printf("%-5s %-25s %-15s %-10s %-6s%n", "ID", "TITULO", "GENERO", "DURACION", "ANO");
        System.out.println("-----------------------------------------");
        for (String movieStr : movies) {
            String[] parts = movieStr.split("\\|");
            if (parts.length >= 5) {
                System.out.printf("%-5s %-25s %-15s %-10s %-6s%n",
                        parts[0], parts[1], parts[2], parts[3] + " min", parts[4]);
            }
        }
        System.out.println("-----------------------------------------");
    }

    private void watchMovie(Scanner scanner, BufferedReader in, PrintWriter out) throws IOException {
        if (currentUser == null) {
            System.out.println("[Cliente] Debe iniciar sesion primero.");
            return;
        }

        System.out.print("ID de la pelicula: ");
        String movieIdStr = scanner.nextLine().trim();
        int movieId;
        try {
            movieId = Integer.parseInt(movieIdStr);
        } catch (NumberFormatException e) {
            System.out.println("[Cliente] ID invalido.");
            return;
        }

        int clientUdpPort = 5002;
        out.println("WATCH;" + currentUser + ";" + movieId + ";" + clientUdpPort);
        String response = in.readLine();
        System.out.println("[Servidor] " + response);

        if (response.contains("STREAM_UDP")) {
            // Iniciar receptor UDP
            UdpReceiver receiver = new UdpReceiver(clientUdpPort);
            Thread udpThread = new Thread(receiver);
            udpThread.start();

            System.out.println("[Cliente] Reproduciendo...");

            try {
                udpThread.join(8000); // Esperar maximo 8 segundos
            } catch (InterruptedException e) {
                System.out.println("[Cliente] Reproduccion interrumpida.");
            }

            receiver.stop();
            System.out.println("[Cliente] Reproduccion finalizada.");
        }
    }

    private void showHistory(BufferedReader in, PrintWriter out) throws IOException {
        if (currentUser == null) {
            System.out.println("[Cliente] Debe iniciar sesion primero.");
            return;
        }
        out.println("HISTORY;" + currentUser);
        String response = in.readLine();

        if (!response.startsWith("OK")) {
            System.out.println("[Servidor] " + response);
            return;
        }

        String data = response.substring(3);
        if (data.startsWith("Sin historial")) {
            System.out.println("[Servidor] No hay historial de visualizacion.");
            return;
        }

        String[] entries = data.split("#");
        System.out.println("\n--------- HISTORIAL ---------");
        for (String entry : entries) {
            System.out.println(entry);
        }
        System.out.println("-----------------------------");
    }
}
