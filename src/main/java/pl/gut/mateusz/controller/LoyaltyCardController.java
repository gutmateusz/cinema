package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.LoyaltyCard;
import pl.gut.mateusz.domain.dto.*;
import pl.gut.mateusz.domain.enums.Errors;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotFoundLoyaltyCardException;
import pl.gut.mateusz.mapper.LoyaltyCardMapper;
import pl.gut.mateusz.service.LoyaltyCardService;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/loyalty-cards")
public class LoyaltyCardController {

    private final LoyaltyCardService loyaltyCardService;
    private final LoyaltyCardMapper loyaltyCardMapper;

    //  @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#loyaltyCardDto.customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponseDto<LoyaltyCardDto>> saveLoyaltyCard(@RequestBody LoyaltyCardDto loyaltyCardDto) {
        LoyaltyCard loyaltyCard = loyaltyCardMapper.loyaltyCardDtoToLoyaltyCard(loyaltyCardDto);
        LoyaltyCard loyaltyCardToReturn;

        try {
            loyaltyCardToReturn = loyaltyCardService.save(loyaltyCard);
        } catch (NotFoundCustomerException e) {
            log.error(Errors.CUSTOMER.getDscExists(), e);
            ApiResponseDto<LoyaltyCardDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00002, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (NotFoundLoyaltyCardException e) {
            log.error(Errors.LOYALTY_CARD.getDscExists(), e);
            ApiResponseDto<LoyaltyCardDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.LOYALTY_CARD.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        LoyaltyCardDto dto = loyaltyCardMapper.LoyaltyCardToLoyaltyCardDto(loyaltyCardToReturn);
        ApiResponseDto<LoyaltyCardDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);

    }

    // @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<LoyaltyCardDto>> getLoyaltyCard(@PathVariable Long id) {
        LoyaltyCard loyaltyCardToReturn;

        try {
            loyaltyCardToReturn = loyaltyCardService.getById(id);
        } catch (NotFoundLoyaltyCardException e) {
            log.error(Errors.LOYALTY_CARD.getDscNotExists(), e);
            ApiResponseDto<LoyaltyCardDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.LOYALTY_CARD.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        LoyaltyCardDto dto = loyaltyCardMapper.LoyaltyCardToLoyaltyCardDto(loyaltyCardToReturn);
        ApiResponseDto<LoyaltyCardDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#loyaltyCardDto.customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping("/extend/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> extendLoyaltyCard(@PathVariable Long id) {

        try {
            loyaltyCardService.extend(id);
        } catch (NotFoundLoyaltyCardException e) {
            log.error(Errors.LOYALTY_CARD.getDscNotExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.LOYALTY_CARD.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }


    //  @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteLoyaltyCard(@PathVariable Long id) {
        try {
            loyaltyCardService.deleteById(id);
        } catch (NotFoundLoyaltyCardException e) {
            log.error(Errors.LOYALTY_CARD.getDscNotExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.LOYALTY_CARD.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/page")
    public ResponseEntity<ApiResponseDto<Page<LoyaltyCardDto>>> getLoyaltyCardPage(@RequestParam Long customerId,
                                                                                   @RequestParam Integer page, @RequestParam Integer size) {
        Page<LoyaltyCard> loyaltyCardsToReturn = loyaltyCardService.getPageByCustomerId(customerId, PageRequest.of(page, size));


        Page<LoyaltyCardDto> dto = loyaltyCardMapper.pageLoyaltyCardToPageLoyaltyCardDto(loyaltyCardsToReturn);
        ApiResponseDto<Page<LoyaltyCardDto>> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    private ApiErrorDto getErrorDto(ApiErrorCodeEnum apiErrorCode, String msg) {
        return ApiErrorDto.builder()
                .apiErrorCode(apiErrorCode)
                .msg(msg)
                .build();
    }
}
