package es.unex.mdai.omerta.repository;

import es.unex.mdai.omerta.model.NegocioLegal;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NegocioLegalRepository extends JpaRepository<NegocioLegal, Long> {

    @EntityGraph(attributePaths = "sector")
    List<NegocioLegal> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "sector")
    Optional<NegocioLegal> findWithSectorById(Long id);

    @EntityGraph(attributePaths = "sector")
    List<NegocioLegal> findBySectorCodigoIgnoreCase(String codigo);

    @EntityGraph(attributePaths = "sector")
    List<NegocioLegal> findByLvlRiesgoFBIGreaterThanEqual(int riesgoMinimo);
}