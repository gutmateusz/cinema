package pl.gut.mateusz.service;

import javassist.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.LoyaltyCard;

public interface LoyaltyCardService {

    LoyaltyCard save(LoyaltyCard loyaltyCard) throws NotFoundException;

    LoyaltyCard extend(LoyaltyCard loyaltyCard) throws NotFoundException;

    LoyaltyCard getById(Long id);

    void deleteById(Long id);

    Page<LoyaltyCard> getPageByCustomerId(Long customerId, Pageable pageable);

    void expireLoyaltyCards();
}
