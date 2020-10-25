package pl.gut.mateusz.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.LoyaltyCard;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotFoundLoyaltyCardException;
import pl.gut.mateusz.exception.NotValidLoyaltyCardException;

public interface LoyaltyCardService {
    LoyaltyCard save(Long customerId) throws NotFoundCustomerException, NotValidLoyaltyCardException;

    LoyaltyCard getById(Long loyaltyCardId) throws NotFoundLoyaltyCardException;

    LoyaltyCard update(Long cardId, LoyaltyCard loyaltyCard) throws NotFoundLoyaltyCardException;

    void deleteById(Long loyaltyCardId) throws NotFoundLoyaltyCardException;

    Page<LoyaltyCard> getPageByCustomerId(Long customerId, Pageable pageable);
}
