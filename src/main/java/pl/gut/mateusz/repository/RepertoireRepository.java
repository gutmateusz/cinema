package pl.gut.mateusz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.Repertoire;

public interface RepertoireRepository extends JpaRepository<Repertoire, Long> {
}
