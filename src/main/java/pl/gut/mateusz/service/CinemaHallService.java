package pl.gut.mateusz.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundCinemaHallException;
import pl.gut.mateusz.exception.NotValidCinemaHallException;

import java.util.Set;

public interface CinemaHallService {
    CinemaHall add(Long cinemaId, CinemaHall cinemaHall) throws NotValidCinemaHallException, NotFoundCinemaException;

    CinemaHall update(Long cinemaId,  Long cinemaHallId, CinemaHall cinemaHall) throws NotValidCinemaHallException, NotFoundCinemaException, NotFoundCinemaHallException;

    CinemaHall getById(Long id) throws NotFoundCinemaHallException;

    void deleteCinemaHallFromCinema(Long cinemaHallId) throws NotFoundCinemaHallException;

    Set<CinemaHall> getByCinemaId(Long cinemaId);

    Page<CinemaHall> getPageCinemaHallByCinemaId(Long cinemaId, Pageable pageable);
}
