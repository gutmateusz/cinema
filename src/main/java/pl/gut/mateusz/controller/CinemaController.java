package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dto.CinemaDto;
import pl.gut.mateusz.mapper.CinemaMapper;
import pl.gut.mateusz.service.CinemaService;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/cinemas")
public class CinemaController {

    private final CinemaService cinemaService;
    private final CinemaMapper cinemaMapper;

    //@PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public CinemaDto saveCinema(@RequestBody CinemaDto cinemaDto) {
        return cinemaMapper
                .cinemaToCinemaDto(cinemaService.save(cinemaMapper.cinemaDtoToCinema(cinemaDto)));
    }

    // @PreAuthorize("hasRole('ADMIN')")
    @PutMapping
    public CinemaDto updateCinema(@RequestBody CinemaDto cinemaDto) {
        return cinemaMapper
                .cinemaToCinemaDto(cinemaService.update(cinemaMapper.cinemaDtoToCinema(cinemaDto)));
    }

    //@PreAuthorize(" isAuthenticated() || hasRole('ADMIN')")
    @GetMapping("/{id}")
    public CinemaDto getCinemaById(@PathVariable Long id) {
        return cinemaMapper.cinemaToCinemaDto(cinemaService.getById(id));
    }

    // @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteCinemaById(@PathVariable Long id) {
        cinemaService.deleteById(id);
    }

    // @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/page")
    public Page<CinemaDto> getCinemaPage(@RequestParam Integer page, @RequestParam Integer size) {
        return cinemaMapper.pageCinemaToPageCinemaDto(cinemaService.getCinemaPage(PageRequest.of(page, size)));
    }
}
