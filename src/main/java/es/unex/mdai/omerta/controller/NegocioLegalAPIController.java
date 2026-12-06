package es.unex.mdai.omerta.controller;

import es.unex.mdai.omerta.dto.NegocioDTO;
import es.unex.mdai.omerta.model.NegocioLegal;
import es.unex.mdai.omerta.repository.NegocioResumen;
import es.unex.mdai.omerta.service.NegocioLegalService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import es.unex.mdai.omerta.service.ConflictoBlanqueoException;
import java.util.List;

@RestController
@RequestMapping("/api/negocios")
public class NegocioLegalAPIController {

    private final NegocioLegalService negocioService;

    public NegocioLegalAPIController(NegocioLegalService negocioService) {
        this.negocioService = negocioService;
    }

    @GetMapping
    public Page<NegocioDTO> listar(
            @RequestParam(required = false) String sector,
            @PageableDefault(size = 6, sort = "id") Pageable pageable) {
        return negocioService.obtenerPaginados(sector, pageable)
                .map(NegocioDTO::fromEntity);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String manejarArgumentoInvalido(IllegalArgumentException ex) {
        return ex.getMessage();
    }

    @GetMapping("/{id}")
    public NegocioDTO obtenerPorId(@PathVariable Long id) {
        return negocioService.obtenerPorId(id)
                .map(NegocioDTO::fromEntity)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Negocio no encontrado con ID: " + id));
    }

    @GetMapping("/sector/{codigo}")
    public List<NegocioDTO> buscarPorSectorEnRuta(@PathVariable String codigo) {
        return negocioService.buscarPorSector(codigo).stream()
                .map(NegocioDTO::fromEntity)
                .toList();
    }

    @GetMapping("/riesgo")
    public List<NegocioDTO> buscarPorRiesgoMinimo(@RequestParam(defaultValue = "5") int min) {
        return negocioService.buscarPorRiesgoMinimo(min).stream()
                .map(NegocioDTO::fromEntity)
                .toList();
    }

    @GetMapping("/rango-riesgo")
    public List<NegocioDTO> buscarPorRangoRiesgo(@RequestParam int min, @RequestParam int max) {
        return negocioService.buscarPorRangoRiesgo(min, max).stream()
                .map(NegocioDTO::fromEntity)
                .toList();
    }

    @GetMapping("/buscar")
    public List<NegocioDTO> buscarPorNombre(@RequestParam String q) {
        return negocioService.buscarPorNombre(q).stream()
                .map(NegocioDTO::fromEntity)
                .toList();
    }

    @GetMapping("/volumen-alto")
    public List<NegocioDTO> buscarPorVolumenTotal(@RequestParam(defaultValue = "100000") double minTotal) {
        return negocioService.buscarActivosConVolumenMinimo(minTotal).stream()
                .map(NegocioDTO::fromEntity)
                .toList();
    }

    @GetMapping("/resumen")
    public List<NegocioResumen> obtenerResumen() {
        return negocioService.obtenerResumenActivos();
    }
    @PostMapping("/{id}/blanquear")
    public NegocioDTO registrarBlanqueo(@PathVariable Long id, @RequestParam double cantidad) {
        NegocioLegal actualizado = negocioService.registrarBlanqueo(id, cantidad);
        return NegocioDTO.fromEntity(actualizado);
    }

    @ExceptionHandler(ConflictoBlanqueoException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String manejarConflictoTransaccional(ConflictoBlanqueoException ex) {
        return ex.getMessage();
    }
}