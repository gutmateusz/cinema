package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dto.CinemaHallDto;
import pl.gut.mateusz.mapper.CinemaHallMapper;
import pl.gut.mateusz.service.CinemaHallService;

import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cinema-halls")
public class CinemaHallController {

    private final CinemaHallService cinemaHallService;
    private final CinemaHallMapper cinemaHallMapper;

    //@PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public CinemaHallDto saveCinemaHall(@RequestBody CinemaHallDto cinemaHallDto) {
        return cinemaHallMapper
                .cinemaHallToCinemaHallDto(cinemaHallService.save(cinemaHallMapper.cinemaHallDtoToCinemaHall(cinemaHallDto)));
    }

    // @PreAuthorize("hasRole('ADMIN')")
    @PutMapping
    public CinemaHallDto updateCinemaHall(@RequestBody CinemaHallDto cinemaHallDto) {
        return cinemaHallMapper
                .cinemaHallToCinemaHallDto(cinemaHallService.update(cinemaHallMapper.cinemaHallDtoToCinemaHall(cinemaHallDto)));
    }

    //@PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/{id}")
    public CinemaHallDto getCinemaHallById(@PathVariable Long id) {
        return cinemaHallMapper.cinemaHallToCinemaHallDto(cinemaHallService.getById(id));
    }

    //@PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteCinemaHallById(@PathVariable Long id) {
        cinemaHallService.deleteById(id);
    }

    // @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/cinemas/{cinemaId}")
    public Set<CinemaHallDto> getCinemaHallsByCinemaId(@PathVariable Long cinemaId) {
        return cinemaHallMapper.setCinemaHallToSetCinemaHallDto(cinemaHallService.getByCinemaId(cinemaId));
    }
}
