package pl.gut.mateusz.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Repertoire;

import java.util.Set;

public interface RepertoireService {

    Repertoire save(Repertoire repertoire);

    Repertoire update(Repertoire repertoire);

    Repertoire getById(Long id);

    void deleteById(Long id);

    Page<Repertoire> getRepertoirePageByMovieId(Long movieId, Pageable pageable);

    Set<Repertoire> getAll();
}
