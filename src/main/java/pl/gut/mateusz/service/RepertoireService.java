package pl.gut.mateusz.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.exception.*;

import java.util.Set;

public interface RepertoireService {

    Repertoire save(Repertoire repertoire) throws NotFoundMovieException, NotFoundCinemaHallException, NotFoundRepertoireException;

    Repertoire update(Repertoire repertoire) throws NotFoundRepertoireException, NotFoundCinemaHallException, NotFoundMovieException;

    Repertoire getById(Long id) throws NotFoundRepertoireException;

    void deleteById(Long id) throws NotFoundRepertoireException;

    Page<Repertoire> getRepertoirePageByMovieId(Long movieId, Pageable pageable);

    Set<Repertoire> getAll();
}
