package com.miniprimeflix.server;

import com.miniprimeflix.service.*;

import java.io.*;
import java.net.*;

/**
 * Servidor principal de MiniPrimeFlix.
 * Escucha conexiones TCP en el puerto 5000 y delega cada cliente a un hilo separado.
 * Tambien gestiona el servicio de streaming UDP en el puerto 5001.
 */
public class Server {
    private static final int TCP_PORT = 5000;

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("     MiniPrimeFlix - Servidor");
        System.out.println("=========================================");

        // Crear directorio de datos si no existe
        File dataDir = new File("data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }

        // Inicializar servicios
        UserService userService = new UserService();
        MovieService movieService = new MovieService();
        HistoryService historyService = new HistoryService();
        EmailService emailService = new EmailService();

        try {
            UdpStreamingService udpService = new UdpStreamingService(historyService);

            try (ServerSocket serverSocket = new ServerSocket(TCP_PORT)) {
                System.out.println("[Servidor] Escuchando en el puerto TCP: " + TCP_PORT);
                System.out.println("[Servidor] Puerto UDP de streaming: " + UdpStreamingService.UDP_PORT);
                System.out.println("[Servidor] Esperando conexiones de clientes...");
                System.out.println("-----------------------------------------");

                while (true) {
                    Socket clientSocket = serverSocket.accept();

                    // Crear un nuevo hilo para cada cliente
                    new Thread(new ClientHandler(
                            clientSocket,
                            userService,
                            movieService,
                            historyService,
                            emailService,
                            udpService
                    )).start();
                }
            }
        } catch (SocketException e) {
            System.err.println("[Servidor] Error al crear socket UDP: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("[Servidor] Error del servidor: " + e.getMessage());
        }
    }
}
