package es.unex.mdai.omerta.repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import es.unex.mdai.omerta.model.NegocioLegal;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NegocioLegalRepository extends JpaRepository<NegocioLegal, Long> {

    @EntityGraph(attributePaths = "sector")
    List<NegocioLegal> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "sector")
    Optional<NegocioLegal> findWithSectorById(Long id);

    // 1. Consulta derivada navegando por la relación (IgnoreCase)
    @EntityGraph(attributePaths = "sector")
    List<NegocioLegal> findBySectorCodigoIgnoreCase(String codigo);

    // 2. Consulta derivada por riesgo mínimo ordenado descendentemente (GreaterThanEqual + OrderBy)
    @EntityGraph(attributePaths = "sector")
    List<NegocioLegal> findByLvlRiesgoFBIGreaterThanEqualOrderByLvlRiesgoFBIDesc(int riesgoMinimo);

    // 3. Consulta derivada por rango de riesgo (Between)
    @EntityGraph(attributePaths = "sector")
    List<NegocioLegal> findByLvlRiesgoFBIBetween(int min, int max);

    // 4. Consulta derivada buscando por nombre o encargado (Containing + IgnoreCase)
    @EntityGraph(attributePaths = "sector")
    List<NegocioLegal> findByNombreContainingIgnoreCase(String texto);

    // 5. Consulta JPQL con cálculo entre atributos y parámetros con nombre (@Query + @Param)
    @EntityGraph(attributePaths = "sector")
    @Query("""
           SELECT n FROM NegocioLegal n
           WHERE n.activo = true
             AND (n.ingresosLegales + n.dineroBlanqueado) >= :minTotal
           ORDER BY (n.ingresosLegales + n.dineroBlanqueado) DESC
           """)
    List<NegocioLegal> buscarActivosPorVolumenTotalMinimo(@Param("minTotal") double minTotal);

    // 6. Proyección: trae únicamente las columnas necesarias para el resumen ejecutivo
    @Query("""
           SELECT new es.unex.mdai.omerta.repository.NegocioResumen(
               n.id, n.nombre, n.encargado, n.lvlRiesgoFBI, n.estadoOperativo
           )
           FROM NegocioLegal n
           WHERE n.activo = true
           ORDER BY n.lvlRiesgoFBI DESC
           """)
    List<NegocioResumen> obtenerResumenActivos();
    @EntityGraph(attributePaths = "sector")
    List<NegocioLegal> findBySectorId(Long sectorId);
    // Paginación general con carga del sector
    @EntityGraph(attributePaths = "sector")
    Page<NegocioLegal> findAll(Pageable pageable);

    // Paginación filtrada por código de sector
    @EntityGraph(attributePaths = "sector")
    Page<NegocioLegal> findBySectorCodigoIgnoreCase(String codigo, Pageable pageable);
}
