package es.unex.mdai.omerta;

import es.unex.mdai.omerta.model.InspeccionFBI;
import es.unex.mdai.omerta.model.NegocioLegal;
import es.unex.mdai.omerta.model.Sector;
import es.unex.mdai.omerta.repository.NegocioLegalRepository;
import es.unex.mdai.omerta.repository.NegocioResumen;
import es.unex.mdai.omerta.repository.SectorRepository;
import es.unex.mdai.omerta.service.BlanqueoNoPermitidoException;
import es.unex.mdai.omerta.service.NegocioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:omertatest;DB_CLOSE_DELAY=-1")
class NegocioLegalRepositoryTest {

    @Autowired
    private NegocioLegalRepository negocioRepository;

    @Autowired
    private SectorRepository sectorRepository;

    @Autowired
    private NegocioService negocioService;

    @Test
    void deberiaEncontrarNegociosPorSectorYPorNombre() {
        List<NegocioLegal> nightclubs = negocioRepository.findBySectorCodigoIgnoreCase("nightclub");
        assertFalse(nightclubs.isEmpty());
        assertTrue(nightclubs.stream().anyMatch(n -> n.getNombre().equals("Las Mazas")));

        List<NegocioLegal> porNombre = negocioRepository.findByNombreContainingIgnoreCaseOrderByNombreAsc("mazas");
        assertEquals(1, porNombre.size());
        assertEquals("Isaac Moreno", porNombre.getFirst().getEncargado());
    }

    @Test
    void deberiaEjecutarConsultaJpqlYProyeccion() {
        List<NegocioLegal> altoVolumen = negocioRepository.buscarActivosPorVolumenMinimo(300000.0);
        assertFalse(altoVolumen.isEmpty());
        assertTrue(altoVolumen.stream().allMatch(n -> n.isActivo() && n.getIngresoTotalReal() >= 300000.0));

        List<NegocioResumen> resumen = negocioRepository.obtenerResumenActivos();
        assertFalse(resumen.isEmpty());
    }

    @Test
    void deberiaPaginarYValidarCamposOrdenacion() {
        Page<NegocioLegal> pagina = negocioService.buscarPagina(
                null, PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "dineroBlanqueado")));
        assertEquals(5, pagina.getContent().size());
        assertTrue(pagina.getTotalElements() >= 13);

        assertThrows(IllegalArgumentException.class, () ->
                negocioService.buscarPagina(null, PageRequest.of(0, 5, Sort.by("campoInvalido"))));
    }

    @Test
    void deberiaHacerRollbackEnOperacionPorSector() {
        Sector nightclub = sectorRepository.findAll().stream()
                .filter(s -> s.getCodigo().equals("NIGHTCLUB"))
                .findFirst()
                .orElseThrow();

        NegocioLegal lasMazasAntes = negocioRepository.findByNombreContainingIgnoreCaseOrderByNombreAsc("Las Mazas").getFirst();
        double blanqueoInicial = lasMazasAntes.getDineroBlanqueado();

        assertThrows(BlanqueoNoPermitidoException.class, () ->
                negocioService.aplicarBlanqueoPorSector(nightclub.getId(), 500000.0));

        NegocioLegal lasMazasDespues = negocioRepository.findById(lasMazasAntes.getId()).orElseThrow();
        assertEquals(blanqueoInicial, lasMazasDespues.getDineroBlanqueado(), 0.001);
    }

    @Test
    void deberiaGestionarInspeccionesConEntityGraphYOrphanRemoval() {
        NegocioLegal lasMazas = negocioRepository.findByNombreContainingIgnoreCaseOrderByNombreAsc("Las Mazas").getFirst();
        NegocioLegal ficha = negocioService.buscarFicha(lasMazas.getId()).orElseThrow();
        int totalInicial = ficha.getInspecciones().size();
        assertTrue(totalInicial >= 2);
        assertTrue(negocioService.calcularMediaSospecha(lasMazas.getId()) > 0.0);

        InspeccionFBI nueva = new InspeccionFBI();
        nueva.setAgenteACargo("Agente Test");
        nueva.setPuntuacionSospecha(8);
        nueva.setSuperada(false);
        nueva.setObservaciones("Prueba de auditoría");
        InspeccionFBI guardada = negocioService.anadirInspeccion(lasMazas.getId(), nueva);

        NegocioLegal trasAlta = negocioService.buscarFicha(lasMazas.getId()).orElseThrow();
        assertEquals(totalInicial + 1, trasAlta.getInspecciones().size());

        negocioService.borrarInspeccion(lasMazas.getId(), guardada.getId());
        NegocioLegal trasBorrado = negocioService.buscarFicha(lasMazas.getId()).orElseThrow();
        assertEquals(totalInicial, trasBorrado.getInspecciones().size());
    }
}