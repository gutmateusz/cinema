package pl.gut.mateusz.service.impl;


import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dao.LoyaltyCard;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotFoundLoyaltyCardException;
import pl.gut.mateusz.repository.CustomerRepository;
import pl.gut.mateusz.repository.LoyaltyCardRepository;
import pl.gut.mateusz.service.LoyaltyCardService;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LoyaltyCardServiceImpl implements LoyaltyCardService {

    private final LoyaltyCardRepository loyaltyCardRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    @Override
    public LoyaltyCard save(LoyaltyCard loyaltyCard) throws NotFoundCustomerException, NotFoundLoyaltyCardException {
        Customer customer = getCustomerFromDB(loyaltyCard.getCustomer().getId());
        LoyaltyCard loyaltyCardToSave = getLoyaltyCardToReturn(loyaltyCard);
        getBasicCardData(loyaltyCardToSave);
        loyaltyCardToSave.setCustomer(customer);

        return loyaltyCardRepository.save(loyaltyCardToSave);
    }

    @Override
    public LoyaltyCard getById(Long id) throws NotFoundLoyaltyCardException {
        Optional<LoyaltyCard> optionalLoyaltyCard = loyaltyCardRepository.findByIdAndDeleted(id, false);

        return optionalLoyaltyCard
                .orElseThrow(() -> new NotFoundLoyaltyCardException("Loyalty card does not exist in database"));
    }

    @Override
    public LoyaltyCard extend(Long id) throws NotFoundLoyaltyCardException {
        LoyaltyCard loyaltyCard = getById(id);
        loyaltyCard.setExpirationDate(loyaltyCard.getExpirationDate().plusYears(1));

        return loyaltyCardRepository.save(loyaltyCard);
    }

    @Override
    public void deleteById(Long id) throws NotFoundLoyaltyCardException {
        Optional<LoyaltyCard> optionalLoyaltyCard = loyaltyCardRepository.findByIdAndDeleted(id, false);

        optionalLoyaltyCard.map(loyaltyCard -> {
            loyaltyCard.setDeleted(true);
            return loyaltyCardRepository.save(loyaltyCard);
        }).orElseThrow(() -> new NotFoundLoyaltyCardException("Loyalty card does not exists in database"));
    }

    @Override
    public Page<LoyaltyCard> getPageByCustomerId(Long customerId, Pageable pageable) {
        return loyaltyCardRepository.findByCustomer_Id(customerId, pageable);
    }

    private Customer getCustomerFromDB(Long customerId) throws NotFoundCustomerException {
        Optional<Customer> optionalCustomer = customerRepository.findByIdAndDeleted(customerId, false);

        return optionalCustomer
                .orElseThrow(() -> new NotFoundCustomerException("Customer does not exist in database"));
    }

    private LoyaltyCard getLoyaltyCardToReturn(LoyaltyCard loyaltyCard) throws NotFoundLoyaltyCardException {
        LoyaltyCard loyaltyCardToReturn = new LoyaltyCard();
        if (loyaltyCard.getCustomer().getId() != null) {
            checkLoyaltyCardInDB(loyaltyCard.getCustomer().getId());
        } else {
            loyaltyCardToReturn = loyaltyCard;
        }
        return loyaltyCardToReturn;
    }

    private void checkLoyaltyCardInDB(Long id) throws NotFoundLoyaltyCardException {
        Optional<LoyaltyCard> optionalLoyaltyCard = loyaltyCardRepository
                .findByCustomer_IdAndDeleted(id, false);

        if (optionalLoyaltyCard.isPresent()) {
            throw new NotFoundLoyaltyCardException("Customer has already loyalty card");
        }
    }

    private void getBasicCardData(LoyaltyCard loyaltyCard) {
        loyaltyCard.setExpirationDate(LocalDate.now().plusYears(1));
        loyaltyCard.setDiscount(new BigDecimal("0.02"));
    }

    private Customer getCustomer() throws NotFoundCustomerException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> optionalCustomer = customerRepository.findByEmailAndDeleted(email, false);

        return optionalCustomer
                .orElseThrow(() -> new NotFoundCustomerException("Customer does not exist in data base"));
    }
}
