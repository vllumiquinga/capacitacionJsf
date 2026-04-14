package com.capacitacion.batch;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

import com.capacitacion.model.Contacto;

import jakarta.batch.api.chunk.AbstractItemWriter;
import jakarta.inject.Named;

@Named("contactoWriter")
public class ContactoWriter extends AbstractItemWriter {

    private HttpClient client;

    @Override
    public void open(java.io.Serializable checkpoint) throws Exception {
        // Inicializamos el cliente HTTP al arrancar el step
        client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Override
    public void writeItems(List<Object> items) throws Exception {
        // Al tener item-count=5, esta lista tendrá 5 elementos a la vez (o lo que quede).
        for (Object item : items) {
            if (item instanceof Contacto) {
                Contacto c = (Contacto) item;
                
                String jsonBody = String.format(
                        "{\"nombres\":\"%s\",\"apellido\":\"%s\",\"correo\":\"%s\"}",
                        c.getNombre().replace("\"", "\\\""),
                        c.getApellidos().replace("\"", "\\\""),
                        c.getCorreo().replace("\"", "\\\""));

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:8080/capacitaciongye-ws/api/capacitacion/crearContacto"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                        .build();

                client.send(request, HttpResponse.BodyHandlers.ofString());
            }
        }
    }
}
