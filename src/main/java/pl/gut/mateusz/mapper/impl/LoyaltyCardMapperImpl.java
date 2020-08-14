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
    public LoyaltyCardDto LoyaltyCardToLoyaltyCardDto(LoyaltyCard loyaltyCard) {
        if (loyaltyCard == null) {
            return null;
        } else {
            return LoyaltyCardDto.builder()
                    .id(loyaltyCard.getId())
                    .expirationDate(loyaltyCard.getExpirationDate().toString())
                    .discount(loyaltyCard.getDiscount())
                    .customerId(loyaltyCard.getCustomer().getId())
                    .build();
        }
    }

    @Override
    public LoyaltyCard loyaltyCardDtoToLoyaltyCard(LoyaltyCardDto loyaltyCardDto) {
        if (loyaltyCardDto == null) {
            return null;
        } else {
            return LoyaltyCard.builder()
                    .id(loyaltyCardDto.getId())
                    .expirationDate(LocalDate.parse(loyaltyCardDto.getExpirationDate()))
                    .discount(loyaltyCardDto.getDiscount())
                    .customer(Customer.builder().id(loyaltyCardDto.getCustomerId()).build())
                    .build();
        }
    }

    @Override
    public Page<LoyaltyCardDto> pageLoyaltyCardToPageLoyaltyCardDto(Page<LoyaltyCard> page) {
        if (page == null) {
            return null;
        } else {
            return page.map(this::LoyaltyCardToLoyaltyCardDto);
        }
    }
}
