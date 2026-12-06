package es.unex.mdai.omerta.dto;

import es.unex.mdai.omerta.model.Sector;

public record SectorDTO(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        int riesgoBaseFBI
) {
    public static SectorDTO fromEntity(Sector s) {
        return new SectorDTO(
                s.getId(),
                s.getCodigo(),
                s.getNombre(),
                s.getDescripcion(),
                s.getRiesgoBaseFBI()
        );
    }
}