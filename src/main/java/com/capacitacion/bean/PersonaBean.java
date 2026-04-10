package com.capacitacion.bean;

import com.capacitacion.model.Contacto;
import com.capacitacion.websocket.ContactoSocketServidor;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Managed Bean CDI para el formulario de ingreso de persona.
 * Utiliza @Named y @ViewScoped (mantiene la lista mientras se esté en la página).
 */
@Named("personaBean")
@ViewScoped
public class PersonaBean implements Serializable {

    private static final long serialVersionUID = -8730948816225372079L;
	private Contacto contacto;
    private List<Contacto> listaContactos;
    private String mensaje;

    @PostConstruct
    public void init() {
        // Inicializamos el objeto en vacío al construirse el bean
        this.contacto = new Contacto();
        this.listaContactos = new ArrayList<>();
    }

    /**
     * Acción ejecutada al hacer clic en el botón "Ingresar".
     * Procesa los datos ingresados y los añade a la lista.
     */
    public void ingresar() {
        if (contacto.getNombre() != null && !contacto.getNombre().trim().isEmpty()
                && contacto.getApellidos() != null && !contacto.getApellidos().trim().isEmpty()
                && contacto.getCorreo() != null && !contacto.getCorreo().trim().isEmpty()) {
            
            // Agregamos a la lista
            listaContactos.add(new Contacto(
                contacto.getNombre().trim(), 
                contacto.getApellidos().trim(), 
                contacto.getCorreo().trim()
            ));

            mensaje = "✅ ¡Datos registrados correctamente! Bienvenido/a: "
                    + contacto.getNombre().trim() + " " + contacto.getApellidos().trim();

            // Notificamos en tiempo real a todos los navegadores conectados via WebSocket
            ContactoSocketServidor.broadcast(
                "Nuevo contacto registrado → "
                + contacto.getNombre().trim() + " "
                + contacto.getApellidos().trim()
                + " (" + contacto.getCorreo().trim() + ")"
            );

            // Seteamos el objeto a vacío nuevamente como se solicitó
            this.contacto = new Contacto();
        } else {
            mensaje = "⚠️ Por favor, complete todos los campos antes de continuar.";
        }
    }

    // ─── Getters y Setters ─────────────────────────────────────────────────────

    public Contacto getContacto() {
        return contacto;
    }

    public void setContacto(Contacto contacto) {
        this.contacto = contacto;
    }

    public List<Contacto> getListaContactos() {
        return listaContactos;
    }

    public void setListaContactos(List<Contacto> listaContactos) {
        this.listaContactos = listaContactos;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
