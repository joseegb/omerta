package es.unex.mdai.omerta.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "inspecciones_fbi")
public class InspeccionFBI {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "agente_a_cargo", nullable = false, length = 50)
    private String agenteACargo;

    @Column(name = "puntuacion_sospecha", nullable = false)
    private int puntuacionSospecha;

    @Column(nullable = false)
    private boolean superada;

    @Column(length = 280)
    private String observaciones;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @ManyToOne(optional = false)
    @JoinColumn(name = "negocio_id")
    @JsonIgnore
    private NegocioLegal negocio;

    public InspeccionFBI() {
    }

    public InspeccionFBI(String agenteACargo, int puntuacionSospecha, boolean superada,
                         String observaciones, LocalDateTime fecha) {
        this.agenteACargo = agenteACargo;
        this.puntuacionSospecha = puntuacionSospecha;
        this.superada = superada;
        this.observaciones = observaciones;
        this.fecha = fecha;
    }

    public String getIndicadorSospecha() {
        int nivel = Math.max(1, Math.min(5, (int) Math.ceil(puntuacionSospecha / 2.0)));
        return "▲".repeat(nivel) + "△".repeat(5 - nivel);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAgenteACargo() { return agenteACargo; }
    public void setAgenteACargo(String agenteACargo) { this.agenteACargo = agenteACargo; }

    public int getPuntuacionSospecha() { return puntuacionSospecha; }
    public void setPuntuacionSospecha(int puntuacionSospecha) { this.puntuacionSospecha = puntuacionSospecha; }

    public boolean isSuperada() { return superada; }
    public void setSuperada(boolean superada) { this.superada = superada; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public NegocioLegal getNegocio() { return negocio; }
    public void setNegocio(NegocioLegal negocio) { this.negocio = negocio; }
}