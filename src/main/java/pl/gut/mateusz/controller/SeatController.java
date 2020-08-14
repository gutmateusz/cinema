package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dto.ApiResponseDto;
import pl.gut.mateusz.domain.dto.SeatDto;
import pl.gut.mateusz.mapper.apiresponse.ApiResponseMapperNotificator;
import pl.gut.mateusz.service.SeatService;

import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/seats")
public class SeatController {

    private final SeatService seatService;

    @GetMapping("/repertories")
    public ResponseEntity<ApiResponseDto<Set<SeatDto>>> getTakenSeatByRepertoireId(@RequestParam Long repertoireId) {
        Set<SeatDto> seats = seatService.takenSeats(repertoireId);

        return ApiResponseMapperNotificator.responseEntity(seats);
    }
}
