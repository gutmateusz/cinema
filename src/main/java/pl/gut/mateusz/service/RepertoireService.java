package pl.gut.mateusz.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.exception.*;

import java.util.Set;

public interface RepertoireService {

    @CachePut(cacheNames = "repertoire", key = "#result.id")
    Repertoire save(Repertoire repertoire) throws NotValidRepertoireException, NotFoundCinemaHallException, NotFoundMovieException;

    @CachePut(cacheNames = "repertoire", key = "#result.id")
    Repertoire update(Repertoire repertoire) throws NotFoundCinemaHallException, NotFoundMovieException, NotValidRepertoireException, NotFoundRepertoireException;

    @Cacheable(cacheNames = "repertoire", key = "#id")
    Repertoire getById(Long id) throws NotFoundRepertoireException;

    @CacheEvict(cacheNames = "repertoire", key = "#id")
    void deleteById(Long id) throws NotFoundRepertoireException;

    Page<Repertoire> getRepertoirePageByMovieId(Long movieId, Pageable pageable);

    Set<Repertoire> getAll();
}
