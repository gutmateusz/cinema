package pl.gut.mateusz.mapper;

import org.springframework.data.domain.Page;
import pl.gut.mateusz.domain.dao.LoyaltyCard;
import pl.gut.mateusz.domain.dto.LoyaltyCardDto;

public interface LoyaltyCardMapper {

    LoyaltyCardDto loyaltyCardToLoyaltyCardDto(LoyaltyCard loyaltyCard);

    LoyaltyCard loyaltyCardDtoToLoyaltyCard(LoyaltyCardDto loyaltyCardDto);

    Page<LoyaltyCardDto> pageLoyaltyCardToPageLoyaltyCardDto(Page<LoyaltyCard> page);
}
