package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dto.RepertoireDto;
import pl.gut.mateusz.exception.NotFoundRepertoireException;
import pl.gut.mateusz.exception.NotValidCinemaHallException;
import pl.gut.mateusz.exception.NotValidMovieException;
import pl.gut.mateusz.exception.NotValidRepertoireException;
import pl.gut.mateusz.mapper.RepertoireMapper;
import pl.gut.mateusz.service.RepertoireService;

import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/repertoires")
public class RepertoireController {

    private final RepertoireService repertoireService;
    private final RepertoireMapper repertoireMapper;


    //  @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping
    public RepertoireDto saveRepertoire(@RequestBody RepertoireDto repertoireDto) throws NotValidCinemaHallException, NotValidRepertoireException, NotValidMovieException {
        return repertoireMapper.repertoireToRepertoireDto(repertoireService.save(repertoireMapper.repertoireDtoToRepertoire(repertoireDto)));
    }

    // @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping
    public RepertoireDto updateRepertoire(@RequestBody RepertoireDto repertoireDto) throws NotValidCinemaHallException {
        return repertoireMapper.repertoireToRepertoireDto(repertoireService.update(repertoireMapper.repertoireDtoToRepertoire(repertoireDto)));
    }

    @GetMapping("/{id}")
    public RepertoireDto getRepertoire(@PathVariable Long id) throws NotFoundRepertoireException {
        return repertoireMapper.repertoireToRepertoireDto(repertoireService.getById(id));
    }

    // @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public void deleteRepertoire(@PathVariable Long id) {
        repertoireService.deleteById(id);
    }

    @GetMapping("/page")
    public Page<RepertoireDto> getRepertoirePage(@RequestParam Long movieId, @RequestParam Integer page, @RequestParam Integer size) {
        return repertoireMapper.pageRepertoireToPageRepertoireDto(repertoireService.getRepertoirePageByMovieId(movieId, PageRequest.of(page, size)));
    }

    @GetMapping("/all")
    public Set<RepertoireDto> getRepertoires() {
        return repertoireMapper.setRepertoireToSetRepertoireDto(repertoireService.getAll());
    }
}
