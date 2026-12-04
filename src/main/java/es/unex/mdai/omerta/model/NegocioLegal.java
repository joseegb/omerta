package es.unex.mdai.omerta.model;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "negocios_legales")
public class NegocioLegal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(nullable = false, length = 50)
    private String encargado;

    @Column(name = "ingresos_legales", nullable = false)
    private double ingresosLegales;

    @Column(name = "dinero_blanqueado", nullable = false)
    private double dineroBlanqueado;

    @Column(name = "lvl_riesgo_fbi", nullable = false)
    private int lvlRiesgoFBI;

    @Column(name = "inspecciones_superadas")
    private Integer inspeccionesSuperadas;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_operativo", nullable = false, length = 25)
    private EstadoNegocio estadoOperativo;

    @Column(nullable = false)
    private boolean activo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sector_id", nullable = false)
    private Sector sector;

    public NegocioLegal() {
        this.activo = true;
        this.estadoOperativo = EstadoNegocio.OPERATIVO;
    }

    public NegocioLegal(String nombre, Sector sector, String encargado,
                        double ingresosLegales, double dineroBlanqueado,
                        int lvlRiesgoFBI, Integer inspeccionesSuperadas, boolean activo) {
        this.nombre = nombre;
        this.sector = sector;
        this.encargado = encargado;
        this.ingresosLegales = ingresosLegales;
        this.dineroBlanqueado = dineroBlanqueado;
        this.lvlRiesgoFBI = lvlRiesgoFBI;
        this.inspeccionesSuperadas = inspeccionesSuperadas;
        this.activo = activo;
        this.estadoOperativo = activo
                ? (lvlRiesgoFBI >= 7 ? EstadoNegocio.EN_INVESTIGACION : EstadoNegocio.OPERATIVO)
                : EstadoNegocio.CLAUSURADO;
    }

    // Valores calculados (no generan columna en BD)
    public double getIngresoTotalReal() {
        return this.ingresosLegales + this.dineroBlanqueado;
    }

    public double getPorcentajeBlanqueo() {
        double total = getIngresoTotalReal();
        return total == 0 ? 0.0 : (this.dineroBlanqueado / total) * 100.0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEncargado() { return encargado; }
    public void setEncargado(String encargado) { this.encargado = encargado; }

    public double getIngresosLegales() { return ingresosLegales; }
    public void setIngresosLegales(double ingresosLegales) { this.ingresosLegales = ingresosLegales; }

    public double getDineroBlanqueado() { return dineroBlanqueado; }
    public void setDineroBlanqueado(double dineroBlanqueado) { this.dineroBlanqueado = dineroBlanqueado; }

    public int getLvlRiesgoFBI() { return lvlRiesgoFBI; }
    public void setLvlRiesgoFBI(int lvlRiesgoFBI) { this.lvlRiesgoFBI = lvlRiesgoFBI; }

    public Integer getInspeccionesSuperadas() { return inspeccionesSuperadas; }
    public void setInspeccionesSuperadas(Integer inspeccionesSuperadas) { this.inspeccionesSuperadas = inspeccionesSuperadas; }

    public EstadoNegocio getEstadoOperativo() { return estadoOperativo; }
    public void setEstadoOperativo(EstadoNegocio estadoOperativo) { this.estadoOperativo = estadoOperativo; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) {
        this.activo = activo;
        if (!activo) {
            this.estadoOperativo = EstadoNegocio.CLAUSURADO;
        }
    }

    public Sector getSector() { return sector; }
    public void setSector(Sector sector) { this.sector = sector; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NegocioLegal that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}