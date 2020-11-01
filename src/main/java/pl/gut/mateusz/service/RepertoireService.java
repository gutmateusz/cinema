package pl.gut.mateusz.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.exception.*;


import java.time.LocalDate;
import java.util.Set;

public interface RepertoireService {
    Repertoire save(Repertoire repertoire) throws NotValidRepertoireException, NotFoundCinemaHallException, NotFoundMovieException;

    Repertoire update(Long repertoireId, Repertoire repertoire) throws NotFoundCinemaHallException, NotFoundMovieException, NotValidRepertoireException, NotFoundRepertoireException;

    Repertoire getById(Long id) throws NotFoundRepertoireException;

    void deleteById(Long id) throws NotFoundRepertoireException;

    Page<Repertoire> getRepertoirePageByMovieId(Long movieId, Pageable pageable);

    Page<Repertoire> getRepertoirePageInPeriod(LocalDate dateFrom, LocalDate dateTo, Pageable pageable);

    Set<Repertoire> getByMovieIdAndDataTimeStartAndDeleted(Long movieId, LocalDate startDate);
}
