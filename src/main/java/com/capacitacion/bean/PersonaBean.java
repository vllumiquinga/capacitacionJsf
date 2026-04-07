package com.capacitacion.bean;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

/**
 * Managed Bean CDI para el formulario de ingreso de persona.
 * Utiliza @Named y @RequestScoped de Jakarta EE (CDI).
 */
@Named("personaBean")
@RequestScoped
public class PersonaBean {

    private String nombre;
    private String apellidos;
    private String mensaje;

    /**
     * Acción ejecutada al hacer clic en el botón "Ingresar".
     * Procesa los datos ingresados y muestra un mensaje de confirmación.
     *
     * @return navegación (null para permanecer en la misma vista)
     */
    public String ingresar() {
        if (nombre != null && !nombre.trim().isEmpty()
                && apellidos != null && !apellidos.trim().isEmpty()) {
            mensaje = "✅ ¡Datos registrados correctamente! Bienvenido/a: "
                    + nombre.trim() + " " + apellidos.trim();
        } else {
            mensaje = "⚠️ Por favor, complete todos los campos antes de continuar.";
        }
        return null; // permanece en la misma página
    }

    // ─── Getters y Setters ─────────────────────────────────────────────────────

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
