package com.capacitacion.batch;

import com.capacitacion.model.Contacto;

import jakarta.batch.api.chunk.ItemProcessor;
import jakarta.inject.Named;

@Named("contactoProcessor")
public class ContactoProcessor implements ItemProcessor {

    @Override
    public Object processItem(Object item) throws Exception {
        String line = (String) item;
        String[] parts = line.split(",");
        
        // Asumimos formato: Nombre, Apellido, Correo
        if (parts.length >= 3) {
            Contacto c = new Contacto();
            c.setNombre(parts[0].trim());
            c.setApellidos(parts[1].trim());
            c.setCorreo(parts[2].trim());
            return c;
        }
        return null; // Si no cumple, lo ignora el framework
    }
}
