package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.exception.*;
import pl.gut.mateusz.repository.CinemaHallRepository;
import pl.gut.mateusz.repository.MovieRepository;
import pl.gut.mateusz.repository.RepertoireRepository;
import pl.gut.mateusz.service.RepertoireService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import java.util.Set;

import static pl.gut.mateusz.service.impl.CinemaHallServiceImpl.CINEMA_HALL_DOES_NOT_EXIST_IN_DATABASE;
import static pl.gut.mateusz.service.impl.MovieServiceImpl.MOVIE_DOES_NOT_EXIST_IN_DATABASE;

@Service
@RequiredArgsConstructor
public class RepertoireServiceImpl implements RepertoireService {

    public static final String REPERTOIRE_DOES_NOT_EXIST_IN_DATABASE = "Repertoire does not exist in database";
    public static final String REPERTOIRE_ALREADY_EXISTS_IN_DATABASE = "Repertoire already exists in database";
    private final RepertoireRepository repertoireRepository;
    private final MovieRepository movieRepository;
    private final CinemaHallRepository cinemaHallRepository;

    @Transactional(rollbackFor = {
            NotValidRepertoireException.class, NotFoundCinemaHallException.class, NotFoundMovieException.class})
    @Override
    public Repertoire add(Repertoire repertoire) throws NotValidRepertoireException, NotFoundCinemaHallException, NotFoundMovieException {
        Movie movie = getMovie(repertoire.getMovie().getId());
        CinemaHall cinemaHall = getCinemaHall(repertoire.getCinemaHall().getId());
        Repertoire repertoireToSave = getOrResolve(repertoire);

        repertoireToSave.setMovie(movie);
        repertoireToSave.setCinemaHall(cinemaHall);

        return repertoireRepository.save(repertoireToSave);
    }

    @Override
    public Repertoire getById(Long id) throws NotFoundRepertoireException {
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(id, false);

        return optionalRepertoire
                .orElseThrow(() -> new NotFoundRepertoireException(REPERTOIRE_DOES_NOT_EXIST_IN_DATABASE));
    }

    @Transactional(rollbackFor = {
            NotFoundCinemaHallException.class, NotFoundMovieException.class,
            NotValidRepertoireException.class, NotFoundRepertoireException.class
    })
    @Override
    public Repertoire update(Long repertoireId, Repertoire repertoire) throws NotFoundCinemaHallException,
            NotFoundMovieException, NotValidRepertoireException, NotFoundRepertoireException {

        Repertoire repertoireFromDb = getById(repertoireId);
        Repertoire repertoireToUpdate = checkIfExistsInDb(repertoire);
        Movie movie = getMovie(repertoire.getMovie().getId());
        CinemaHall cinemaHall = getCinemaHall(repertoire.getCinemaHall().getId());

        repertoireFromDb.setDataTimeStart(repertoireToUpdate.getDataTimeStart());
        repertoireFromDb.setMovie(movie);
        repertoireFromDb.setCinemaHall(cinemaHall);

        return repertoireRepository.save(repertoireFromDb);
    }

    @Override
    public void deleteById(Long id) throws NotFoundRepertoireException {
        Repertoire repertoire = getById(id);
        repertoire.setDeleted(true);

        repertoireRepository.save(repertoire);
    }

    @Override
    public Page<Repertoire> getRepertoirePageByMovieId(Long movieId, Pageable pageable) {
        return repertoireRepository.findByMovie_IdAndDeleted(movieId, false, pageable);
    }

    @Override
    public Page<Repertoire> getRepertoirePageInPeriod(LocalDate dateFrom, LocalDate dateTo, Pageable pageable) {
        return repertoireRepository.findByDataTimeStartAfterAndDataTimeStartBeforeAndDeleted(
                dateFrom.atStartOfDay(), dateTo.atTime(LocalTime.MAX), false, pageable);
    }

    @Override
    public Set<Repertoire> getByMovieIdAndDataTimeStartAndDeleted(Long movieId, LocalDate startDate) {
        return repertoireRepository.findByMovie_IdAndDataTimeStartAfterAndDataTimeStartBeforeAndDeleted(movieId,
                startDate.atStartOfDay(), startDate.atTime(LocalTime.MAX), false);
    }

    private Movie getMovie(Long movieId) throws NotFoundMovieException {
        Optional<Movie> optionalMovie = movieRepository.findByIdAndDeleted(movieId, false);

        return optionalMovie
                .orElseThrow(() -> new NotFoundMovieException(MOVIE_DOES_NOT_EXIST_IN_DATABASE));
    }

    private Repertoire getOrResolve(Repertoire repertoire) throws NotValidRepertoireException {
        Repertoire repertoireToReturn;
        Optional<Repertoire> optionalRepertoire = repertoireRepository
                .findByDataTimeStartAndMovie_IdAndCinemaHall_Id(
                        repertoire.getDataTimeStart(), repertoire.getMovie().getId(), repertoire.getCinemaHall().getId());

        if (optionalRepertoire.isPresent()) {
            repertoireToReturn = optionalRepertoire.get();

            if (repertoireToReturn.isDeleted()) {
                repertoireToReturn.setDeleted(false);
            } else {
                throw new NotValidRepertoireException(REPERTOIRE_ALREADY_EXISTS_IN_DATABASE);
            }

        } else {
            repertoireToReturn = repertoire;
        }

        return repertoireToReturn;
    }


    private Repertoire checkIfExistsInDb(Repertoire repertoire) throws NotValidRepertoireException {
        Repertoire repertoireToReturn;
        Optional<Repertoire> optionalRepertoire = repertoireRepository
                .findByDataTimeStartAndMovie_IdAndCinemaHall_Id(
                        repertoire.getDataTimeStart(), repertoire.getMovie().getId(), repertoire.getCinemaHall().getId());

        if (optionalRepertoire.isEmpty()) {
            repertoireToReturn = repertoire;

        } else {
            throw new NotValidRepertoireException(REPERTOIRE_ALREADY_EXISTS_IN_DATABASE);
        }

        return repertoireToReturn;
    }

    private CinemaHall getCinemaHall(Long cinemaHallId) throws NotFoundCinemaHallException {
        Optional<CinemaHall> optionalCinemaHall = cinemaHallRepository.findByIdAndDeleted(cinemaHallId, false);

        return optionalCinemaHall
                .orElseThrow(() -> new NotFoundCinemaHallException(CINEMA_HALL_DOES_NOT_EXIST_IN_DATABASE));
    }
}
