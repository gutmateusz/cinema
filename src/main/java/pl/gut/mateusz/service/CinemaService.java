package pl.gut.mateusz.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.exception.NotFoundAddressException;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotValidAddressException;
import pl.gut.mateusz.exception.NotValidCinemaException;

import java.util.Set;

public interface CinemaService {
    Cinema save(Cinema cinema) throws NotValidCinemaException;

    Cinema update(Long cinemaId, Cinema cinema) throws NotFoundCinemaException, NotValidCinemaException;

    Cinema getById(Long id) throws NotFoundCinemaException;

    void deleteById(Long id) throws NotFoundCinemaException;

    Page<Cinema> getCinemaPage(String city, Pageable pageable);

    Set<Cinema>findByCity(String city);

    Set<Cinema> getAllCinemas();
}
