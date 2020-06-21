package pl.gut.mateusz.service;

import javassist.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.LoyaltyCard;
import pl.gut.mateusz.exception.LoyaltyCardExistingException;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotFoundLoyaltyCardException;
import pl.gut.mateusz.exception.NotValidLoyaltyCardException;

public interface LoyaltyCardService {

    LoyaltyCard save(LoyaltyCard loyaltyCard) throws LoyaltyCardExistingException, NotFoundCustomerException;

    LoyaltyCard extend(LoyaltyCard loyaltyCard) throws NotValidLoyaltyCardException;

    LoyaltyCard getById(Long id) throws NotFoundLoyaltyCardException;

    void deleteById(Long id);

    Page<LoyaltyCard> getPageByCustomerId(Long customerId, Pageable pageable);
}
