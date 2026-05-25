package com.miniprimeflix.client;

import java.net.*;

/**
 * Receptor UDP que escucha los chunks de video enviados por el servidor.
 * Se ejecuta en un hilo separado mientras el cliente ve una pelicula.
 */
public class UdpReceiver implements Runnable {
    private final int udpPort;
    private volatile boolean running = true;

    public UdpReceiver(int udpPort) {
        this.udpPort = udpPort;
    }

    @Override
    public void run() {
        try (DatagramSocket socket = new DatagramSocket(udpPort)) {
            byte[] buffer = new byte[1024];

            while (running) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String data = new String(packet.getData(), 0, packet.getLength());
                processPacket(data);
            }

        } catch (SocketException e) {
            if (running) {
                System.err.println("[UDP] Error de socket: " + e.getMessage());
            }
        } catch (Exception e) {
            System.err.println("[UDP] Error al recibir: " + e.getMessage());
        }
    }

    /* Procesa un paquete UDP recibido. */
    private void processPacket(String data) {
        String[] parts = data.split(";");
        String type = parts[0];

        switch (type) {
            case "META":
                // META;titulo;duracion;chunks
                System.out.println("\n[Reproduccion] Iniciando: " + parts[1]);
                System.out.println("[Reproduccion] Duracion: " + parts[2] + " minutos");
                System.out.println("[Reproduccion] Total de segmentos: " + parts[3]);
                System.out.println("-----------------------------------------");
                break;

            case "CHUNK":
                // CHUNK;numero;total;progreso
                int progress = Integer.parseInt(parts[3]);
                drawProgressBar(progress);
                break;

            case "DONE":
                // DONE;mensaje
                System.out.println("\n[Reproduccion] " + parts[1]);
                running = false;
                break;

            default:
                System.out.println("[UDP] Paquete desconocido: " + data);
        }
    }

    /**
     * Dibuja una barra de progreso en la consola.
     */
    private void drawProgressBar(int progress) {
        int totalBars = 30;
        int filled = (progress * totalBars) / 100;
        StringBuilder bar = new StringBuilder("\r[");
        for (int i = 0; i < totalBars; i++) {
            if (i < filled) {
                bar.append("=");
            } else {
                bar.append(" ");
            }
        }
        bar.append("] ").append(progress).append("%");
        System.out.print(bar);
        if (progress == 100) {
            System.out.println();
        }
    }

    /**
     * Detiene el receptor UDP.
     */
    public void stop() {
        running = false;
    }
}
