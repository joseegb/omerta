package es.unex.mdai.omerta.model;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "sectores")
public class Sector {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(length = 250)
    private String descripcion;

    @Column(name = "riesgo_base_fbi", nullable = false)
    private int riesgoBaseFBI;

    protected Sector() {
        // Constructor sin argumentos requerido por JPA
    }

    public Sector(String codigo, String nombre, String descripcion, int riesgoBaseFBI) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.riesgoBaseFBI = riesgoBaseFBI;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getRiesgoBaseFBI() { return riesgoBaseFBI; }
    public void setRiesgoBaseFBI(int riesgoBaseFBI) { this.riesgoBaseFBI = riesgoBaseFBI; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Sector sector)) return false;
        return id != null && Objects.equals(id, sector.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}