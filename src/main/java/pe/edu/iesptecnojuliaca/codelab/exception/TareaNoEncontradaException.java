package pe.edu.iesptecnojuliaca.codelab.exception;

public class TareaNoEncontradaException extends RuntimeException {

    private final long id;

    public TareaNoEncontradaException(long id) {
        super("No existe una tarea con id " + id);
        this.id = id;
    }

    public long getId() {
        return id;
    }
}
