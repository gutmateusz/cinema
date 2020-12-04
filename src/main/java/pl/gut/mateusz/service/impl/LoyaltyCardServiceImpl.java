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

    @Transactional(rollbackFor = {NotFoundCustomerException.class, NotValidLoyaltyCardException.class})
    @Override
    public LoyaltyCard add(Long customerId) throws NotFoundCustomerException, NotValidLoyaltyCardException {
        LoyaltyCard loyaltyCardToSave = getLoyaltyCardToReturn(customerId);
        Customer customer = getCustomerFromDB(customerId);
        loyaltyCardToSave.setCustomer(customer);

        return loyaltyCardRepository.save(loyaltyCardToSave);
    }

    @Override
    public LoyaltyCard getByCustomerId(Long customerId) throws NotFoundLoyaltyCardException {
        Optional<LoyaltyCard> optionalLoyaltyCard = loyaltyCardRepository
                .findByCustomer_IdAndDeleted(customerId, false);

        return optionalLoyaltyCard
                .orElseThrow(() -> new NotFoundLoyaltyCardException(LOYALTY_CARD_DOES_NOT_EXIST_IN_DATABASE));
    }

    @Override
    public boolean checkIfCustomerHasCard(Long customerId) {
        boolean hasCard;
        Optional<LoyaltyCard> optionalLoyaltyCard = loyaltyCardRepository
                .findByCustomer_IdAndDeleted(customerId, false);

        hasCard = optionalLoyaltyCard.isPresent();
        return hasCard;
    }

    @Override
    public LoyaltyCard update(Long cardId, LoyaltyCard loyaltyCard) throws NotFoundLoyaltyCardException {
        LoyaltyCard loyaltyCardDb = getById(cardId);

        loyaltyCardDb.setExpirationDate(loyaltyCard.getExpirationDate());
        loyaltyCardDb.setDiscount(loyaltyCard.getDiscount());

        return loyaltyCardRepository.save(loyaltyCardDb);
    }

    @Override
    public void deleteById(Long loyaltyCardId) throws NotFoundLoyaltyCardException {
        LoyaltyCard loyaltyCard = getById(loyaltyCardId);
        loyaltyCard.setDeleted(true);

        loyaltyCardRepository.save(loyaltyCard);
    }

    @Override
    public Page<LoyaltyCard> getPageByCustomerId(Long customerId, Pageable pageable) {
        return loyaltyCardRepository.findByCustomer_Id(customerId, pageable);
    }

    private LoyaltyCard getById(Long cardId) throws NotFoundLoyaltyCardException {
        Optional<LoyaltyCard> optionalLoyaltyCard = loyaltyCardRepository.findByIdAndDeleted(cardId, false);

        return optionalLoyaltyCard
                .orElseThrow(() -> new NotFoundLoyaltyCardException(LOYALTY_CARD_DOES_NOT_EXIST_IN_DATABASE));
    }

    private Customer getCustomerFromDB(Long customerId) throws NotFoundCustomerException {
        Optional<Customer> optionalCustomer = customerRepository.findByIdAndDeleted(customerId, false);

        return optionalCustomer
                .orElseThrow(() -> new NotFoundCustomerException(CUSTOMER_DOES_NOT_EXIST_IN_DATABASE));
    }

    private LoyaltyCard getLoyaltyCardToReturn(Long customerId) throws NotValidLoyaltyCardException {
        LoyaltyCard loyaltyCardToReturn;

        Optional<LoyaltyCard> optionalLoyaltyCard = loyaltyCardRepository
                .findByCustomer_IdAndDeleted(customerId, false);

        loyaltyCardToReturn = checkIfCustomerHasCard(optionalLoyaltyCard);
        return loyaltyCardToReturn;
    }

    private LoyaltyCard checkIfCustomerHasCard(Optional<LoyaltyCard> optionalLoyaltyCard) throws NotValidLoyaltyCardException {
        LoyaltyCard loyaltyCardToReturn;
        if (optionalLoyaltyCard.isPresent()) {
            throw new NotValidLoyaltyCardException("Customer already has an active loyalty card");
        } else {
            loyaltyCardToReturn = grantBasicProperties();
        }
        return loyaltyCardToReturn;
    }

    private LoyaltyCard grantBasicProperties() {
        LoyaltyCard loyaltyCard = new LoyaltyCard();
        loyaltyCard.setExpirationDate(LocalDate.now().plusYears(1));
        loyaltyCard.setDiscount(new BigDecimal("0.02"));

        return loyaltyCard;
    }
}
