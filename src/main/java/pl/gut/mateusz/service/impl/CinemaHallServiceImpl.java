package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.exception.*;
import pl.gut.mateusz.repository.CinemaHallRepository;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.service.CinemaHallService;

import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CinemaHallServiceImpl implements CinemaHallService {

    public static final String CINEMA_HALL_DOES_NOT_EXIST_IN_DATABASE = "Cinema hall does not exist in database";
    public static final String CINEMA_HALL_ALREADY_EXISTS_IN_DATABASE = "Cinema hall already exists in database";
    private final CinemaHallRepository cinemaHallRepository;
    private final CinemaRepository cinemaRepository;

    @Transactional
    @Override
    public CinemaHall save(CinemaHall cinemaHall) throws NotValidCinemaHallException, NotFoundCinemaException {
        Cinema cinema = getCinema(cinemaHall.getCinema().getId());
        CinemaHall cinemaHallToReturn = resolveOrdGetCinemaHall(cinemaHall);
        cinemaHallToReturn.setCinema(cinema);

        return cinemaHallRepository.save(cinemaHallToReturn);
    }

    @Override
    public CinemaHall getById(Long id) throws NotFoundCinemaHallException {
        Optional<CinemaHall> optionalCinemaHall = cinemaHallRepository.findByIdAndDeleted(id, false);

        return optionalCinemaHall
                .orElseThrow(() -> new NotFoundCinemaHallException(CINEMA_HALL_DOES_NOT_EXIST_IN_DATABASE));
    }

    @Transactional
    @Override
    public CinemaHall update(Long cinemaHallId, CinemaHall cinemaHall) throws NotValidCinemaHallException, NotFoundCinemaException, NotFoundCinemaHallException {
        CinemaHall cinemaHallDb = getById(cinemaHallId);
        CinemaHall cinemaHallToUpdate = resolveOrdGetCinemaHall(cinemaHall);
        Cinema cinema = getCinema(cinemaHall.getCinema().getId());
        cinemaHallToUpdate.setCinema(cinema);

        cinemaHallToUpdate.setId(cinemaHallDb.getId());
        cinemaHallToUpdate.setCreatedDate(cinemaHallDb.getCreatedDate());

        return cinemaHallRepository.save(cinemaHallToUpdate);
    }

    @Override
    public void deleteCinemaHallFromCinema(Long cinemaHallId) throws NotFoundCinemaHallException {
        CinemaHall cinemaHall = getById(cinemaHallId);
        deleteCinemaFromCinemaHall(cinemaHall);

        cinemaHallRepository.save(cinemaHall);
    }

    @Override
    public Set<CinemaHall> getByCinemaId(Long cinemaId) {
        return cinemaHallRepository.findByDeletedAndCinema_Id(false, cinemaId);
    }

    @Override
    public Page<CinemaHall> getPageCinemaHallByCinemaId(Long cinemaId, Pageable pageable) {
        return cinemaHallRepository.findByCinema_IdAndDeleted(cinemaId, false, pageable);
    }

    private Cinema getCinema(Long cinemaId) throws NotFoundCinemaException {
        Optional<Cinema> optionalCinema = cinemaRepository.findByIdAndDeleted(cinemaId, false);

        return optionalCinema
                .orElseThrow(() -> new NotFoundCinemaException(CINEMA_HALL_DOES_NOT_EXIST_IN_DATABASE));
    }

    private CinemaHall resolveOrdGetCinemaHall(CinemaHall cinemaHall) throws NotValidCinemaHallException {
        CinemaHall cinemaHallToReturn;
        Optional<CinemaHall> optionalCinemaHall = cinemaHallRepository
                .findByNameAndWidthAndHeightAndCinema_Id(cinemaHall.getName(), cinemaHall.getWidth(),
                        cinemaHall.getHeight(), cinemaHall.getCinema().getId());

        if (optionalCinemaHall.isPresent()) {
            cinemaHallToReturn = optionalCinemaHall.get();

            if (cinemaHallToReturn.isDeleted()) {
                cinemaHallToReturn.setDeleted(false);
            } else {
                throw new NotValidCinemaHallException(CINEMA_HALL_ALREADY_EXISTS_IN_DATABASE);
            }

        } else {
            cinemaHallToReturn = buildCinemaHall(cinemaHall);
        }

        return cinemaHallToReturn;
    }

    private CinemaHall buildCinemaHall(CinemaHall cinemaHall) {
        return CinemaHall
                .builder()
                .name(cinemaHall.getName())
                .width(cinemaHall.getWidth())
                .height(cinemaHall.getHeight())
                .build();
    }

    private void deleteCinemaFromCinemaHall(CinemaHall cinemaHall) {
        if (cinemaHall.getCinema() != null) {
            cinemaHall.setDeleted(true);
            cinemaHall.setCinema(null);
        }
    }
}
