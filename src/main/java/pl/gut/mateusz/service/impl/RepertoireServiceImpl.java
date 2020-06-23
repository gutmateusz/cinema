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

import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RepertoireServiceImpl implements RepertoireService {

    private final RepertoireRepository repertoireRepository;
    private final MovieRepository movieRepository;
    private final CinemaHallRepository cinemaHallRepository;

    @Transactional
    @Override
    public Repertoire save(Repertoire repertoire) throws NotFoundMovieException, NotFoundCinemaHallException, NotFoundRepertoireException {
        Movie movie = getMovie(repertoire.getMovie().getId());
        CinemaHall cinemaHall = getCinemaHall(repertoire.getCinemaHall().getId());
        Repertoire repertoireToSave = checkExistingRepertoire(repertoire);

        repertoireToSave.setMovie(movie);
        repertoire.setCinemaHall(cinemaHall);

        return repertoireRepository.save(repertoire);
    }

    @Override
    public Repertoire getById(Long id) throws NotFoundRepertoireException {
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(id, false);

        return optionalRepertoire
                .orElseThrow(() -> new NotFoundRepertoireException("Repertoire does not exists in database"));
    }

    @Transactional
    @Override
    public Repertoire update(Repertoire repertoire) throws NotFoundRepertoireException, NotFoundCinemaHallException, NotFoundMovieException {
        Repertoire repertoireToUpdate = getById(repertoire.getId());
        Movie movie = getMovie(repertoire.getMovie().getId());
        CinemaHall cinemaHall = getCinemaHall(repertoire.getCinemaHall().getId());

        repertoireToUpdate.setDataTimeStart(repertoire.getDataTimeStart());
        repertoireToUpdate.setMovie(movie);
        repertoireToUpdate.setCinemaHall(cinemaHall);

        return repertoireRepository.save(repertoireToUpdate);
    }

    @Override
    public void deleteById(Long id) throws NotFoundRepertoireException {
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(id, false);

        optionalRepertoire
                .map(repertoire -> {
                    repertoire.setDeleted(true);
                    return repertoireRepository.save(repertoire);
                }).orElseThrow(() -> new NotFoundRepertoireException("Repertoire does not exists in database"));
    }

    @Override
    public Page<Repertoire> getRepertoirePageByMovieId(Long movieId, Pageable pageable) {
        return repertoireRepository.findByMovie_IdAndDeleted(movieId, false, pageable);
    }

    @Override
    public Set<Repertoire> getAll() {
        return repertoireRepository.getByAndDeleted(false);
    }

    private Movie getMovie(Long movieId) throws NotFoundMovieException {
        Optional<Movie> optionalMovie = movieRepository.findByIdAndDeleted(movieId, false);

        return optionalMovie
                .orElseThrow(() -> new NotFoundMovieException("Movie does not exist in data base"));
    }

    private Repertoire checkExistingRepertoire(Repertoire repertoire) throws NotFoundRepertoireException {
        Repertoire repertoireToReturn = null;
        Optional<Repertoire> optionalRepertoire = repertoireRepository
                .findByDataTimeStartAndMovie_IdAndCinemaHall_Id(
                        repertoire.getDataTimeStart(), repertoire.getMovie().getId(), repertoire.getCinemaHall().getId());

        if (optionalRepertoire.isPresent()) {
            throw new NotFoundRepertoireException("Repertoire already exists in database");
        } else {
            repertoireToReturn = repertoire;
        }
        return repertoireToReturn;
    }

    private CinemaHall getCinemaHall(Long cinemaHallId) throws NotFoundCinemaHallException {
        Optional<CinemaHall> optionalCinemaHall = cinemaHallRepository.findByIdAndDeleted(cinemaHallId, false);

        return optionalCinemaHall
                .orElseThrow(() -> new NotFoundCinemaHallException("Cinema hall does not exist in data base"));
    }
}
