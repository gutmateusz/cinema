package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.LoyaltyCard;
import pl.gut.mateusz.domain.dto.*;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotFoundLoyaltyCardException;
import pl.gut.mateusz.exception.NotValidLoyaltyCardException;
import pl.gut.mateusz.mapper.LoyaltyCardMapper;
import pl.gut.mateusz.mapper.apiresponse.ApiResponseMapperNotificator;
import pl.gut.mateusz.service.LoyaltyCardService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/loyalty-cards")
public class LoyaltyCardController {

    private final LoyaltyCardService loyaltyCardService;
    private final LoyaltyCardMapper loyaltyCardMapper;

    @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#loyaltyCardDto.customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponseDto<LoyaltyCardDto>> saveLoyaltyCard(@RequestBody LoyaltyCardDto loyaltyCardDto) {
        LoyaltyCard loyaltyCard = loyaltyCardMapper.loyaltyCardDtoToLoyaltyCard(loyaltyCardDto);
        LoyaltyCard loyaltyCardToReturn;

        try {
            loyaltyCardToReturn = loyaltyCardService.save(loyaltyCard);
        } catch (NotFoundCustomerException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00003,
                    HttpStatus.NOT_FOUND);
        } catch (NotValidLoyaltyCardException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002,
                    HttpStatus.BAD_REQUEST);
        }

        LoyaltyCardDto dto = loyaltyCardMapper.loyaltyCardToLoyaltyCardDto(loyaltyCardToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<LoyaltyCardDto>> getLoyaltyCard(@PathVariable Long id) {
        LoyaltyCard loyaltyCardToReturn;

        try {
            loyaltyCardToReturn = loyaltyCardService.getById(id);
        } catch (NotFoundLoyaltyCardException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        LoyaltyCardDto dto = loyaltyCardMapper.loyaltyCardToLoyaltyCardDto(loyaltyCardToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping("/extend/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> extendLoyaltyCard(@PathVariable Long id) {
        try {
            loyaltyCardService.extend(id);
        } catch (NotFoundLoyaltyCardException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }


    @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteLoyaltyCard(@PathVariable Long id) {
        try {
            loyaltyCardService.deleteById(id);
        } catch (NotFoundLoyaltyCardException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/page")
    public ResponseEntity<ApiResponseDto<Page<LoyaltyCardDto>>> getLoyaltyCardPage(@RequestParam Long customerId,
                                                                                   @RequestParam Integer page,
                                                                                   @RequestParam Integer size) {
        Page<LoyaltyCard> loyaltyCardsToReturn = loyaltyCardService.getPageByCustomerId(customerId, PageRequest.of(page, size));


        Page<LoyaltyCardDto> dto = loyaltyCardMapper.pageLoyaltyCardToPageLoyaltyCardDto(loyaltyCardsToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }
}
