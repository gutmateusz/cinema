package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.gut.mateusz.domain.dto.SeatDto;
import pl.gut.mateusz.service.SeatService;

import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/seats")
public class SeatController {

    private final SeatService seatService;

    @GetMapping("/{repertoireId}")
    public Set<SeatDto> getTakenSeatByRepertoireId(@PathVariable Long repertoireId){
        return seatService.takenSeats(repertoireId);
    }
}
