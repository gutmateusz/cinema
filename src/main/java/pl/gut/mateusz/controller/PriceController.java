package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.dao.Price;
import pl.gut.mateusz.domain.dto.*;
import pl.gut.mateusz.exception.NotFoundPriceException;
import pl.gut.mateusz.exception.NotFoundRepertoireException;
import pl.gut.mateusz.exception.PriceNotFoundException;
import pl.gut.mateusz.mapper.PriceMapper;
import pl.gut.mateusz.mapper.apiresponse.ApiResponseMapperNotificator;
import pl.gut.mateusz.service.PriceService;

import javax.validation.Valid;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/prices")
public class PriceController {

    private final PriceService priceService;
    private final PriceMapper priceMapper;


    @PostMapping
    public ResponseEntity<ApiResponseDto<PriceDto>> savePrice(@RequestBody @Valid PriceDto priceDto) {
        Price price = priceMapper.priceDtoToPrice(priceDto);
        Price priceToReturn;

        priceToReturn = priceService.savePrice(price);

        PriceDto dto = priceMapper.priceToPriceDto(priceToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDto<PriceDto>> updatePrice(@PathVariable Long id, @RequestBody @Valid PriceDto priceDto) {
        Price price = priceMapper.priceDtoToPrice(priceDto);
        Price priceToReturn;

        priceToReturn = priceService.updatePrice(id, price);

        PriceDto dto = priceMapper.priceToPriceDto(priceToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<PriceDto>> getByPriceId(@PathVariable Long id) {
        Price priceToReturn;

        try {
            priceToReturn = priceService.getPriceById(id);
        } catch (NotFoundPriceException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00002, HttpStatus.NOT_FOUND);
        }

        PriceDto dto = priceMapper.priceToPriceDto(priceToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @GetMapping
    public ResponseEntity<ApiResponseDto<Set<PriceDto>>> getPrices(@RequestParam ForeignCurrency currency,
                                                                   @RequestParam Long repertoireId) {
        Set<Price> pricesToReturn;

        try {
            pricesToReturn = priceService.getPrices(currency, repertoireId);
        } catch (NotFoundRepertoireException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        } catch (PriceNotFoundException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00002, HttpStatus.BAD_REQUEST);
        }

        Set<PriceDto> dto = priceMapper.setPriceToSetPriceDto(pricesToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> deletePrice(@PathVariable Long id) {
        try {
            priceService.deletePrice(id);
        } catch (NotFoundPriceException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }
}
