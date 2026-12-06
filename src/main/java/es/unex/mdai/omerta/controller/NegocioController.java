package es.unex.mdai.omerta.controller;

import es.unex.mdai.omerta.model.InspeccionFBI;
import es.unex.mdai.omerta.model.NegocioLegal;
import es.unex.mdai.omerta.model.Sector;
import es.unex.mdai.omerta.service.BlanqueoNoPermitidoException;
import es.unex.mdai.omerta.service.NegocioService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Locale;

@Controller
public class NegocioController {

    private final NegocioService negocioService;
    private final String nombreOrganizacion;
    private final String moneda;

    public NegocioController(NegocioService negocioService,
                             @Value("${omerta.nombre}") String nombreOrganizacion,
                             @Value("${omerta.moneda}") String moneda) {
        this.negocioService = negocioService;
        this.nombreOrganizacion = nombreOrganizacion;
        this.moneda = moneda;
    }

    @GetMapping("/negocios")
    public String listado(@RequestParam(required = false) String sector,
                          @PageableDefault(size = 6, sort = "id") Pageable pageable,
                          Model model) {
        boolean filtrar = sector != null && !sector.isBlank();
        Page<NegocioLegal> negocios = negocioService.buscarPagina(filtrar ? sector : null, pageable);

        String orden = pageable.getSort().stream()
                .findFirst()
                .map(o -> o.getProperty() + "," + o.getDirection().name().toLowerCase())
                .orElse("id,asc");

        model.addAttribute("nombreOrganizacion", nombreOrganizacion);
        model.addAttribute("moneda", moneda);
        model.addAttribute("sectores", negocioService.listarSectores());
        model.addAttribute("sectorSeleccionado", filtrar ? sector : null);
        model.addAttribute("negocios", negocios);
        model.addAttribute("orden", orden);
        return "omerta";
    }

    @GetMapping("/negocios/nuevo")
    public String formularioNuevo(Model model) {
        NegocioLegal nuevo = new NegocioLegal();
        nuevo.setSector(new Sector());
        model.addAttribute("negocio", nuevo);
        model.addAttribute("nombreOrganizacion", nombreOrganizacion);
        model.addAttribute("sectores", negocioService.listarSectores());
        return "nuevo-negocio";
    }

    @PostMapping("/negocios/nuevo")
    public String guardarNuevo(@ModelAttribute NegocioLegal negocio,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (negocio.getIngresosLegales() < 0 || negocio.getDineroBlanqueado() < 0) {
            model.addAttribute("error", "Los ingresos y el dinero blanqueado no pueden ser negativos.");
            model.addAttribute("nombreOrganizacion", nombreOrganizacion);
            model.addAttribute("sectores", negocioService.listarSectores());
            return "nuevo-negocio";
        }
        if (negocio.getLvlRiesgoFBI() < 1 || negocio.getLvlRiesgoFBI() > 10) {
            model.addAttribute("error", "El riesgo FBI debe estar entre 1 y 10.");
            model.addAttribute("nombreOrganizacion", nombreOrganizacion);
            model.addAttribute("sectores", negocioService.listarSectores());
            return "nuevo-negocio";
        }

        NegocioLegal guardado = negocioService.anadir(negocio);
        redirectAttributes.addFlashAttribute("mensaje",
                "¡" + guardado.getNombre() + " se ha añadido a la red con el id " + guardado.getId() + "!");
        return "redirect:/negocios";
    }

    @PostMapping("/negocios/operacion-sector")
    public String aplicarBlanqueoSector(@RequestParam Long sectorId,
                                        @RequestParam double cantidad,
                                        RedirectAttributes redirectAttributes) {
        try {
            List<NegocioLegal> actualizados = negocioService.aplicarBlanqueoPorSector(sectorId, cantidad);
            String mensaje = String.format(Locale.forLanguageTag("es-ES"),
                    "¡Operación completada: %.2f %s blanqueados en cada uno de los %d negocios del sector!",
                    cantidad, moneda, actualizados.size());
            redirectAttributes.addFlashAttribute("mensaje", mensaje);
        } catch (BlanqueoNoPermitidoException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/negocios";
    }

    @GetMapping("/negocios/{id}")
    public String ficha(@PathVariable Long id, Model model) {
        NegocioLegal negocio = negocioService.buscarFicha(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el negocio " + id));
        model.addAttribute("negocio", negocio);
        model.addAttribute("nombreOrganizacion", nombreOrganizacion);
        model.addAttribute("moneda", moneda);
        model.addAttribute("mediaSospecha", negocioService.calcularMediaSospecha(id));
        model.addAttribute("nuevaInspeccion", new InspeccionFBI());
        return "detalle-negocio";
    }

    @PostMapping("/negocios/{negocioId}/inspecciones")
    public String publicarInspeccion(@PathVariable Long negocioId,
                                     @ModelAttribute InspeccionFBI nuevaInspeccion,
                                     RedirectAttributes redirectAttributes) {
        negocioService.anadirInspeccion(negocioId, nuevaInspeccion);
        redirectAttributes.addFlashAttribute("mensaje",
                "¡Informe registrado por " + nuevaInspeccion.getAgenteACargo() + "!");
        return "redirect:/negocios/" + negocioId;
    }

    @PostMapping("/negocios/{negocioId}/inspecciones/{id}/borrar")
    public String borrarInspeccion(@PathVariable Long negocioId,
                                   @PathVariable Long id,
                                   RedirectAttributes redirectAttributes) {
        negocioService.borrarInspeccion(negocioId, id);
        redirectAttributes.addFlashAttribute("mensaje", "Inspección eliminada.");
        return "redirect:/negocios/" + negocioId;
    }
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String manejarOrdenInvalido(IllegalArgumentException ex) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
    }
}