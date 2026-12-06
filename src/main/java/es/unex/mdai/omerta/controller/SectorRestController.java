package es.unex.mdai.omerta.controller;

import es.unex.mdai.omerta.dto.NegocioDTO;
import es.unex.mdai.omerta.model.Sector;
import es.unex.mdai.omerta.service.NegocioService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/sectores")
public class SectorRestController {

    private final NegocioService negocioService;

    public SectorRestController(NegocioService negocioService) {
        this.negocioService = negocioService;
    }

    @GetMapping
    public List<Sector> listar() {
        return negocioService.listarSectores();
    }

    @GetMapping("/{id}/negocios")
    public List<NegocioDTO> listarNegocios(@PathVariable Long id) {
        return negocioService.buscarPorSectorId(id).stream()
                .map(NegocioDTO::from)
                .toList();
    }
}