package com.capacitacion.bean;

import java.io.Serializable;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import com.capacitacion.model.Contacto;
import com.capacitacion.websocket.ContactoSocketServidor;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.batch.runtime.JobExecution;
import jakarta.batch.runtime.StepExecution;
import jakarta.enterprise.concurrent.ManagedExecutorService;
import jakarta.enterprise.concurrent.ManagedScheduledExecutorService;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

/**
 * Managed Bean CDI para el formulario de ingreso de persona. Utiliza @Named
 * y @ViewScoped (mantiene la lista mientras se esté en la página).
 */
@Named("personaBean")
@ViewScoped
public class PersonaBean implements Serializable {

	private static final long serialVersionUID = -8730948816225372079L;
	private Contacto contacto;
	private List<Contacto> listaContactos;
	private String mensaje;
	private String reporteBatch;

	@Resource(lookup = "java:comp/DefaultManagedExecutorService")
	private ManagedExecutorService executorService;

	@Resource(lookup = "java:comp/DefaultManagedScheduledExecutorService")
	private ManagedScheduledExecutorService scheduler;

	@PostConstruct
	public void init() {
		// Inicializamos el objeto en vacío al construirse el bean
		this.contacto = new Contacto();
		this.listaContactos = new ArrayList<>();
	}

	/**
	 * Acción ejecutada al hacer clic en el botón "Ingresar". Procesa los datos
	 * ingresados y los añade a la lista.
	 */
	public void ingresar() {
		if (contacto.getNombre() != null && !contacto.getNombre().trim().isEmpty() && contacto.getApellidos() != null
				&& !contacto.getApellidos().trim().isEmpty() && contacto.getCorreo() != null
				&& !contacto.getCorreo().trim().isEmpty()) {

			// Agregamos a la lista
			listaContactos.add(new Contacto(contacto.getNombre().trim(), contacto.getApellidos().trim(),
					contacto.getCorreo().trim()));

			mensaje = "✅ ¡Datos registrados correctamente! Bienvenido/a: " + contacto.getNombre().trim() + " "
					+ contacto.getApellidos().trim();

			// Notificamos en tiempo real a todos los navegadores conectados via WebSocket
			ContactoSocketServidor.broadcast("Nuevo contacto registrado → " + contacto.getNombre().trim() + " "
					+ contacto.getApellidos().trim() + " (" + contacto.getCorreo().trim() + ")");

			// Seteamos el objeto a vacío nuevamente como se solicitó
			this.contacto = new Contacto();
		} else {
			mensaje = "⚠️ Por favor, complete todos los campos antes de continuar.";
		}
	}

