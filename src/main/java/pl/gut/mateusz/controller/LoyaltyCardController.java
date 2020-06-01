package pl.gut.mateusz.controller;

import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dto.LoyaltyCardDto;
import pl.gut.mateusz.mapper.LoyaltyCardMapper;
import pl.gut.mateusz.service.LoyaltyCardService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/loyalty-cards")
public class LoyaltyCardController {

    private final LoyaltyCardService loyaltyCardService;
    private final LoyaltyCardMapper loyaltyCardMapper;

    //  @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#loyaltyCardDto.customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @PostMapping
    public LoyaltyCardDto saveLoyaltyCard(@RequestBody  LoyaltyCardDto loyaltyCardDto) throws NotFoundException {
        return loyaltyCardMapper.pageLoyaltyCardToPageLoyaltyCardDto(loyaltyCardService
                .save(loyaltyCardMapper.loyaltyCardDtoToLoyaltyCard(loyaltyCardDto)));
    }

    // @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#loyaltyCardDto.customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping
    public LoyaltyCardDto extendLoyaltyCard(@RequestBody  LoyaltyCardDto loyaltyCardDto) throws NotFoundException {
        return loyaltyCardMapper.pageLoyaltyCardToPageLoyaltyCardDto(loyaltyCardService
                .extend(loyaltyCardMapper.loyaltyCardDtoToLoyaltyCard(loyaltyCardDto)));
    }

    // @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/{id}")
    public LoyaltyCardDto getLoyaltyCard(@PathVariable Long id) {
        return loyaltyCardMapper.pageLoyaltyCardToPageLoyaltyCardDto(loyaltyCardService.getById(id));
    }

    //  @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteLoyaltyCard(@PathVariable Long id) {
        loyaltyCardService.deleteById(id);
    }

    // @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/page")
    public Page<LoyaltyCardDto> getLoyaltyCardPage(@RequestParam Long customerId, @RequestParam Integer page, @RequestParam Integer size) {
        return loyaltyCardMapper.pageLoyaltyCardToPageLoyaltyCardDto(loyaltyCardService
                .getPageByCustomerId(customerId, PageRequest.of(page, size)));
    }
}
