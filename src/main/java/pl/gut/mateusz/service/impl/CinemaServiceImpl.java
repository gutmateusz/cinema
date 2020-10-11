package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotValidCinemaException;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.service.CinemaService;

import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CinemaServiceImpl implements CinemaService {

    public static final String CINEMA_DOES_NOT_EXIST_IN_DATABASE = "Cinema does not exist in database";
    public static final String CINEMA_ALREADY_EXISTS_IN_DATABASE = "Cinema already exists in database";
    private final CinemaRepository cinemaRepository;


    @Override
    public Cinema save(Cinema cinema) throws NotValidCinemaException {
        Cinema cinemaToReturn = resolveOrGetCinema(cinema);

        return cinemaRepository.save(cinemaToReturn);
    }

    @Override
    public Cinema getById(Long id) throws NotFoundCinemaException {
        Optional<Cinema> optionalCinema = cinemaRepository.findByIdAndDeleted(id, false);

        return optionalCinema
                .orElseThrow(() -> new NotFoundCinemaException(CINEMA_DOES_NOT_EXIST_IN_DATABASE));
    }

    @Override
    public Cinema update(Long cinemaId, Cinema cinema) throws NotValidCinemaException, NotFoundCinemaException {
        Cinema cinemaFromDb = getById(cinemaId);
        Cinema cinemaToUpdate = resolveOrGetCinema(cinema);

        cinemaToUpdate.setId(cinemaFromDb.getId());
        cinemaToUpdate.setCreatedDate(cinemaFromDb.getCreatedDate());

        return cinemaRepository.save(cinemaToUpdate);
    }

    @Override
    public void deleteById(Long id) throws NotFoundCinemaException {
        Cinema cinema = getById(id);
        cinema.setDeleted(true);

        cinemaRepository.save(cinema);
    }

    @Override
    public Page<Cinema> getCinemaPage(String city, Pageable pageable) {
        return cinemaRepository.findByAddress_CityAndDeleted(city, false, pageable);
    }

    @Override
    public Set<Cinema> findByCity(String city) {
        return cinemaRepository.findByAddress_CityAndDeleted(city, false);
    }

    @Override
    public Set<Cinema> getAllCinemas() {
        return cinemaRepository.findByAndDeleted(false);
    }

    private Cinema resolveOrGetCinema(Cinema cinema) throws NotValidCinemaException {
        Cinema cinemaToReturn;
        Optional<Cinema> optionalCinema = cinemaRepository
                .findByNameAndAddress_CityAndAddress_StreetAndAddress_Number(cinema.getName(), cinema.getAddress().getCity(),
                        cinema.getAddress().getStreet(), cinema.getAddress().getNumber());

        if (optionalCinema.isEmpty()) {
            cinemaToReturn = cinema;
        } else {
            throw new NotValidCinemaException(CINEMA_ALREADY_EXISTS_IN_DATABASE);
        }
        return cinemaToReturn;
    }
}
