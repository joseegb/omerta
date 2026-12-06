package es.unex.mdai.omerta.repository;

import es.unex.mdai.omerta.model.Sector;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SectorRepository extends JpaRepository<Sector, Long> {

    Optional<Sector> findByCodigoIgnoreCase(String codigo);

    List<Sector> findAllByOrderByCodigoAsc();
}