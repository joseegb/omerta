package es.unex.mdai.omerta.dto;

import es.unex.mdai.omerta.model.EstadoNegocio;
import es.unex.mdai.omerta.model.NegocioLegal;

public record NegocioDTO(
        Long id,
        String nombre,
        String encargado,
        double ingresosLegales,
        double dineroBlanqueado,
        double ingresoTotalReal,
        double porcentajeBlanqueo,
        int lvlRiesgoFBI,
        Integer inspeccionesSuperadas,
        EstadoNegocio estadoOperativo,
        boolean activo,
        Long sectorId,
        String sectorCodigo,
        String sectorNombre
) {
    public static NegocioDTO fromEntity(NegocioLegal n) {
        return new NegocioDTO(
                n.getId(),
                n.getNombre(),
                n.getEncargado(),
                n.getIngresosLegales(),
                n.getDineroBlanqueado(),
                n.getIngresoTotalReal(),
                n.getPorcentajeBlanqueo(),
                n.getLvlRiesgoFBI(),
                n.getInspeccionesSuperadas(),
                n.getEstadoOperativo(),
                n.isActivo(),
                n.getSector().getId(),
                n.getSector().getCodigo(),
                n.getSector().getNombre()
        );
    }
}