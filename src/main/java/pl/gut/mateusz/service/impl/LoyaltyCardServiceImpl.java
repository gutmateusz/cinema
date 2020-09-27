package pl.gut.mateusz.service.impl;


import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dao.LoyaltyCard;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotFoundLoyaltyCardException;
import pl.gut.mateusz.exception.NotValidLoyaltyCardException;
import pl.gut.mateusz.repository.CustomerRepository;
import pl.gut.mateusz.repository.LoyaltyCardRepository;
import pl.gut.mateusz.service.LoyaltyCardService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static pl.gut.mateusz.service.impl.CustomerServiceImpl.CUSTOMER_DOES_NOT_EXIST_IN_DATABASE;

@Service
@RequiredArgsConstructor
public class LoyaltyCardServiceImpl implements LoyaltyCardService {

    public static final String LOYALTY_CARD_DOES_NOT_EXIST_IN_DATABASE = "Loyalty card does not exist in database";
    private final LoyaltyCardRepository loyaltyCardRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    @Override
    public LoyaltyCard save(LoyaltyCard loyaltyCard) throws NotFoundCustomerException, NotValidLoyaltyCardException {
        LoyaltyCard loyaltyCardToSave = getLoyaltyCardToReturn(loyaltyCard);
        Customer customer = getCustomerFromDB(loyaltyCard.getCustomer().getId());
        loyaltyCardToSave.setCustomer(customer);

        return loyaltyCardRepository.save(loyaltyCardToSave);
    }

    @Override
    public LoyaltyCard getById(Long id) throws NotFoundLoyaltyCardException {
        Optional<LoyaltyCard> optionalLoyaltyCard = loyaltyCardRepository.findByIdAndDeleted(id, false);

        return optionalLoyaltyCard
                .orElseThrow(() -> new NotFoundLoyaltyCardException(LOYALTY_CARD_DOES_NOT_EXIST_IN_DATABASE));
    }

    @Override
    public LoyaltyCard extend(Long id) throws NotFoundLoyaltyCardException {
        LoyaltyCard loyaltyCard = getById(id);
        loyaltyCard.setExpirationDate(loyaltyCard.getExpirationDate().plusYears(1));

        return loyaltyCardRepository.save(loyaltyCard);
    }

    @Override
    public void deleteById(Long id) throws NotFoundLoyaltyCardException {
        LoyaltyCard loyaltyCard = getById(id);
        loyaltyCard.setDeleted(true);

        loyaltyCardRepository.save(loyaltyCard);
    }

    @Override
    public Page<LoyaltyCard> getPageByCustomerId(Long customerId, Pageable pageable) {
        return loyaltyCardRepository.findByCustomer_Id(customerId, pageable);
    }

    private Customer getCustomerFromDB(Long customerId) throws NotFoundCustomerException {
        Optional<Customer> optionalCustomer = customerRepository.findByIdAndDeleted(customerId, false);

        return optionalCustomer
                .orElseThrow(() -> new NotFoundCustomerException(CUSTOMER_DOES_NOT_EXIST_IN_DATABASE));
    }

    private LoyaltyCard getLoyaltyCardToReturn(LoyaltyCard loyaltyCard) throws NotValidLoyaltyCardException {
        LoyaltyCard loyaltyCardToReturn;

        Optional<LoyaltyCard> optionalLoyaltyCard = loyaltyCardRepository
                .findByCustomer_IdAndDeleted(loyaltyCard.getCustomer().getId(), false);

        if (optionalLoyaltyCard.isPresent()) {
            throw new NotValidLoyaltyCardException("Customer already has an active loyalty card");
        } else {
            loyaltyCardToReturn = grantBasicProperties(loyaltyCard);
        }
        return loyaltyCardToReturn;
    }

    private LoyaltyCard grantBasicProperties(LoyaltyCard loyaltyCard) {
        loyaltyCard.setExpirationDate(LocalDate.now().plusYears(1));
        loyaltyCard.setDiscount(new BigDecimal("0.02"));

        return loyaltyCard;
    }
}
