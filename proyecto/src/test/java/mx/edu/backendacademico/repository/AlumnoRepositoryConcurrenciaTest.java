package mx.edu.backendacademico.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import mx.edu.backendacademico.domain.Alumno;
import mx.edu.backendacademico.domain.EstatusAlumno;
import mx.edu.backendacademico.exception.MatriculaDuplicadaException;
import org.junit.jupiter.api.Test;

class AlumnoRepositoryConcurrenciaTest {
    @Test
    void dosTareasConLaMismaMatriculaProducenUnGuardadoYUnConflicto() throws Exception {
        var repository = new AlumnoRepositoryEnMemoria();
        var listos = new CountDownLatch(2);
        var inicio = new CountDownLatch(1);

        try (var pool = Executors.newFixedThreadPool(2)) {
            var tarea1 = pool.submit(() -> intentarGuardar(repository, "Ana", listos, inicio));
            var tarea2 = pool.submit(() -> intentarGuardar(repository, "Luis", listos, inicio));

            assertTrue(listos.await(5, TimeUnit.SECONDS), "Las dos tareas deben quedar listas");
            inicio.countDown();
            var resultado1 = tarea1.get(5, TimeUnit.SECONDS);
            var resultado2 = tarea2.get(5, TimeUnit.SECONDS);

            assertEquals(1, (resultado1 ? 1 : 0) + (resultado2 ? 1 : 0),
                "Debe guardarse exactamente un alumno");
            assertEquals(1, repository.buscarTodos().size(), "Debe existir exactamente un registro");
            assertTrue(repository.existePorMatricula("A-100"));
        }
    }

    private boolean intentarGuardar(AlumnoRepository repository, String nombre,
                                   CountDownLatch listos, CountDownLatch inicio) throws Exception {
        listos.countDown();
        inicio.await();
        try {
            repository.guardar(new Alumno(null, "A-100", nombre,
                nombre.toLowerCase() + "@u.mx", EstatusAlumno.ACTIVO));
            return true;
        } catch (MatriculaDuplicadaException conflicto) {
            return false;
        }
    }
}
