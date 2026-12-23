package pe.edu.iesptecnojuliaca.codelab.model;

import java.util.List;

/**
 * Curso del catálogo de DevAula (semana 02: ficha completa).
 */
public class Curso {

    private final int id;
    private final String slug;
    private final String titulo;
    private final String resumen;
    private final String descripcion;
    private final String nivel;
    private final int duracionHoras;
    private final double valoracion;
    private final List<String> tematicas;
    private final String instructor;
    private final double precio;
    private final String meta;
    private final List<String> temario;

    public Curso(int id, String slug, String titulo, String resumen, String descripcion, String nivel,
                 int duracionHoras, double valoracion, List<String> tematicas, String instructor,
                 double precio, String meta, List<String> temario) {
        this.id = id;
        this.slug = slug;
        this.titulo = titulo;
        this.resumen = resumen;
        this.descripcion = descripcion;
        this.nivel = nivel;
        this.duracionHoras = duracionHoras;
        this.valoracion = valoracion;
        this.tematicas = List.copyOf(tematicas);
        this.instructor = instructor;
        this.precio = precio;
        this.meta = meta;
        this.temario = List.copyOf(temario);
    }

    public int getId() {
        return id;
    }

    public String getSlug() {
        return slug;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getResumen() {
        return resumen;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getNivel() {
        return nivel;
    }

    public int getDuracionHoras() {
        return duracionHoras;
    }

    public double getValoracion() {
        return valoracion;
    }

    public List<String> getTematicas() {
        return tematicas;
    }

    public String getInstructor() {
        return instructor;
    }

    public double getPrecio() {
        return precio;
    }

    public String getMeta() {
        return meta;
    }

    public List<String> getTemario() {
        return temario;
    }
}
