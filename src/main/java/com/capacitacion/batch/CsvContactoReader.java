package com.capacitacion.batch;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.Serializable;

import jakarta.batch.api.chunk.AbstractItemReader;
import jakarta.inject.Named;

@Named("csvContactoReader")
public class CsvContactoReader extends AbstractItemReader {

    private BufferedReader reader;

    @Override
    public void open(Serializable checkpoint) throws Exception {
        // Leemos desde d:/opt/data2.csv recién generado con 400 registros
        reader = new BufferedReader(new FileReader("d:/opt/data2.csv"));
    }

    @Override
    public Object readItem() throws Exception {
        if (reader != null) {
            String line = reader.readLine();
            return line; // Null significará Fin del Archivo para el framework
        }
        return null;
    }

    @Override
    public void close() throws Exception {
        if (reader != null) {
            reader.close();
        }
    }
}
