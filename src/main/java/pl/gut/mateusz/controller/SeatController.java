package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dto.ApiErrorCodeEnum;
import pl.gut.mateusz.domain.dto.ApiResponseDto;
import pl.gut.mateusz.domain.dto.SeatDto;
import pl.gut.mateusz.domain.dto.SeatResponseDto;
import pl.gut.mateusz.exception.NotFoundRepertoireException;
import pl.gut.mateusz.mapper.apiresponse.ApiResponseMapperNotificator;
import pl.gut.mateusz.service.SeatService;

import java.util.Set;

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
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00003,
                    HttpStatus.BAD_REQUEST);
        }

        return ApiResponseMapperNotificator.responseEntity(responseDto);
    }
}
