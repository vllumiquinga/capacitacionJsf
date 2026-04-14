package com.capacitacion.batch;

import jakarta.batch.api.listener.AbstractJobListener;
import jakarta.batch.runtime.context.JobContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import com.capacitacion.websocket.ContactoSocketServidor;

@Named("jobGyeListener")
public class JobGyeListener extends AbstractJobListener {

    @Inject
    private JobContext jobContext;

    @Override
    public void beforeJob() throws Exception {
        System.out.println("▶️ Iniciando Batch Job: " + jobContext.getJobName());
    }

    @Override
    public void afterJob() throws Exception {
        // Extraemos la información del Contexto del Job tras finalizar
        String jobName = jobContext.getJobName();
        long executionId = jobContext.getExecutionId();
        String status = jobContext.getBatchStatus().name();
        jobContext.getProperties().forEach((k, v) -> System.out.println("Propiedad: " + k + " = " + v));

        System.out.println("⏹️ Finalizando Batch Job: " + jobName + " Estado: " + status);

        // Emitimos el mensaje a la página web vía WebSocket para que salga
        // automáticamente de forma asíncrona ("después de que se ejecute el job")
        String mensajeWeb = String.format("🏁 BATCH FINALIZADO | JobName: %s | JobID: %d | JobStatus: %s",
                jobName, executionId, status);

        ContactoSocketServidor.broadcast(mensajeWeb);
    }
}
