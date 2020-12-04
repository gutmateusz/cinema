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

    @Transactional(rollbackFor = {NotValidCinemaHallException.class, NotFoundCinemaException.class})
    @Override
    public CinemaHall add(Long cinemaId, CinemaHall cinemaHall) throws NotValidCinemaHallException, NotFoundCinemaException {
        Cinema cinema = getCinema(cinemaId);
        CinemaHall cinemaHallToReturn = resolveOrdGetCinemaHall(cinemaId, cinemaHall);
        cinemaHallToReturn.setCinema(cinema);

        return cinemaHallRepository.save(cinemaHallToReturn);
    }

    @Override
    public CinemaHall getById(Long id) throws NotFoundCinemaHallException {
        Optional<CinemaHall> optionalCinemaHall = cinemaHallRepository.findByIdAndDeleted(id, false);

        return optionalCinemaHall
                .orElseThrow(() -> new NotFoundCinemaHallException(CINEMA_HALL_DOES_NOT_EXIST_IN_DATABASE));
    }

    @Transactional(rollbackFor = {
            NotValidCinemaHallException.class, NotFoundCinemaException.class, NotFoundCinemaHallException.class})
    @Override
    public CinemaHall update(Long cinemaId, Long cinemaHallId, CinemaHall cinemaHall) throws NotValidCinemaHallException,
            NotFoundCinemaException, NotFoundCinemaHallException {

        Cinema cinema = getCinema(cinemaId);
        CinemaHall cinemaHallDb = getById(cinemaHallId);
        CinemaHall cinemaHallToUpdate = checkIfExistsInDb(cinemaId, cinemaHall);

        cinemaHallDb.setCinema(cinema);
        cinemaHallDb.setHeight(cinemaHallToUpdate.getHeight());
        cinemaHallDb.setWidth(cinemaHallToUpdate.getWidth());
        cinemaHallDb.setName(cinemaHallToUpdate.getName());

        return cinemaHallRepository.save(cinemaHallDb);
    }

    @Override
    public void deleteCinemaHall(Long cinemaHallId) throws NotFoundCinemaHallException {
        CinemaHall cinemaHall = getById(cinemaHallId);
        cinemaHall.setDeleted(true);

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

    private CinemaHall resolveOrdGetCinemaHall(Long cinemaId, CinemaHall cinemaHall) throws NotValidCinemaHallException {
        CinemaHall cinemaHallToReturn;
        Optional<CinemaHall> optionalCinemaHall = cinemaHallRepository
                .findByNameAndWidthAndHeightAndCinema_Id(cinemaHall.getName(), cinemaHall.getWidth(),
                        cinemaHall.getHeight(), cinemaId);

        if (optionalCinemaHall.isPresent()) {
            cinemaHallToReturn = optionalCinemaHall.get();

            if (cinemaHallToReturn.isDeleted()) {
                cinemaHallToReturn.setDeleted(false);
            } else {
                throw new NotValidCinemaHallException(CINEMA_HALL_ALREADY_EXISTS_IN_DATABASE);
            }

        } else {
            cinemaHallToReturn = cinemaHall;
        }

        return cinemaHallToReturn;
    }

    private CinemaHall checkIfExistsInDb(Long cinemaId, CinemaHall cinemaHall) throws NotValidCinemaHallException {
        CinemaHall cinemaHallToReturn;
        Optional<CinemaHall> optionalCinemaHall = cinemaHallRepository
                .findByNameAndWidthAndHeightAndCinema_Id(cinemaHall.getName(), cinemaHall.getWidth(),
                        cinemaHall.getHeight(), cinemaId);

        if (optionalCinemaHall.isEmpty()) {
            cinemaHallToReturn = cinemaHall;

        } else {
            throw new NotValidCinemaHallException(CINEMA_HALL_ALREADY_EXISTS_IN_DATABASE);
        }

        return cinemaHallToReturn;
    }
}
