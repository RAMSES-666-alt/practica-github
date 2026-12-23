package pe.edu.iesptecnojuliaca.codelab.model;

/**
 * Tarea personal del gestor de estudio de la portada.
 */
public class Tarea {

    private final long id;
    private final String titulo;
    private boolean completada;

    public Tarea(long id, String titulo, boolean completada) {
        this.id = id;
        this.titulo = titulo;
        this.completada = completada;
    }

    public long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public boolean isCompletada() {
        return completada;
    }

    public void setCompletada(boolean completada) {
        this.completada = completada;
    }
}
