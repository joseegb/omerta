package es.unex.mdai.omerta.repository;

import es.unex.mdai.omerta.model.NegocioLegal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NegocioLegalRepository extends JpaRepository<NegocioLegal, Long> {

    @Override
    @EntityGraph(attributePaths = {"sector"})
    Page<NegocioLegal> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"sector"})
    Optional<NegocioLegal> findById(Long id);

    // Nivel 5: Paginación filtrada por sector
    @EntityGraph(attributePaths = {"sector"})
    Page<NegocioLegal> findBySectorCodigoIgnoreCase(String codigo, Pageable pageable);

    // Nivel 3 y 4: Consultas derivadas
    @EntityGraph(attributePaths = {"sector"})
    List<NegocioLegal> findBySectorCodigoIgnoreCase(String codigo);

    @EntityGraph(attributePaths = {"sector"})
    List<NegocioLegal> findByNombreContainingIgnoreCaseOrderByNombreAsc(String texto);

    @EntityGraph(attributePaths = {"sector"})
    List<NegocioLegal> findByLvlRiesgoFBIGreaterThanEqualOrderByLvlRiesgoFBIDesc(int riesgoMinimo);

    @EntityGraph(attributePaths = {"sector"})
    List<NegocioLegal> findByLvlRiesgoFBIBetween(int min, int max);

    @EntityGraph(attributePaths = {"sector"})
    List<NegocioLegal> findBySectorIdOrderByIdAsc(Long sectorId);

    // Nivel 3: Consulta JPQL con cálculo entre atributos y @Param
    @EntityGraph(attributePaths = {"sector"})
    @Query("""
           select n from NegocioLegal n
           where n.activo = true
             and (n.ingresosLegales + n.dineroBlanqueado) >= :minTotal
           order by (n.ingresosLegales + n.dineroBlanqueado) desc
           """)
    List<NegocioLegal> buscarActivosPorVolumenMinimo(@Param("minTotal") double minTotal);

    // Nivel 3: Proyección JPQL
    @Query("""
           select new es.unex.mdai.omerta.repository.NegocioResumen(
               n.id, n.nombre, n.encargado, n.lvlRiesgoFBI, n.estadoOperativo
           )
           from NegocioLegal n
           where n.activo = true
           order by n.lvlRiesgoFBI desc
           """)
    List<NegocioResumen> obtenerResumenActivos();

    // Nivel Extra: Carga en una sola consulta SQL (evita N+1 con open-in-view=false)
    @EntityGraph(attributePaths = {"sector", "inspecciones"})
    Optional<NegocioLegal> findConInspeccionesById(Long id);

    // Nivel Extra: Agregación JPQL para la ficha
    @Query("select coalesce(avg(i.puntuacionSospecha), 0.0) from InspeccionFBI i where i.negocio.id = :negocioId")
    double calcularMediaSospecha(@Param("negocioId") Long negocioId);
}