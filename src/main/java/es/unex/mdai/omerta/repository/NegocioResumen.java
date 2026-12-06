package es.unex.mdai.omerta.repository;

import es.unex.mdai.omerta.model.EstadoNegocio;

public record NegocioResumen(
        Long id,
        String nombre,
        String encargado,
        int lvlRiesgoFBI,
        EstadoNegocio estadoOperativo
) {}