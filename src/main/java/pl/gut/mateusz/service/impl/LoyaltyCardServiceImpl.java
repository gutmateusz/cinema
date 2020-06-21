package pl.gut.mateusz.service.impl;

import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dao.LoyaltyCard;
import pl.gut.mateusz.exception.LoyaltyCardExistingException;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotFoundLoyaltyCardException;
import pl.gut.mateusz.exception.NotValidLoyaltyCardException;
import pl.gut.mateusz.repository.CustomerRepository;
import pl.gut.mateusz.repository.LoyaltyCardRepository;
import pl.gut.mateusz.service.LoyaltyCardService;


import javax.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
@Slf4j
@Service
@RequiredArgsConstructor
public class LoyaltyCardServiceImpl implements LoyaltyCardService {

    private final LoyaltyCardRepository loyaltyCardRepository;
    private final CustomerRepository customerRepository;

    @Override //todo: czy mozna lepiej obsluzyc jesli user ma juz karte
    public LoyaltyCard save(LoyaltyCard loyaltyCard) throws LoyaltyCardExistingException, NotFoundCustomerException {
        Optional<LoyaltyCard> optionalLoyaltyCard = loyaltyCardRepository
                .findByCustomer_IdAndDeleted(loyaltyCard.getCustomer().getId(), false);

        if (optionalLoyaltyCard.isPresent()) {
            throw new LoyaltyCardExistingException("Given customer has already existing loyalty card");
        }

        getBasicCardData(loyaltyCard);
        Customer customer = getCustomer();
        loyaltyCard.setCustomer(customer);
        customer.setLoyaltyCard(loyaltyCard);


        return loyaltyCardRepository.save(loyaltyCard);
    }

    private LoyaltyCard getBasicCardData(LoyaltyCard loyaltyCard) {
        loyaltyCard.setExpirationDate(LocalDate.now().plusYears(1));
        loyaltyCard.setDiscount(new BigDecimal("0.02"));

        return loyaltyCard;
    }

    private Customer getCustomer() throws NotFoundCustomerException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> optionalCustomer = customerRepository.findByEmailAndDeleted(email, false);

        return optionalCustomer
                .orElseThrow(() -> new NotFoundCustomerException("Customer does not exist in data base"));
    }

    @Override
    public LoyaltyCard extend(LoyaltyCard loyaltyCard) throws NotValidLoyaltyCardException {
        Optional<LoyaltyCard> optionalLoyaltyCard = loyaltyCardRepository
                .findByCustomer_IdAndDeleted(loyaltyCard.getCustomer().getId(), false);

        return optionalLoyaltyCard
                .map(loyaltyCardDb -> {
                    loyaltyCard.setExpirationDate(loyaltyCardDb.getExpirationDate().plusYears(1));
                    loyaltyCard.setDiscount(loyaltyCardDb.getDiscount());
                    loyaltyCard.setCustomer(loyaltyCardDb.getCustomer());
                    loyaltyCard.setCreatedBy(loyaltyCardDb.getCreatedBy());
                    loyaltyCard.setCreatedDate(loyaltyCardDb.getCreatedDate());

                    return loyaltyCardRepository.save(loyaltyCard);
                })
                .orElseThrow(() -> new NotValidLoyaltyCardException("Can not extend given loyalty card"));
    }

    @Override
    public LoyaltyCard getById(Long id) throws NotFoundLoyaltyCardException {
        Optional<LoyaltyCard> optionalLoyaltyCard = loyaltyCardRepository.findByIdAndDeleted(id, false);

        return optionalLoyaltyCard
                .orElseThrow(() -> new NotFoundLoyaltyCardException("Loyalty card does not exist in database"));
    }

    @Override
    public void deleteById(Long id) {
        Optional<LoyaltyCard> optionalLoyaltyCard = loyaltyCardRepository.findByIdAndDeleted(id, false);

        optionalLoyaltyCard.ifPresent(loyaltyCard -> {
            loyaltyCard.setDeleted(true);
            loyaltyCardRepository.save(loyaltyCard);
        });
    }

    @Override
    public Page<LoyaltyCard> getPageByCustomerId(Long customerId, Pageable pageable) {
        return loyaltyCardRepository.findByCustomer_Id(customerId, pageable);
    }


}
