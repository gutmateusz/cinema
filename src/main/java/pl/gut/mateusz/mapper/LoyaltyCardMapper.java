package pl.gut.mateusz.mapper;

import javassist.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.LoyaltyCard;
import pl.gut.mateusz.domain.dto.LoyaltyCardDto;

public interface LoyaltyCardMapper {

    LoyaltyCardDto pageLoyaltyCardToPageLoyaltyCardDto(LoyaltyCard loyaltyCard);

    LoyaltyCard loyaltyCardDtoToLoyaltyCard(LoyaltyCardDto loyaltyCardDto);

    Page<LoyaltyCardDto> pageLoyaltyCardToPageLoyaltyCardDto(Page<LoyaltyCard> page);
}
