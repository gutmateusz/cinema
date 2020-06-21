package pl.gut.mateusz.controller;

import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.LoyaltyCard;
import pl.gut.mateusz.domain.dto.LoyaltyCardDto;
import pl.gut.mateusz.exception.LoyaltyCardExistingException;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotFoundLoyaltyCardException;
import pl.gut.mateusz.exception.NotValidLoyaltyCardException;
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
    public ResponseEntity<LoyaltyCardDto> saveLoyaltyCard(@RequestBody LoyaltyCardDto loyaltyCardDto) {
        LoyaltyCard loyaltyCard = loyaltyCardMapper.loyaltyCardDtoToLoyaltyCard(loyaltyCardDto);
        LoyaltyCard loyaltyCardToReturn = null;

        try {
            loyaltyCardToReturn = loyaltyCardService.save(loyaltyCard);
        } catch (LoyaltyCardExistingException e) {
            log.error("Loyalty card already exists", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (NotFoundCustomerException e) {
            log.error("Customer does not exist", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        LoyaltyCardDto dto = loyaltyCardMapper.LoyaltyCardToLoyaltyCardDto(loyaltyCardToReturn);
        return ResponseEntity.ok(dto);

    }

    // @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#loyaltyCardDto.customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping
    public ResponseEntity<LoyaltyCardDto> extendLoyaltyCard(@RequestBody LoyaltyCardDto loyaltyCardDto) {
        LoyaltyCard loyaltyCard = loyaltyCardMapper.loyaltyCardDtoToLoyaltyCard(loyaltyCardDto);
        LoyaltyCard loyaltyCardToReturn = null;

        try {
            loyaltyCardToReturn = loyaltyCardService.extend(loyaltyCard);
        } catch (NotValidLoyaltyCardException e) {
            log.error("Incorrect loyalty card", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        LoyaltyCardDto dto = loyaltyCardMapper.LoyaltyCardToLoyaltyCardDto(loyaltyCardToReturn);
        return ResponseEntity.ok(dto);
    }

    // @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<LoyaltyCardDto> getLoyaltyCard(@PathVariable Long id) {
        LoyaltyCard loyaltyCardToReturn = null;

        try {
            loyaltyCardToReturn = loyaltyCardService.getById(id);
        } catch (NotFoundLoyaltyCardException e) {
            log.error("Loyalty card does not exist", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        LoyaltyCardDto dto = loyaltyCardMapper.LoyaltyCardToLoyaltyCardDto(loyaltyCardToReturn);
        return ResponseEntity.ok(dto);
    }

    //  @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteLoyaltyCard(@PathVariable Long id) {
        loyaltyCardService.deleteById(id);

        return ResponseEntity.ok(true);
    }

    // @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/page")
    public ResponseEntity<Page<LoyaltyCardDto>> getLoyaltyCardPage(@RequestParam Long customerId, @RequestParam Integer page, @RequestParam Integer size) {
        Page<LoyaltyCard> loyaltyCards = loyaltyCardService.getPageByCustomerId(customerId, PageRequest.of(page, size));

        Page<LoyaltyCardDto> dto = loyaltyCardMapper.pageLoyaltyCardToPageLoyaltyCardDto(loyaltyCards);


        return ResponseEntity.ok(dto);
    }
}
