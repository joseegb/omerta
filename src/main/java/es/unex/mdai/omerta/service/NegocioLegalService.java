package es.unex.mdai.omerta.service;

import es.unex.mdai.omerta.model.EstadoNegocio;
import es.unex.mdai.omerta.model.NegocioLegal;
import es.unex.mdai.omerta.model.Sector;
import es.unex.mdai.omerta.repository.NegocioLegalRepository;
import es.unex.mdai.omerta.repository.NegocioResumen;
import es.unex.mdai.omerta.repository.SectorRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.Set;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class NegocioLegalService {

    private final NegocioLegalRepository negocioRepository;
    private final SectorRepository sectorRepository;
    private final String fbiTipoBusca;
    private final int incrementoRiesgo;

    public NegocioLegalService(NegocioLegalRepository negocioRepository,
                               SectorRepository sectorRepository,
                               @Value("${omerta.fbi.tipo-objetivo:RESTAURANTE}") String fbiTipoBusca,
                               @Value("${omerta.fbi.incremento-riesgo:2}") int incrementoRiesgo) {
        this.negocioRepository = negocioRepository;
        this.sectorRepository = sectorRepository;
        this.fbiTipoBusca = fbiTipoBusca;
        this.incrementoRiesgo = incrementoRiesgo;
    }
    private static final Set<String> CAMPOS_ORDEN_VALIDOS = Set.of(
            "id", "nombre", "encargado", "ingresosLegales", "dineroBlanqueado", "lvlRiesgoFBI"
    );

    public List<NegocioLegal> obtenerTodos() {
        return negocioRepository.findAllByOrderByIdAsc();
    }

    public Optional<NegocioLegal> obtenerPorId(Long id) {
        return negocioRepository.findWithSectorById(id);
    }

    public List<NegocioLegal> buscarPorSector(String codigoSector) {
        return negocioRepository.findBySectorCodigoIgnoreCase(codigoSector);
    }

    public List<NegocioLegal> buscarPorRiesgoMinimo(int riesgoMinimo) {
        return negocioRepository.findByLvlRiesgoFBIGreaterThanEqualOrderByLvlRiesgoFBIDesc(riesgoMinimo);
    }
    public List<Sector> obtenerTodosLosSectores() {
        return sectorRepository.findAllByOrderByCodigoAsc();
    }

    public Optional<Sector> obtenerSectorPorId(Long id) {
        return sectorRepository.findById(id);
    }

    @Transactional
    public NegocioLegal añadir(NegocioLegal nuevo, Long sectorId) {
        Sector sector = sectorRepository.findById(sectorId)
                .orElseThrow(() -> new IllegalArgumentException("Sector no encontrado con ID: " + sectorId));
        nuevo.setId(null); // Garantiza que la BD asigne el ID
        nuevo.setSector(sector);
        aplicarRiesgoFBI(nuevo);
        return negocioRepository.save(nuevo);
    }

    private void aplicarRiesgoFBI(NegocioLegal negocio) {
        if (negocio.getSector() != null
                && negocio.getSector().getCodigo().equalsIgnoreCase(fbiTipoBusca)) {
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

    public List<NegocioLegal> buscarPorRangoRiesgo(int min, int max) {
        return negocioRepository.findByLvlRiesgoFBIBetween(min, max);
    }

    public List<NegocioLegal> buscarPorNombre(String texto) {
        return negocioRepository.findByNombreContainingIgnoreCase(texto);
    }

    public List<NegocioLegal> buscarActivosConVolumenMinimo(double minTotal) {
        return negocioRepository.buscarActivosPorVolumenTotalMinimo(minTotal);
    }

    public List<NegocioResumen> obtenerResumenActivos() {
        return negocioRepository.obtenerResumenActivos();
    }
    public Optional<List<NegocioLegal>> buscarPorSectorId(Long sectorId) {
        if (!sectorRepository.existsById(sectorId)) {
            return Optional.empty();
        }
        return Optional.of(negocioRepository.findBySectorId(sectorId));
    }
    public Page<NegocioLegal> obtenerPaginados(String codigoSector, Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!CAMPOS_ORDEN_VALIDOS.contains(order.getProperty())) {
                throw new IllegalArgumentException("Campo de ordenación no permitido: " + order.getProperty());
            }
        }
        if (codigoSector != null && !codigoSector.isBlank()) {
            return negocioRepository.findBySectorCodigoIgnoreCase(codigoSector, pageable);
        }
        return negocioRepository.findAll(pageable);
    }
    @Transactional
    public NegocioLegal registrarBlanqueo(Long id, double cantidad) {
        NegocioLegal negocio = negocioRepository.findWithSectorById(id)
                .orElseThrow(() -> new IllegalArgumentException("Negocio no encontrado con ID: " + id));

        // 1. Primera escritura en base de datos dentro de la transacción
        negocio.setDineroBlanqueado(negocio.getDineroBlanqueado() + cantidad);
        negocioRepository.saveAndFlush(negocio);

        // 2. Segunda comprobación/auditoría: si falla, se deshace el saveAndFlush anterior (rollback)
        if (cantidad <= 0) {
            throw new ConflictoBlanqueoException("Rollback ejecutado: la cantidad a blanquear debe ser positiva.");
        }
        if (!negocio.isActivo()) {
            throw new ConflictoBlanqueoException("Rollback ejecutado: no se puede operar sobre un negocio clausurado.");
        }
        if (negocio.getPorcentajeBlanqueo() > 90.0) {
            throw new ConflictoBlanqueoException(
                    String.format("Rollback ejecutado: la tasa de blanqueo (%.1f%%) supera el límite seguro del 90%%.",
                            negocio.getPorcentajeBlanqueo()));
        }

        return negocio;
    }
}