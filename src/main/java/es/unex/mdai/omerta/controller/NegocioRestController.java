package es.unex.mdai.omerta.controller;

import es.unex.mdai.omerta.dto.NegocioDTO;
import es.unex.mdai.omerta.model.InspeccionFBI;
import es.unex.mdai.omerta.repository.NegocioResumen;
import es.unex.mdai.omerta.service.BlanqueoNoPermitidoException;
import es.unex.mdai.omerta.service.NegocioService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/negocios")
public class NegocioRestController {

    private final NegocioService negocioService;

    public NegocioRestController(NegocioService negocioService) {
        this.negocioService = negocioService;
    }

    @GetMapping
    public Page<NegocioDTO> listar(@RequestParam(required = false) String sector,
                                   @PageableDefault(size = 6, sort = "id") Pageable pageable) {
        return negocioService.buscarPagina(sector, pageable).map(NegocioDTO::from);
    }

    @GetMapping("/{id}")
    public NegocioDTO obtener(@PathVariable Long id) {
        return negocioService.buscarPorId(id)
                .map(NegocioDTO::from)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe ningún negocio con id " + id));
    }

    @GetMapping("/sector/{codigo}")
    public List<NegocioDTO> porSector(@PathVariable String codigo) {
        return negocioService.buscarPorSector(codigo).stream().map(NegocioDTO::from).toList();
    }

    @GetMapping("/buscar")
    public List<NegocioDTO> buscar(@RequestParam String q) {
        return negocioService.buscar(q).stream().map(NegocioDTO::from).toList();
    }

    @GetMapping("/riesgo")
    public List<NegocioDTO> porRiesgo(@RequestParam(defaultValue = "5") int min) {
        return negocioService.buscarPorRiesgoMinimo(min).stream().map(NegocioDTO::from).toList();
    }

    @GetMapping("/rango-riesgo")
    public List<NegocioDTO> porRangoRiesgo(@RequestParam int min, @RequestParam int max) {
        return negocioService.buscarPorRangoRiesgo(min, max).stream().map(NegocioDTO::from).toList();
    }

    @GetMapping("/volumen-alto")
    public List<NegocioDTO> volumenAlto(@RequestParam(defaultValue = "100000") double minTotal) {
        return negocioService.buscarVolumenAlto(minTotal).stream().map(NegocioDTO::from).toList();
    }

    @GetMapping("/resumen")
    public List<NegocioResumen> resumen() {
        return negocioService.obtenerResumenActivos();
    }

    @PostMapping("/operacion-sector")
    public int operacionSector(@RequestParam Long sectorId, @RequestParam double cantidad) {
        try {
            return negocioService.aplicarBlanqueoPorSector(sectorId, cantidad).size();
        } catch (BlanqueoNoPermitidoException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, ex.getMessage(), ex);
        }
    }

    @PostMapping("/{id}/inspecciones")
    @ResponseStatus(HttpStatus.CREATED)
    public InspeccionFBI crearInspeccion(@PathVariable Long id, @RequestBody InspeccionFBI inspeccion) {
        return negocioService.anadirInspeccion(id, inspeccion);
    }

    @DeleteMapping("/{id}/inspecciones/{inspeccionId}")
    public ResponseEntity<Void> borrarInspeccion(@PathVariable Long id, @PathVariable Long inspeccionId) {
        negocioService.borrarInspeccion(id, inspeccionId);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String manejarArgumentoInvalido(IllegalArgumentException ex) {
        return ex.getMessage();
    }
}