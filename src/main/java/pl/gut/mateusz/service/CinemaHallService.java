package pl.gut.mateusz.service;

import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundCinemaHallException;
import pl.gut.mateusz.exception.NotValidCinemaHallException;

import java.util.Set;

public interface CinemaHallService {

    CinemaHall save(CinemaHall cinemaHall) throws NotFoundCinemaException, NotValidCinemaHallException;

    CinemaHall update(CinemaHall cinemaHall) throws NotValidCinemaHallException;

    CinemaHall getById(Long id) throws NotFoundCinemaHallException;

    void deleteCinemaHallFromCinema(Long cinemaHallId) throws NotFoundCinemaException, NotFoundCinemaHallException;

    Set<CinemaHall> getByCinemaId(Long cinemaId);
}
