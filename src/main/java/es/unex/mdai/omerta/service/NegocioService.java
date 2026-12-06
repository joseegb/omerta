package es.unex.mdai.omerta.service;

import es.unex.mdai.omerta.model.EstadoNegocio;
import es.unex.mdai.omerta.model.InspeccionFBI;
import es.unex.mdai.omerta.model.NegocioLegal;
import es.unex.mdai.omerta.model.Sector;
import es.unex.mdai.omerta.repository.InspeccionFBIRepository;
import es.unex.mdai.omerta.repository.NegocioLegalRepository;
import es.unex.mdai.omerta.repository.NegocioResumen;
import es.unex.mdai.omerta.repository.SectorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class NegocioService {

    private static final Logger log = LoggerFactory.getLogger(NegocioService.class);

    private static final Set<String> CAMPOS_ORDEN_VALIDOS = Set.of(
            "id", "nombre", "encargado", "ingresosLegales", "dineroBlanqueado", "lvlRiesgoFBI"
    );

    private final NegocioLegalRepository negocioRepository;
    private final SectorRepository sectorRepository;
    private final InspeccionFBIRepository inspeccionRepository;
    private final String sectorObjetivoFBI;
    private final int incrementoRiesgo;

    public static final double LIMITE_BLANQUEO_PORCENTAJE = 90.0;

    public NegocioService(NegocioLegalRepository negocioRepository,
                          SectorRepository sectorRepository,
                          InspeccionFBIRepository inspeccionRepository,
                          @Value("${omerta.fbi.sector-objetivo:RESTAURANTE}") String sectorObjetivoFBI,
                          @Value("${omerta.fbi.incremento-riesgo:2}") int incrementoRiesgo) {
        this.negocioRepository = negocioRepository;
        this.sectorRepository = sectorRepository;
        this.inspeccionRepository = inspeccionRepository;
        this.sectorObjetivoFBI = sectorObjetivoFBI;
        this.incrementoRiesgo = incrementoRiesgo;
    }

    public List<NegocioLegal> listarTodos() {
        return negocioRepository.findAll(Sort.by("id"));
    }

    public Optional<NegocioLegal> buscarPorId(Long id) {
        return negocioRepository.findById(id);
    }

    public List<NegocioLegal> buscarPorSector(String codigoSector) {
        return negocioRepository.findBySectorCodigoIgnoreCase(codigoSector);
    }

    public List<NegocioLegal> buscarPorSectorId(Long id) {
        if (!sectorRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sector no encontrado con id: " + id);
        }
        return negocioRepository.findBySectorIdOrderByIdAsc(id);
    }

    public List<NegocioLegal> buscar(String texto) {
        return negocioRepository.findByNombreContainingIgnoreCaseOrderByNombreAsc(texto);
    }

    public List<NegocioLegal> buscarPorRiesgoMinimo(int min) {
        return negocioRepository.findByLvlRiesgoFBIGreaterThanEqualOrderByLvlRiesgoFBIDesc(min);
    }

    public List<NegocioLegal> buscarPorRangoRiesgo(int min, int max) {
        return negocioRepository.findByLvlRiesgoFBIBetween(min, max);
    }

    public List<NegocioLegal> buscarVolumenAlto(double minTotal) {
        return negocioRepository.buscarActivosPorVolumenMinimo(minTotal);
    }

    public List<NegocioResumen> obtenerResumenActivos() {
        return negocioRepository.obtenerResumenActivos();
    }

    public List<Sector> listarSectores() {
        return sectorRepository.findAll(Sort.by("codigo"));
    }

    @Transactional
    public NegocioLegal anadir(NegocioLegal nuevo) {
        Long idSector = nuevo.getSector().getId();
        Sector sector = sectorRepository.findById(idSector)
                .orElseThrow(() -> new IllegalArgumentException("No existe el sector " + idSector));
        nuevo.setSector(sector);
        aplicarVigilanciaFBI(nuevo);
        NegocioLegal guardado = negocioRepository.save(nuevo);
        log.info("Nuevo negocio en la red: {}", guardado.getNombre());
        return guardado;
    }

    private void aplicarVigilanciaFBI(NegocioLegal negocio) {
        if (negocio.getSector().getCodigo().equalsIgnoreCase(sectorObjetivoFBI)) {
            int nuevoRiesgo = negocio.getLvlRiesgoFBI() + incrementoRiesgo;
            if (nuevoRiesgo > 10) {
                nuevoRiesgo = 10;
                negocio.setActivo(false);
                negocio.setEstadoOperativo(EstadoNegocio.CLAUSURADO);
            } else if (nuevoRiesgo >= 7 && negocio.isActivo()) {
                negocio.setEstadoOperativo(EstadoNegocio.EN_INVESTIGACION);
            }
            negocio.setLvlRiesgoFBI(nuevoRiesgo);
        } else if (!negocio.isActivo()) {
            negocio.setEstadoOperativo(EstadoNegocio.CLAUSURADO);
        } else if (negocio.getLvlRiesgoFBI() >= 7) {
            negocio.setEstadoOperativo(EstadoNegocio.EN_INVESTIGACION);
        } else {
            negocio.setEstadoOperativo(EstadoNegocio.OPERATIVO);
        }
    }

    // Nivel 5: Paginación con validación de Sort (devuelve 400 si el campo no existe)
    public Page<NegocioLegal> buscarPagina(String codigoSector, Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!CAMPOS_ORDEN_VALIDOS.contains(order.getProperty())) {
                throw new IllegalArgumentException("Campo de ordenación no permitido: " + order.getProperty());
            }
        }
        if (codigoSector == null || codigoSector.isBlank()) {
            return negocioRepository.findAll(pageable);
        }
        return negocioRepository.findBySectorCodigoIgnoreCase(codigoSector, pageable);
    }

    // Nivel 6: Operación transaccional por lote usando dirty checking (rollback si uno falla)
    @Transactional
    public List<NegocioLegal> aplicarBlanqueoPorSector(Long sectorId, double cantidad) {
        if (cantidad <= 0) {
            throw new BlanqueoNoPermitidoException("La cantidad a blanquear debe ser mayor que 0 €.");
        }
        List<NegocioLegal> negocios = negocioRepository.findBySectorIdOrderByIdAsc(sectorId);
        if (negocios.isEmpty()) {
            throw new BlanqueoNoPermitidoException("El sector seleccionado no tiene negocios.");
        }
        for (NegocioLegal n : negocios) {
            if (!n.isActivo()) {
                throw new BlanqueoNoPermitidoException(
                        "Operación cancelada (ROLLBACK): '" + n.getNombre() + "' está clausurado.");
            }
            n.setDineroBlanqueado(n.getDineroBlanqueado() + cantidad);
            log.info("Blanqueo provisional: {} pasaría a {} € ({}%)",
                    n.getNombre(), n.getDineroBlanqueado(), n.getPorcentajeBlanqueo());
            if (n.getPorcentajeBlanqueo() > LIMITE_BLANQUEO_PORCENTAJE) {
                throw new BlanqueoNoPermitidoException(String.format(Locale.forLanguageTag("es-ES"),
                        "%s alcanzaría un %.1f%% de blanqueo (límite %.0f%%). Operación cancelada: no se ha modificado ningún negocio.",
                        n.getNombre(), n.getPorcentajeBlanqueo(), LIMITE_BLANQUEO_PORCENTAJE));
            }
        }
        return negocios;
    }

    // Nivel Extra: Ficha con @EntityGraph y media JPQL
    public Optional<NegocioLegal> buscarFicha(Long id) {
        return negocioRepository.findConInspeccionesById(id);
    }

    public double calcularMediaSospecha(Long negocioId) {
        return negocioRepository.calcularMediaSospecha(negocioId);
    }

    @Transactional
    public InspeccionFBI anadirInspeccion(Long negocioId, InspeccionFBI inspeccion) {
        NegocioLegal negocio = negocioRepository.findConInspeccionesById(negocioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el negocio " + negocioId));
        inspeccion.setPuntuacionSospecha(Math.max(1, Math.min(10, inspeccion.getPuntuacionSospecha())));
        inspeccion.setFecha(LocalDateTime.now());
        negocio.addInspeccion(inspeccion);
        negocioRepository.saveAndFlush(negocio);
        return negocio.getInspecciones().stream()
                .filter(i -> i.getId() != null)
                .max(java.util.Comparator.comparingLong(InspeccionFBI::getId))
                .orElse(inspeccion);
    }

    @Transactional
    public void borrarInspeccion(Long negocioId, Long inspeccionId) {
        NegocioLegal negocio = negocioRepository.findConInspeccionesById(negocioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el negocio " + negocioId));

        InspeccionFBI objetivo = negocio.getInspecciones().stream()
                .filter(i -> i.getId().equals(inspeccionId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe la inspección " + inspeccionId));

        negocio.removeInspeccion(objetivo);
        negocioRepository.saveAndFlush(negocio);
    }
}