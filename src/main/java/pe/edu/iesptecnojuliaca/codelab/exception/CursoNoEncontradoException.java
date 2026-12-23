package pe.edu.iesptecnojuliaca.codelab.exception;

public class CursoNoEncontradoException extends RuntimeException {

    private final int id;

    public CursoNoEncontradoException(int id) {
        super("No existe un curso con id " + id);
        this.id = id;
    }

    public int getId() {
        return id;
    }
}
