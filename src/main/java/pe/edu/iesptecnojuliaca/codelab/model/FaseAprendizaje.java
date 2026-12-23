package pe.edu.iesptecnojuliaca.codelab.model;

import java.util.List;

/**
 * Fase de la ruta de aprendizaje: número, título, descripción, resultados esperados y cursos.
 */
public class FaseAprendizaje {

    private final int numero;
    private final String titulo;
    private final String descripcion;
    private final List<String> resultados;
    private final List<Curso> cursos;

    public FaseAprendizaje(int numero, String titulo, String descripcion, List<String> resultados, List<Curso> cursos) {
        this.numero = numero;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.resultados = List.copyOf(resultados);
        this.cursos = List.copyOf(cursos);
    }

    public int getNumero() {
        return numero;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public List<String> getResultados() {
        return resultados;
    }

    public List<Curso> getCursos() {
        return cursos;
    }
}
