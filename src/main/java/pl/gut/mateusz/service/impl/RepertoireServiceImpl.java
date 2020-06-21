package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.exception.NotFoundRepertoireException;
import pl.gut.mateusz.exception.NotValidCinemaHallException;
import pl.gut.mateusz.exception.NotValidMovieException;
import pl.gut.mateusz.exception.NotValidRepertoireException;
import pl.gut.mateusz.repository.CinemaHallRepository;
import pl.gut.mateusz.repository.MovieRepository;
import pl.gut.mateusz.repository.RepertoireRepository;
import pl.gut.mateusz.service.RepertoireService;

import javax.persistence.EntityExistsException;
import javax.persistence.EntityNotFoundException;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RepertoireServiceImpl implements RepertoireService {

    private final RepertoireRepository repertoireRepository;
    private final MovieRepository movieRepository;
    private final CinemaHallRepository cinemaHallRepository;

    @Override
    @Transactional //todo: czy tutaj czy w maperze ?? // czy potrzebuje tuta transactional ?
    public Repertoire save(Repertoire repertoire) throws NotValidRepertoireException, NotValidMovieException, NotValidCinemaHallException {
        checkRepertoireUsage(repertoire);
        repertoire.setMovie(getMovie(repertoire.getMovie().getId()));
        repertoire.setCinemaHall(getCinemaHall(repertoire.getCinemaHall().getId()));

        return repertoireRepository.save(repertoire);
    }

    private void checkRepertoireUsage(Repertoire repertoire) throws NotValidRepertoireException {
        Optional<Repertoire> optionalRepertoire = repertoireRepository
                .findByDataTimeStartAndMovie_IdAndCinemaHall_Id(
                        repertoire.getDataTimeStart(), repertoire.getMovie().getId(), repertoire.getCinemaHall().getId());

        if (optionalRepertoire.isPresent()) {
            throw new NotValidRepertoireException("Repertoire is already in use");
        }
    }

    private Movie getMovie(Long movieId) throws NotValidMovieException {
        Optional<Movie> optionalMovie = movieRepository.findByIdAndDeleted(movieId, false);

        return optionalMovie
                .orElseThrow(() -> new NotValidMovieException("Movie does not exist in data base"));
    }

    private CinemaHall getCinemaHall(Long cinemaHallId) throws NotValidCinemaHallException {
        Optional<CinemaHall> optionalCinemaHall = cinemaHallRepository.findByIdAndDeleted(cinemaHallId, false);

        return optionalCinemaHall
                .orElseThrow(() -> new NotValidCinemaHallException("Given cinema hall does not exist in data base"));
    }

    private void changeMovie(Long movieToUpdateId, Long repertoireId) throws NotValidMovieException {
        Movie newMovie = getMovie(movieToUpdateId);
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(repertoireId, false);

        optionalRepertoire.ifPresent(repertoire -> {
            repertoire.setMovie(newMovie);
            repertoireRepository.save(repertoire);
        });
    }

    private void changeCinemaHall(Long cinemaHallToUpdateId, Long repertoireId) throws NotValidCinemaHallException {
        CinemaHall newCinemaHall = getCinemaHall(cinemaHallToUpdateId);
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(repertoireId, false);

        optionalRepertoire.ifPresent(repertoire -> {
            repertoire.setCinemaHall(newCinemaHall);
            repertoireRepository.save(repertoire);
        });
    }

    @Override //todo: czy jak chce zmieniac cinemahall lub movie to zmieniam tutaj czy osobna metode ??
    public Repertoire update(Repertoire repertoire) throws NotValidCinemaHallException {
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(repertoire.getId(), false);

        return optionalRepertoire
                .map(repertoireDb -> {
                    repertoire.setCreatedBy(repertoireDb.getCreatedBy());
                    repertoire.setCreatedDate(repertoireDb.getCreatedDate());
                    return repertoireRepository.save(repertoire);
                })
                .orElseThrow(() -> new NotValidCinemaHallException("Repertoire does not exist in database"));
    }

    @Override
    public Repertoire getById(Long id) throws NotFoundRepertoireException {
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(id, false);

        return optionalRepertoire
                .orElseThrow(() -> new NotFoundRepertoireException("Can not find repertoire"));
    }

    @Override //todo: czy zwracam true czy jak delete zostawiam ?
    public void deleteById(Long id) {
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(id, false);

        optionalRepertoire.ifPresent(repertoire -> {
            repertoire.setDeleted(true);
            repertoireRepository.save(repertoire);
        });
    }

    @Override
    public Page<Repertoire> getRepertoirePageByMovieId(Long movieId, Pageable pageable) {
        return repertoireRepository.findByMovie_IdAndDeleted(movieId, false, pageable);
    }

    @Override
    public Set<Repertoire> getAll() {
        return repertoireRepository.getByAndDeleted(false);
    }
}
