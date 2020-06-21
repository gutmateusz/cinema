package pl.gut.mateusz.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.exception.NotFoundRepertoireException;
import pl.gut.mateusz.exception.NotValidCinemaHallException;
import pl.gut.mateusz.exception.NotValidMovieException;
import pl.gut.mateusz.exception.NotValidRepertoireException;

import java.util.Set;

public interface RepertoireService {

    Repertoire save(Repertoire repertoire) throws NotValidRepertoireException, NotValidMovieException, NotValidCinemaHallException;

    Repertoire update(Repertoire repertoire) throws NotValidCinemaHallException;

    Repertoire getById(Long id) throws NotFoundRepertoireException;

    void deleteById(Long id);

    Page<Repertoire> getRepertoirePageByMovieId(Long movieId, Pageable pageable);

    Set<Repertoire> getAll();
}
