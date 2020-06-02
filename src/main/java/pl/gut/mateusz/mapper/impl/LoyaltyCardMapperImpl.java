package pl.gut.mateusz.mapper.impl;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dao.LoyaltyCard;
import pl.gut.mateusz.domain.dto.LoyaltyCardDto;
import pl.gut.mateusz.mapper.LoyaltyCardMapper;

import java.time.LocalDate;

@Component
public class LoyaltyCardMapperImpl implements LoyaltyCardMapper {

    @Override
    public LoyaltyCardDto pageLoyaltyCardToPageLoyaltyCardDto(LoyaltyCard loyaltyCard) {
        return loyaltyCard == null ? null : LoyaltyCardDto.builder()
                .id(loyaltyCard.getId())
                .expirationDate(loyaltyCard.getExpirationDate().toString())
                .discount(loyaltyCard.getDiscount())
                .customerId(loyaltyCard.getCustomer().getId())
                .build();
    }

    @Override
    public LoyaltyCard loyaltyCardDtoToLoyaltyCard(LoyaltyCardDto loyaltyCardDto) {
        return loyaltyCardDto == null ? null : LoyaltyCard.builder()
                .id(loyaltyCardDto.getId())
                .expirationDate(loyaltyCardDto.getExpirationDate() == null ? null : LocalDate.parse(loyaltyCardDto.getExpirationDate()))
                .discount(loyaltyCardDto.getDiscount())
                .customer(Customer.builder().id(loyaltyCardDto.getCustomerId()).build())
                .build();
    }

    @Override
    public Page<LoyaltyCardDto> pageLoyaltyCardToPageLoyaltyCardDto(Page<LoyaltyCard> page) {
        return page == null ? null : page
                .map(this::pageLoyaltyCardToPageLoyaltyCardDto);
    }
}
