package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.dao.Price;
import pl.gut.mateusz.domain.dto.*;
import pl.gut.mateusz.domain.enums.Errors;
import pl.gut.mateusz.exception.NotFoundPriceException;
import pl.gut.mateusz.exception.NotFoundRepertoireException;
import pl.gut.mateusz.exception.PriceNotFoundException;
import pl.gut.mateusz.mapper.PriceMapper;
import pl.gut.mateusz.service.PriceService;

import javax.validation.Valid;
import java.util.Set;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/prices")
public class PriceController {

    private final PriceService priceService;
    private final PriceMapper priceMapper;

    @PostMapping
    public ResponseEntity<ApiResponseDto<PriceDto>> savePrice(@RequestBody @Valid PriceDto priceDto) {
        Price price = priceMapper.priceDtoToPrice(priceDto);
        Price priceToReturn = priceService.savePrice(price);

        PriceDto dto = priceMapper.priceToPriceDto(priceToReturn);
        ApiResponseDto<PriceDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping
    public ResponseEntity<ApiResponseDto<Set<PriceDto>>> getPrices(@RequestParam ForeignCurrency currency, @RequestParam Long repertoireId) {
        Set<Price> pricesToReturn;

        try {
            pricesToReturn = priceService.getPrices(currency, repertoireId);
        } catch (PriceNotFoundException e) {
            log.error(Errors.MOVIE.getDscNotExists(), e);
            ApiResponseDto<Set<PriceDto>> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.MOVIE.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        } catch (NotFoundRepertoireException e) {
            log.error(Errors.REPERTOIRE.getDscNotExists(), e);
            ApiResponseDto<Set<PriceDto>> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.REPERTOIRE.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        Set<PriceDto> dto = priceMapper.setPriceToSetPriceDto(pricesToReturn);
        ApiResponseDto<Set<PriceDto>> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> deletePrice(@PathVariable Long id) {

        try {
            priceService.deletePrice(id);
        } catch (NotFoundPriceException e) {
            log.error(Errors.MOVIE.getDscNotExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.MOVIE.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    private ApiErrorDto getErrorDto(ApiErrorCodeEnum apiErrorCode, String msg) {
        return ApiErrorDto.builder()
                .apiErrorCode(apiErrorCode)
                .msg(msg)
                .build();
    }
}
