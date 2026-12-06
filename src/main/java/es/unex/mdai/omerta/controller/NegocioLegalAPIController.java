package es.unex.mdai.omerta.controller;

import es.unex.mdai.omerta.dto.NegocioDTO;
import es.unex.mdai.omerta.repository.NegocioResumen;
import es.unex.mdai.omerta.service.NegocioLegalService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/negocios")
public class NegocioLegalAPIController {

    private final NegocioLegalService negocioService;

    public NegocioLegalAPIController(NegocioLegalService negocioService) {
        this.negocioService = negocioService;
    }

    @GetMapping
    public List<NegocioDTO> listar(@RequestParam(required = false) String sector) {
        var lista = (sector != null && !sector.isBlank())
                ? negocioService.buscarPorSector(sector)
                : negocioService.obtenerTodos();
        return lista.stream().map(NegocioDTO::fromEntity).toList();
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
}