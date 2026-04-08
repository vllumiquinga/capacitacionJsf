package com.capacitacion.model;

import java.io.Serializable;

public class Contacto implements Serializable {

    private static final long serialVersionUID = 5221094441872189171L;
	private String nombre;
    private String apellidos;
    private String correo;

    public Contacto() {
    }

    public Contacto(String nombre, String apellidos, String correo) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.correo = correo;
    }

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

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }
}
