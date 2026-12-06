package es.unex.mdai.omerta.controller;

import es.unex.mdai.omerta.model.NegocioLegal;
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
    public List<NegocioLegal> listar(@RequestParam(required = false) String sector) {
        if (sector != null && !sector.isBlank()) {
            return negocioService.buscarPorSector(sector);
        }
        return negocioService.obtenerTodos();
    }

    @GetMapping("/{id}")
    public NegocioLegal obtenerPorId(@PathVariable Long id) {
        return negocioService.obtenerPorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Negocio no encontrado con ID: " + id));
    }

    @GetMapping("/sector/{codigo}")
    public List<NegocioLegal> buscarPorSectorEnRuta(@PathVariable String codigo) {
        return negocioService.buscarPorSector(codigo);
    }

    @GetMapping("/riesgo")
    public List<NegocioLegal> buscarPorRiesgoMinimo(@RequestParam(defaultValue = "5") int min) {
        return negocioService.buscarPorRiesgoMinimo(min);
    }

    @GetMapping("/rango-riesgo")
    public List<NegocioLegal> buscarPorRangoRiesgo(@RequestParam int min, @RequestParam int max) {
        return negocioService.buscarPorRangoRiesgo(min, max);
    }

    @GetMapping("/buscar")
    public List<NegocioLegal> buscarPorNombre(@RequestParam String q) {
        return negocioService.buscarPorNombre(q);
    }

    @GetMapping("/volumen-alto")
    public List<NegocioLegal> buscarPorVolumenTotal(@RequestParam(defaultValue = "100000") double minTotal) {
        return negocioService.buscarActivosConVolumenMinimo(minTotal);
    }

    @GetMapping("/resumen")
    public List<NegocioResumen> obtenerResumen() {
        return negocioService.obtenerResumenActivos();
    }
}