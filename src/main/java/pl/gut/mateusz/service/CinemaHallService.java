package pl.gut.mateusz.service;

import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundCinemaHallException;
import pl.gut.mateusz.exception.NotValidCinemaHallException;

import java.util.Set;

public interface CinemaHallService {
    CinemaHall save(CinemaHall cinemaHall) throws NotValidCinemaHallException, NotFoundCinemaException;

    CinemaHall update(CinemaHall cinemaHall) throws NotValidCinemaHallException, NotFoundCinemaException, NotFoundCinemaHallException;

    CinemaHall getById(Long id) throws NotFoundCinemaHallException;

    void deleteCinemaHallFromCinema(Long cinemaHallId) throws NotFoundCinemaHallException;

    Set<CinemaHall> getByCinemaId(Long cinemaId);
}
