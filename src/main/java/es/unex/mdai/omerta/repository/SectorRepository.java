package es.unex.mdai.omerta.repository;

import es.unex.mdai.omerta.model.Sector;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SectorRepository extends JpaRepository<Sector, Long> {
}