	/**
	 * Acción ejecutada al hacer clic en el botón "IngresarHilos". Llama al web
	 * service para crear el contacto.
	 */
	public void ingresarWs() {
		if (contacto.getNombre() != null && !contacto.getNombre().trim().isEmpty() && contacto.getApellidos() != null
				&& !contacto.getApellidos().trim().isEmpty() && contacto.getCorreo() != null
				&& !contacto.getCorreo().trim().isEmpty()) {

			try {
				// Crear el JSON con el formato esperado por el servicio
				String jsonBody = String.format("{\"nombres\":\"%s\",\"apellido\":\"%s\",\"correo\":\"%s\"}",
						contacto.getNombre().trim().replace("\"", "\\\""),
						contacto.getApellidos().trim().replace("\"", "\\\""),
						contacto.getCorreo().trim().replace("\"", "\\\""));

				HttpClient client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
						.connectTimeout(Duration.ofSeconds(10)).build();

				HttpRequest request = HttpRequest.newBuilder()
						.uri(URI.create("http://localhost:8080/capacitaciongye-ws/api/capacitacion/crearContacto"))
						.header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(jsonBody))
						.build();

				HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

				if (response.statusCode() >= 200 && response.statusCode() < 300) {
					mensaje = "✅ ¡Contacto creado vía WebService! " + contacto.getNombre().trim() + " "
							+ contacto.getApellidos().trim();
					this.contacto = new Contacto(); // Resetear formulario
				} else {
					mensaje = "⚠️ Error al crear contacto (HTTP " + response.statusCode() + "): " + response.body();
				}
			} catch (Exception e) {
				e.printStackTrace();
				mensaje = "⚠️ Error de conexión con el web service: " + e.getMessage();
			}
		} else {
			mensaje = "⚠️ Por favor, complete todos los campos antes de continuar.";
		}
	}

	/**
	 * Acción ejecutada al hacer clic en el botón "IngresoMuchos". Ejecuta un bucle
	 * durante 1 minuto realizando llamadas al WebService. Todo el proceso es
	 * síncrono, bloqueando el navegador durante 1 minuto completo para demostrar el
	 * retraso.
	 */
	public void ingresoMuchos() {
		long startTime = System.currentTimeMillis();
		long duration = 30 * 1000; // 1 minuto
		int count = 0;

		try {
			HttpClient client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
					.connectTimeout(Duration.ofSeconds(10)).build();

			while (System.currentTimeMillis() - startTime < duration) {
				// Obtenemos la fecha y hora del sistema como cadena
				String fechaHora = java.time.LocalDateTime.now().toString();

				// Json con datos de fecha y hora, y correo fijo
				String jsonBody = String.format(
						"{\"nombres\":\"%s\",\"apellido\":\"%s\",\"correo\":\"vllumiquinga@gmail.com\"}", fechaHora,
						fechaHora);

				HttpRequest request = HttpRequest.newBuilder()
						.uri(URI.create("http://localhost:8080/capacitaciongye-ws/api/capacitacion/crearContacto"))
						.header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(jsonBody))
						.build();

				HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

				if (response.statusCode() >= 200 && response.statusCode() < 300) {
					count++;
				}
			}

			this.mensaje = "✅ Proceso masivo finalizado. Tiempo: 30 segs. Total creados: " + count;
			System.out.println(this.mensaje);

		} catch (Exception e) {
			e.printStackTrace();
			this.mensaje = "⚠️ Excepción en proceso masivo: " + e.getMessage();
		}
	}

	/**
	 * Acción ejecutada al hacer clic en el botón "IngresoHilos". Ejecuta un bucle
	 * durante 1 minuto realizando llamadas al WebService usando
	 * ManagedExecutorService. La llamada es asíncrona y no bloquea al cliente.
	 */
	public void ingresoHilos() {

		this.mensaje = "✅ El proceso masivo se inicio proceso en background (ManagedExecutorService) no espera respuesta y no bloquea el navegador. Tiempo estimado: 30 segs.";

		executorService.submit(() -> {
			long startTime = System.currentTimeMillis();
			long duration = 30 * 1000; // 1 minuto
			int count = 0;

			try {
				HttpClient client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
						.connectTimeout(Duration.ofSeconds(10)).build();

				while (System.currentTimeMillis() - startTime < duration) {
					String fechaHora = java.time.LocalDateTime.now().toString();

					String jsonBody = String.format(
							"{\"nombres\":\"%s\",\"apellido\":\"%s\",\"correo\":\"vllumiquinga@gmail.com\"}", fechaHora,
							fechaHora);

					HttpRequest request = HttpRequest.newBuilder()
							.uri(URI.create("http://localhost:8080/capacitaciongye-ws/api/capacitacion/crearContacto"))
							.header("Content-Type", "application/json")
							.POST(HttpRequest.BodyPublishers.ofString(jsonBody)).build();

					HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

					if (response.statusCode() >= 200 && response.statusCode() < 300) {
						count++;
					}
				}
				System.out.println("✅ Proceso masivo con ManagedExecutorService finalizado. Total creados: " + count);

			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}

	/**
	 * Acción ejecutada al hacer clic en el botón "IngresoCalendarizado". Ejecuta
	 * llamadas al WebService periódicamente usando schedulerAtFixedRate por 30
	 * segundos.
	 */
	public void ingresoCalendarizado() {
		this.mensaje = "✅ Iniciando proceso calendarizado (ScheduledExecutorService) ejecutando peticiones por 30 segs. Revisa las notificaciones en pantalla.";

		try {
			HttpClient client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
					.connectTimeout(Duration.ofSeconds(10)).build();

			Runnable task = new Runnable() {
				@Override
				public void run() {
					try {
						String fechaHora = java.time.LocalDateTime.now().toString();

						String jsonBody = String.format(
								"{\"nombres\":\"%s (Calendarizado)\",\"apellido\":\"%s\",\"correo\":\"vllumiquinga@gmail.com\"}",
								fechaHora, fechaHora);

						HttpRequest request = HttpRequest.newBuilder()
								.uri(URI.create(
										"http://localhost:8080/capacitaciongye-ws/api/capacitacion/crearContacto"))
								.header("Content-Type", "application/json")
								.POST(HttpRequest.BodyPublishers.ofString(jsonBody)).build();

						client.send(request, HttpResponse.BodyHandlers.ofString());
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			};

			// Ejecuta inmediatamente la tarea (0 delay) y luego de nuevo cada 100
			// milisegundos.
			final ScheduledFuture<?> futureTask = scheduler.scheduleAtFixedRate(task, 0, 10, TimeUnit.SECONDS);

			// Programamos la detención general de la tarea después de 30 segundos exactos.
			scheduler.schedule(() -> {
				futureTask.cancel(false);
				System.out.println("✅ Ejecución del ScheduledExecutor finalizada después de 30 segundos.");
			}, 30, TimeUnit.SECONDS);

		} catch (Exception e) {
			e.printStackTrace();
			this.mensaje = "⚠️ Error al iniciar tarea programada: " + e.getMessage();
		}
	}

	/**
	 * Acción ejecutada al hacer clic en el botón "Ejecutar Batch". Ejecuta el
	 * entorno Jakarta Batch para procesar el CSV.
	 */
	public void ejecutarBatch() {
		try {
			jakarta.batch.operations.JobOperator jobOperator = jakarta.batch.runtime.BatchRuntime.getJobOperator();
			long executionId = jobOperator.start("jobGye", new java.util.Properties());

			this.mensaje = "✅ Job de Batch iniciado (ID: " + executionId
					+ "). Revisa la consola y las notificaciones WS.";
			System.out.println(this.mensaje);

			JobExecution execution;

			while (true) {

				execution = jobOperator.getJobExecution(executionId);

				if (execution.getBatchStatus() != jakarta.batch.runtime.BatchStatus.STARTED
						&& execution.getBatchStatus() != jakarta.batch.runtime.BatchStatus.STARTING) {
					break;
				}

				Thread.sleep(1000);
			}

			// 📊 REPORTE
			StringBuilder reporte = new StringBuilder();
			reporte.append("===== REPORTE FINAL =====\n");
			reporte.append("Estado: ").append(execution.getBatchStatus()).append("\n");
			reporte.append("Inicio: ").append(execution.getStartTime()).append("\n");
			reporte.append("Fin: ").append(execution.getEndTime()).append("\n\n");

			List<StepExecution> steps = jobOperator.getStepExecutions(executionId);

			for (StepExecution step : steps) {
				reporte.append("Step: ").append(step.getStepName()).append("\n");
				
				// Extraemos los valores clave en vez de imprimir los objetos de memoria
				long leidos = 0, escritos = 0, saltados = 0;
				for (jakarta.batch.runtime.Metric m : step.getMetrics()) {
					if (m.getType() == jakarta.batch.runtime.Metric.MetricType.READ_COUNT) leidos = m.getValue();
					if (m.getType() == jakarta.batch.runtime.Metric.MetricType.WRITE_COUNT) escritos = m.getValue();
					if (m.getType() == jakarta.batch.runtime.Metric.MetricType.READ_SKIP_COUNT) saltados = m.getValue();
				}
				
				reporte.append("Leídos: ").append(leidos).append("\n");
				reporte.append("Escritos: ").append(escritos).append("\n");
				reporte.append("Saltados: ").append(saltados).append("\n");
				reporte.append("Estado Step: ").append(step.getBatchStatus().name()).append("\n");
				reporte.append("Fin Step: ").append(step.getEndTime()).append("\n");
			}
			
			this.reporteBatch = reporte.toString();
			System.out.println(this.reporteBatch);

		} catch (Exception e) {
			e.printStackTrace();
			this.mensaje = "⚠️ Error al arrancar el job: " + e.getMessage();
		}
	}

	// ─── Getters y Setters ─────────────────────────────────────────────────────

	public String getReporteBatch() {
		return reporteBatch;
	}

	public void setReporteBatch(String reporteBatch) {
		this.reporteBatch = reporteBatch;
	}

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
