package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class CinemaHallServiceImpl implements CinemaHallService {

    private final CinemaHallRepository cinemaHallRepository;
    private final CinemaRepository cinemaRepository;

    @Override
    @Transactional
    public CinemaHall save(CinemaHall cinemaHall) throws NotValidCinemaHallException, NotFoundCinemaException {
        Cinema cinema = getCinema(cinemaHall.getCinema().getId());
        CinemaHall cinemaHallToReturn = getCinemaHallForAdd(cinemaHall);
        cinemaHallToReturn.setCinema(cinema);

        return cinemaHallRepository.save(cinemaHallToReturn);
    }

    @Override
    public CinemaHall getById(Long id) throws NotFoundCinemaHallException {
        Optional<CinemaHall> optionalCinemaHall = cinemaHallRepository.findByIdAndDeleted(id, false);

        return optionalCinemaHall
                .orElseThrow(() -> new NotFoundCinemaHallException("Cinema hall does not exist in database"));
    }

    @Override
    public CinemaHall update(CinemaHall cinemaHall) throws NotValidCinemaHallException {
        Optional<CinemaHall> optionalCinemaHall = cinemaHallRepository.findByIdAndDeleted(cinemaHall.getId(), false);

        return optionalCinemaHall
                .map(cinemaHallDb -> {
                    cinemaHall.setCreatedBy(cinemaHallDb.getCreatedBy());
                    cinemaHall.setCreatedDate(cinemaHallDb.getCreatedDate());

                    return cinemaHallRepository.save(cinemaHall);
                })
                .orElseThrow(() -> new NotValidCinemaHallException("Cinema hall does not exist in database"));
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


    private Cinema getCinema(Long cinemaId) throws NotFoundCinemaException {
        Optional<Cinema> optionalCinema = cinemaRepository.findByIdAndDeleted(cinemaId, false);

        return optionalCinema
                .orElseThrow(() -> new NotFoundCinemaException("Cinema does not exist in database"));
    }

    private CinemaHall getCinemaHallForAdd(CinemaHall cinemaHall) throws NotValidCinemaHallException {
        CinemaHall cinemaHallToReturn;
        Optional<CinemaHall> optionalCinemaHall = cinemaHallRepository
                .findByNameAndWidthAndHeightAndCinema_Id(cinemaHall.getName(), cinemaHall.getWidth(),
                        cinemaHall.getHeight(), cinemaHall.getCinema().getId());

        if (optionalCinemaHall.isPresent()) {
            CinemaHall cinemaHallDB = optionalCinemaHall.get();

            if (!cinemaHallDB.isDeleted()) {
                throw new NotValidCinemaHallException("Cinema hall is already use");
            }
            cinemaHallToReturn = cinemaHallDB;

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
