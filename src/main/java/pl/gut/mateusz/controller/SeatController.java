package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.gut.mateusz.domain.dto.ApiResponseDto;
import pl.gut.mateusz.domain.dto.SeatResponseDto;
import pl.gut.mateusz.exception.NotFoundRepertoireException;
import pl.gut.mateusz.mapper.apiresponse.ApiResponseMapperNotificator;
import pl.gut.mateusz.service.SeatService;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/seats")
public class SeatController {

    private final SeatService seatService;

    @GetMapping
    public ResponseEntity<ApiResponseDto<SeatResponseDto>> getRepertoireSeats(@RequestParam Long repertoireId) {
        SeatResponseDto responseDto;
        try {
            responseDto = seatService.takenSeats(repertoireId);
        } catch (NotFoundRepertoireException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(responseDto);
    }
}
