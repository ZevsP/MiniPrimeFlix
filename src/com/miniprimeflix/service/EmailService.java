package com.miniprimeflix.service;

/**
 * Servicio para enviar notificaciones por correo electronico.
 * En una implementacion real, se conectaria a un servidor SMTP.
 * Aqui simula el envio imprimiendo en consola.
 */
public class EmailService {

    /**
     * Simula el envio de un correo de bienvenida a un nuevo usuario.
     */
    public void sendWelcomeEmail(String username, String email) {
        System.out.println("[EMAIL] Enviando correo de bienvenida a: " + email);
        System.out.println("[EMAIL] Asunto: Bienvenido a MiniPrimeFlix!");
        System.out.println("[EMAIL] Contenido: Hola " + username + ", gracias por registrarte en MiniPrimeFlix.");
        System.out.println("[EMAIL] Estado: Enviado exitosamente (simulado)");
    }

    /**
     * Simula el envio de una notificacion de visualizacion.
     */
    public void sendWatchNotification(String username, String email, String movieTitle) {
        System.out.println("[EMAIL] Enviando notificacion a: " + email);
        System.out.println("[EMAIL] Asunto: Has visto una pelicula en MiniPrimeFlix");
        System.out.println("[EMAIL] Contenido: Hola " + username + ", has visto '" + movieTitle + "'.");
        System.out.println("[EMAIL] Estado: Enviado exitosamente (simulado)");
    }
}
