package com.miniprimeflix.server;

import com.miniprimeflix.model.Movie;
import com.miniprimeflix.service.HistoryService;

import java.net.*;

/**
 * Servicio de streaming UDP para enviar video al cliente.
 * Simula el envio de chunks de video usando datagramas UDP.
 */
public class UdpStreamingService {
    public static final int UDP_PORT = 5001;
    private DatagramSocket udpSocket;
    private final HistoryService historyService;

    public UdpStreamingService(HistoryService historyService) throws SocketException {
        this.udpSocket = new DatagramSocket(UDP_PORT);
        this.historyService = historyService;
    }

    /**
     * Inicia el streaming de una pelicula al cliente.
     */
    public void startStreaming(String clientAddress, int clientPort, Movie movie, String username) {
        try {
            InetAddress clientInet = InetAddress.getByName(clientAddress);

            // Paso 1: Enviar metadatos de la pelicula
            sendPacket(clientInet, clientPort,
                    "META;" + movie.getTitle() + ";" + movie.getDuration() + ";20");

            System.out.println("[UDP] Iniciando streaming de: " + movie.getTitle());

            // Paso 2: Enviar 20 chunks de video
            for (int chunk = 1; chunk <= 20; chunk++) {
                int progress = (chunk * 100) / 20;
                String data = "CHUNK;" + chunk + ";20;" + progress;
                sendPacket(clientInet, clientPort, data);

                // Simular barra de progreso en el servidor
                drawProgressBar(progress);

                Thread.sleep(250); // Pausa entre paquetes
            }

            // Paso 3: Enviar senal de finalizacion
            sendPacket(clientInet, clientPort, "DONE;Streaming finalizado");
            System.out.println("[UDP] Streaming completado: " + movie.getTitle());

            // Registrar en el historial
            historyService.recordWatch(username, movie.getTitle());

        } catch (Exception e) {
            System.err.println("[UDP] Error en streaming: " + e.getMessage());
        }
    }

    /**
     * Envio de un solo paquete UDP.
     */
    private void sendPacket(InetAddress address, int port, String data) {
        try {
            byte[] buffer = data.getBytes();
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length, address, port);
            udpSocket.send(packet);
        } catch (Exception e) {
            System.err.println("[UDP] Error al enviar paquete: " + e.getMessage());
        }
    }

    /**
     * Dibuja una barra de progreso en la consola.
     */
    private void drawProgressBar(int progress) {
        int totalBars = 30;
        int filled = (progress * totalBars) / 100;
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < totalBars; i++) {
            if (i < filled) {
                bar.append("=");
            } else {
                bar.append(" ");
            }
        }
        bar.append("] ").append(progress).append("%");
        System.out.print("\r[UDP] Progreso: " + bar);
        if (progress == 100) {
            System.out.println();
        }
    }

    /**
     * Cierra el socket UDP.
     */
    public void close() {
        if (udpSocket != null && !udpSocket.isClosed()) {
            udpSocket.close();
        }
    }
}
