package com.capacitacion.websocket;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Servidor WebSocket Jakarta EE (JSR-356).
 * Se registra automáticamente en Payara 6 bajo la ruta:
 *   ws://<host>/<context-root>/ws/contactos
 *
 * No requiere dependencias adicionales; ya está incluido
 * en jakarta.jakartaee-api (Jakarta EE 10).
 */
@ServerEndpoint("/ws/contactos")
public class ContactoSocketServidor {

    /**
     * Conjunto sincronizado con todas las sesiones (navegadores)
     * actualmente conectadas al WebSocket.
     */
    private static final Set<Session> sesionesActivas =
            Collections.synchronizedSet(new HashSet<>());

    // ─────────────────────────────────────────────────────────────────────────
    // Eventos del ciclo de vida WebSocket
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Se invoca cuando un cliente (navegador) abre la conexión WebSocket.
     *
     * @param session sesión del cliente recién conectado
     */
    @OnOpen
    public void onOpen(Session session) {
        sesionesActivas.add(session);
        System.out.println("[WS] Cliente conectado    → id=" + session.getId());
        System.out.println("[WS] Clientes activos     → " + sesionesActivas.size());

        try {
            session.getBasicRemote().sendText(
                "Bienvenido al servidor WebSocket. Tu id de sesión es: " + session.getId()
            );
        } catch (IOException e) {
            System.err.println("[WS] Error al saludar al cliente: " + e.getMessage());
        }
    }

    /**
     * Se invoca cuando se recibe un mensaje de texto del cliente.
     *
     * @param mensaje texto enviado por el cliente
     * @param session sesión del cliente que envió el mensaje
     */
    @OnMessage
    public void onMessage(String mensaje, Session session) {
        System.out.println("[WS] Mensaje recibido de [" + session.getId() + "]: " + mensaje);

        // Si el mensaje es la notificación de creación de contacto, difundimos a todos
        if (mensaje != null && mensaje.startsWith("NUEVO_CONTACTO")) {
            broadcast(mensaje);
            return;
        }

        // Respondemos únicamente al cliente que envió el mensaje para otros casos
        try {
            session.getBasicRemote().sendText("Servidor recibió: " + mensaje);
        } catch (IOException e) {
            System.err.println("[WS] Error respondiendo al cliente: " + e.getMessage());
        }
    }

    /**
     * Se invoca cuando el cliente cierra la conexión.
     *
     * @param session sesión del cliente que se desconectó
     */
    @OnClose
    public void onClose(Session session) {
        sesionesActivas.remove(session);
        System.out.println("[WS] Cliente desconectado → id=" + session.getId());
        System.out.println("[WS] Clientes activos     → " + sesionesActivas.size());
    }

    /**
     * Se invoca si ocurre un error en la comunicación.
     *
     * @param session sesión donde ocurrió el error
     * @param error   excepción capturada
     */
    @OnError
    public void onError(Session session, Throwable error) {
        sesionesActivas.remove(session);
        System.err.println("[WS] Error en sesión [" + session.getId() + "]: " + error.getMessage());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Utilidad de broadcast
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Envía un mensaje de texto a TODOS los clientes conectados actualmente.
     * Se puede llamar desde cualquier Managed Bean (p.ej. PersonaBean).
     *
     * @param mensaje texto a difundir a todos los navegadores conectados
     */
    public static void broadcast(String mensaje) {
        synchronized (sesionesActivas) {
            for (Session s : sesionesActivas) {
                if (s.isOpen()) {
                    try {
                        s.getBasicRemote().sendText(mensaje);
                    } catch (IOException e) {
                        System.err.println("[WS] Error en broadcast a [" + s.getId() + "]: " + e.getMessage());
                    }
                }
            }
        }
    }
}
