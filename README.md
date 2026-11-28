# Unidad 04 — IoC, dependencias, beans y concurrencia

El proyecto parte de `U04_inicio` y agrega el almacenamiento en memoria, el servicio de alumnos, errores de dominio, el `Clock` como dependencia configurable y un bean para observar el ciclo de vida de Spring. La solución del profesor se usó para contrastar la implementación.

## Reto de concurrencia

`AlumnoRepositoryConcurrenciaTest` prepara dos tareas en un `ExecutorService`. Ambas señalan que están listas con un `CountDownLatch` y esperan una segunda señal antes de intentar guardar la matrícula `A-100`. La prueba comprueba que termina un guardado y queda exactamente un registro; si la otra operación no obtiene el monitor a tiempo para validar y escribir, recibe `MatriculaDuplicadaException`.

Un `AtomicLong` aislado solo vuelve atómico el incremento del identificador. No hace indivisible la secuencia “buscar si ya existe la matrícula y luego insertarla”; ambas tareas podrían observar que está libre antes de que alguna escriba. Por eso el repositorio sincroniza el chequeo y la escritura con el mismo monitor. Esta prueba observa dos tareas en una ejecución concreta: no demuestra que cubra todos los posibles entrelazados.

## Verificación y evidencia

- `evidencia/pruebas-maven.txt`: `./mvnw -B test`, 5 pruebas, 0 fallas, 0 errores.
- `evidencia/respuesta-http.txt`: respuesta HTTP 200 de `/api/v1/saludo` y observación del cierre ordenado.

Para ejecutar localmente: `./mvnw spring-boot:run`. La ruta de saludo responde en `http://localhost:8080/api/v1/saludo`.

Para la tarea de Teams de U04, subir `U04-entrega.zip` como archivo adjunto. El ZIP contiene el proyecto y las evidencias; no incluye el directorio generado `target`.
