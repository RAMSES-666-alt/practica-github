package pe.edu.iesptecnojuliaca.codelab.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pe.edu.iesptecnojuliaca.codelab.exception.TareaInvalidaException;
import pe.edu.iesptecnojuliaca.codelab.exception.TareaNoEncontradaException;
import pe.edu.iesptecnojuliaca.codelab.model.Tarea;
import pe.edu.iesptecnojuliaca.codelab.repository.TareaRepository;

/**
 * Semana 03 · Pruebas unitarias de TareaService con Mockito.
 * El repositorio se simula para aislar la lógica de negocio (no se toca la base en memoria).
 */
@ExtendWith(MockitoExtension.class)
class TareaServiceTest {

    @Mock
    private TareaRepository tareaRepository;

    private TareaService servicio;

    @BeforeEach
    void configurar() {
        servicio = new TareaService(tareaRepository);
    }

    @Test
    @DisplayName("Crear una tarea válida la guarda pendiente y con el título recortado")
    void crearTareaValidaLaGuardaPendienteConTituloLimpio() {
        when(tareaRepository.guardar(any(Tarea.class))).thenAnswer(invocacion -> {
            Tarea nueva = invocacion.getArgument(0);
            return new Tarea(10L, nueva.getTitulo(), nueva.isCompletada());
        });

        Tarea creada = servicio.crearTarea("  Practicar Mockito  ");

        assertEquals(10L, creada.getId());
        assertEquals("Practicar Mockito", creada.getTitulo());
        assertFalse(creada.isCompletada());

        ArgumentCaptor<Tarea> captor = ArgumentCaptor.forClass(Tarea.class);
        verify(tareaRepository, times(1)).guardar(captor.capture());
        assertEquals(0L, captor.getValue().getId());
        assertEquals("Practicar Mockito", captor.getValue().getTitulo());
    }

    @Test
    @DisplayName("Un título nulo, vacío o de solo espacios lanza TareaInvalidaException")
    void tituloNuloOVacioLanzaExcepcion() {
        TareaInvalidaException nulo = assertThrows(TareaInvalidaException.class, () -> servicio.crearTarea(null));
        assertThrows(TareaInvalidaException.class, () -> servicio.crearTarea(""));
        assertThrows(TareaInvalidaException.class, () -> servicio.crearTarea("   "));

        assertEquals("El título de la tarea es obligatorio.", nulo.getMessage());
        verifyNoInteractions(tareaRepository);
    }

    @Test
    @DisplayName("Un título de 80 caracteres (límite) se acepta")
    void tituloEnElLimiteSeAcepta() {
        String limite = "a".repeat(TareaService.TITULO_MAXIMO);
        when(tareaRepository.guardar(any(Tarea.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Tarea creada = servicio.crearTarea(limite);

        assertEquals(80, creada.getTitulo().length());
        verify(tareaRepository).guardar(any(Tarea.class));
    }

    @Test
    @DisplayName("Un título de 81 caracteres lanza TareaInvalidaException")
    void tituloMayorAlLimiteLanzaExcepcion() {
        String excedido = "a".repeat(TareaService.TITULO_MAXIMO + 1);

        TareaInvalidaException excepcion = assertThrows(TareaInvalidaException.class,
                () -> servicio.crearTarea(excedido));

        assertTrue(excepcion.getMessage().contains("80"));
        verifyNoInteractions(tareaRepository);
    }

    @Test
    @DisplayName("Completar alterna el estado de la tarea existente y la vuelve a guardar")
    void alternarCompletadaCambiaEstadoYGuarda() {
        Tarea tarea = new Tarea(1L, "Repasar JUnit", false);
        when(tareaRepository.buscarPorId(1L)).thenReturn(Optional.of(tarea));
        when(tareaRepository.guardar(any(Tarea.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Tarea resultado = servicio.alternarCompletada(1L);

        assertTrue(resultado.isCompletada());
        verify(tareaRepository).guardar(tarea);
    }

    @Test
    @DisplayName("Completar una tarea inexistente lanza TareaNoEncontradaException")
    void alternarTareaInexistenteLanzaExcepcion() {
        when(tareaRepository.buscarPorId(99L)).thenReturn(Optional.empty());

        TareaNoEncontradaException excepcion = assertThrows(TareaNoEncontradaException.class,
                () -> servicio.alternarCompletada(99L));

        assertEquals(99L, excepcion.getId());
        verify(tareaRepository, never()).guardar(any(Tarea.class));
    }

    @Test
    @DisplayName("Eliminar una tarea existente delega en el repositorio")
    void eliminarTareaExistente() {
        when(tareaRepository.eliminar(5L)).thenReturn(true);

        servicio.eliminarTarea(5L);

        verify(tareaRepository).eliminar(5L);
    }

    @Test
    @DisplayName("Eliminar una tarea inexistente lanza TareaNoEncontradaException")
    void eliminarTareaInexistenteLanzaExcepcion() {
        when(tareaRepository.eliminar(99L)).thenReturn(false);

        assertThrows(TareaNoEncontradaException.class, () -> servicio.eliminarTarea(99L));
        verify(tareaRepository).eliminar(99L);
    }

    @Test
    @DisplayName("Listar tareas devuelve la lista del repositorio")
    void listarTareasDevuelveLaListaDelRepositorio() {
        List<Tarea> tareas = List.of(new Tarea(1L, "Una", false), new Tarea(2L, "Otra", true));
        when(tareaRepository.listar()).thenReturn(tareas);

        assertSame(tareas, servicio.listarTareas());
        verify(tareaRepository).listar();
    }
}
