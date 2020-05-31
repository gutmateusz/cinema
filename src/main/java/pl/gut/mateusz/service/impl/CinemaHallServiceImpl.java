package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.exception.NotValidUserException;
import pl.gut.mateusz.repository.CinemaHallRepository;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.service.CinemaHallService;

import javax.persistence.EntityExistsException;
import javax.persistence.EntityNotFoundException;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CinemaHallServiceImpl implements CinemaHallService {

    private final CinemaHallRepository cinemaHallRepository;
    private final CinemaRepository cinemaRepository;

    @Override
    public CinemaHall save(CinemaHall cinemaHall) {
        CinemaHall cinemaHallToReturn;

        Optional<CinemaHall> optionalCinemaHall = cinemaHallRepository
                .findByNameAndCinema_IdAndCinema_Deleted(cinemaHall.getName(), cinemaHall.getCinema().getId(),false);

        cinemaHallToReturn = optionalCinemaHall
                .map(this::useExistingCinemaHall)
                .orElseGet(() -> {
                    checkBlockedCinema(cinemaHall.getCinema());
                    return cinemaHall;
                });
        return cinemaHallRepository.save(cinemaHallToReturn);
    }

    private CinemaHall useExistingCinemaHall(CinemaHall cinemaHall) {
        checkBlockedCinema(cinemaHall.getCinema());
        if (cinemaHall.isDeleted()) {
            cinemaHall.setDeleted(false);
        } else {
            throw new EntityExistsException("Given cinema hall already exist in database");
        }
        return cinemaHall;
    }

    private void checkBlockedCinema(Cinema cinema) {
        Optional<Cinema> optionalCinema = cinemaRepository
                .findByIdAndDeleted(cinema.getId(), true);

        if (optionalCinema.isPresent()) {
            throw new NotValidUserException("Given cinema is blocked");
        }
    }

    @Override
    public CinemaHall update(CinemaHall cinemaHall) {
        Optional<CinemaHall> optionalCinemaHall = cinemaHallRepository.findByIdAndDeleted(cinemaHall.getId(), false);

        return optionalCinemaHall
                .map(cinemaHallDb -> {
                    cinemaHall.setCreatedBy(cinemaHallDb.getCreatedBy());
                    cinemaHall.setCreatedDate(cinemaHallDb.getCreatedDate());

                    return cinemaHallRepository.save(cinemaHall);
                })
                .orElseThrow(() -> new EntityNotFoundException("Given cinema hall does not exist in database"));
    }

    @Override
    public CinemaHall getById(Long id) {
        Optional<CinemaHall> optionalCinemaHall = cinemaHallRepository.findByIdAndDeleted(id, false);

        return optionalCinemaHall
                .orElseThrow(() -> new EntityNotFoundException("Cinema hall with id " + id + " does not exist in database"));
    }

    @Override
    public void deleteById(Long id) {
        Optional<CinemaHall> optionalCinemaHall = cinemaHallRepository.findByIdAndDeleted(id, false);
        checkBlockedCinema(optionalCinemaHall.get().getCinema());

        optionalCinemaHall.ifPresent(cinemaHall -> {
            cinemaHall.setDeleted(true);
            cinemaHallRepository.save(cinemaHall);
        });
    }

    @Override
    public Set<CinemaHall> getByCinemaId(Long cinemaId) {
        return cinemaHallRepository.findByCinema_IdAndDeleted(cinemaId, false);
    }
}
