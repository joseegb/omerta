package es.unex.mdai.omerta.controller;

import es.unex.mdai.omerta.dto.NegocioDTO;
import es.unex.mdai.omerta.dto.SectorDTO;
import es.unex.mdai.omerta.service.NegocioLegalService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/sectores")
public class SectorAPIController {

    private final NegocioLegalService negocioService;

    public SectorAPIController(NegocioLegalService negocioService) {
        this.negocioService = negocioService;
    }

    @GetMapping
    public List<SectorDTO> listarSectores() {
        return negocioService.obtenerTodosLosSectores().stream()
                .map(SectorDTO::fromEntity)
                .toList();
    }

    @GetMapping("/{id}/negocios")
    public List<NegocioDTO> listarNegociosDeSector(@PathVariable Long id) {
        return negocioService.buscarPorSectorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Sector no encontrado con ID: " + id))
                .stream()
                .map(NegocioDTO::fromEntity)
                .toList();
    }
}