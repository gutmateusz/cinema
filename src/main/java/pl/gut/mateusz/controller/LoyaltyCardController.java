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

import javax.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/loyalty-cards")
public class LoyaltyCardController {

    private final LoyaltyCardService loyaltyCardService;
    private final LoyaltyCardMapper loyaltyCardMapper;

    @PreAuthorize("@securityServiceImpl.hasAccessToUser(#customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @PostMapping("/customers/{customerId}")
    public ResponseEntity<ApiResponseDto<LoyaltyCardDto>> addLoyaltyCard(@PathVariable Long customerId) {
        LoyaltyCard loyaltyCardToReturn;

        try {
            loyaltyCardToReturn = loyaltyCardService.add(customerId);
        } catch (NotFoundCustomerException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);
        } catch (NotValidLoyaltyCardException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.BAD_REQUEST);
        }

        LoyaltyCardDto dto = loyaltyCardMapper.loyaltyCardToLoyaltyCardDto(loyaltyCardToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("@securityServiceImpl.hasAccessToLoyaltyCardByUser(#customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/customers/{customerId}")
    public ResponseEntity<ApiResponseDto<LoyaltyCardDto>> getLoyaltyCard(@PathVariable Long customerId) {
        LoyaltyCard loyaltyCardToReturn;

        try {
            loyaltyCardToReturn = loyaltyCardService.getByCustomerId(customerId);
        } catch (NotFoundLoyaltyCardException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);
        }

        LoyaltyCardDto dto = loyaltyCardMapper.loyaltyCardToLoyaltyCardDto(loyaltyCardToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("@securityServiceImpl.hasAccessToLoyaltyCardByUser(#customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/has/customers/{customerId}")
    public ResponseEntity<ApiResponseDto<Boolean>> checkIfHasCard(@PathVariable Long customerId) {
        boolean loyaltyCardToReturn;
        loyaltyCardToReturn = loyaltyCardService.checkIfCustomerHasCard(customerId);

        return ApiResponseMapperNotificator.responseEntity(loyaltyCardToReturn);
    }

    @PreAuthorize("@securityServiceImpl.hasAccessToLoyaltyCardByCard(#cardId) || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping("/{cardId}")
    public ResponseEntity<ApiResponseDto<LoyaltyCardDto>> updateLoyaltyCard(@PathVariable Long cardId,
                                                                            @RequestBody @Valid LoyaltyCardDto card) {
        LoyaltyCard loyaltyCard = loyaltyCardMapper.loyaltyCardDtoToLoyaltyCard(card);
        LoyaltyCard loyaltyCardToReturn;
        try {
            loyaltyCardToReturn = loyaltyCardService.update(cardId, loyaltyCard);
        } catch (NotFoundLoyaltyCardException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);
        }

        LoyaltyCardDto dto = loyaltyCardMapper.loyaltyCardToLoyaltyCardDto(loyaltyCardToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }


    @PreAuthorize("@securityServiceImpl.hasAccessToLoyaltyCardByCard(#cardId) || hasAnyRole('SELLER', 'ADMIN')")
    @DeleteMapping("/{cardId}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteLoyaltyCard(@PathVariable Long cardId) {
        try {
            loyaltyCardService.deleteById(cardId);
        } catch (NotFoundLoyaltyCardException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @GetMapping("/customers-page/{customerId}")
    public ResponseEntity<ApiResponseDto<Page<LoyaltyCardDto>>> getLoyaltyCardPage(@PathVariable Long customerId,
                                                                                   @RequestParam Integer page,
                                                                                   @RequestParam Integer size) {
        Page<LoyaltyCard> loyaltyCardsToReturn = loyaltyCardService.getPageByCustomerId(customerId, PageRequest.of(page, size));


        Page<LoyaltyCardDto> dto = loyaltyCardMapper.pageLoyaltyCardToPageLoyaltyCardDto(loyaltyCardsToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }
}
