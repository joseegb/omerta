package es.unex.mdai.omerta.controller;

import es.unex.mdai.omerta.model.NegocioLegal;
import es.unex.mdai.omerta.service.NegocioLegalService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/negocios")
public class NegocioLegalController {

    private final NegocioLegalService negocioService;
    private final String nombreOrganizacion;
    private final String fbiTipoBusca;
    private final int incrementoRiesgo;

    public NegocioLegalController(NegocioLegalService negocioService,
                                  @Value("${omerta.nombre:OMERTÀ App}") String nombreOrganizacion,
                                  @Value("${omerta.fbi.tipo-objetivo:RESTAURANTE}") String fbiTipoBusca,
                                  @Value("${omerta.fbi.incremento-riesgo:2}") int incrementoRiesgo) {
        this.negocioService = negocioService;
        this.nombreOrganizacion = nombreOrganizacion;
        this.fbiTipoBusca = fbiTipoBusca;
        this.incrementoRiesgo = incrementoRiesgo;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String sector, Model model) {
        boolean filtrar = sector != null && !sector.isBlank();
        List<NegocioLegal> lista = filtrar
                ? negocioService.buscarPorSector(sector)
                : negocioService.obtenerTodos();

        model.addAttribute("nombreOrganizacion", nombreOrganizacion);
        model.addAttribute("negocios", lista);
        model.addAttribute("sectores", negocioService.obtenerTodosLosSectores());
        model.addAttribute("sectorSeleccionado", filtrar ? sector : null);
        model.addAttribute("fbiTipoBusca", fbiTipoBusca);
        model.addAttribute("incrementoRiesgo", incrementoRiesgo);

        return "omerta";
    }

    @GetMapping("/nuevo")
    public String formularioNuevo(Model model) {
        model.addAttribute("negocio", new NegocioLegal());
        model.addAttribute("nombreOrganizacion", nombreOrganizacion);
        model.addAttribute("sectores", negocioService.obtenerTodosLosSectores());
        return "nuevo-negocio";
    }

    @PostMapping("/nuevo")
    public String guardarNuevo(@ModelAttribute NegocioLegal negocio,
                               @RequestParam Long sectorId,
                               Model model,
                               RedirectAttributes redirectAttributes) {

        if (negocio.getIngresosLegales() < 0 || negocio.getDineroBlanqueado() < 0) {
            model.addAttribute("error", "Los ingresos y el dinero blanqueado no pueden ser negativos.");
            model.addAttribute("nombreOrganizacion", nombreOrganizacion);
            model.addAttribute("sectores", negocioService.obtenerTodosLosSectores());
            return "nuevo-negocio";
        }

        if (negocio.getLvlRiesgoFBI() < 1 || negocio.getLvlRiesgoFBI() > 10) {
            model.addAttribute("error", "El riesgo FBI debe estar entre 1 y 10.");
            model.addAttribute("nombreOrganizacion", nombreOrganizacion);
            model.addAttribute("sectores", negocioService.obtenerTodosLosSectores());
            return "nuevo-negocio";
        }

        NegocioLegal guardado = negocioService.añadir(negocio, sectorId);
        redirectAttributes.addFlashAttribute("mensaje",
                "¡Negocio '" + guardado.getNombre() + "' registrado correctamente (ID: " + guardado.getId() + ")!");

        return "redirect:/negocios";
    }
    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        NegocioLegal negocio = negocioService.obtenerPorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Negocio no encontrado con ID: " + id));

        model.addAttribute("nombreOrganizacion", nombreOrganizacion);
        model.addAttribute("negocio", negocio);
        return "detalle-negocio";
    }
}