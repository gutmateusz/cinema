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
import pl.gut.mateusz.exception.NotValidLoyaltyCardException;
import pl.gut.mateusz.repository.CustomerRepository;
import pl.gut.mateusz.repository.LoyaltyCardRepository;
import pl.gut.mateusz.service.LoyaltyCardService;


import javax.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoyaltyCardServiceImpl implements LoyaltyCardService {

    private final LoyaltyCardRepository loyaltyCardRepository;
    private final CustomerRepository customerRepository;

    @Override
    public LoyaltyCard save(LoyaltyCard loyaltyCard) throws NotFoundException {
        Optional<LoyaltyCard> optionalLoyaltyCard = loyaltyCardRepository
                .findByCustomer_IdAndDeleted(loyaltyCard.getCustomer().getId(), false);

        if (optionalLoyaltyCard.isPresent()) {
            throw new NotValidLoyaltyCardException("Given customer has already existing loyalty card");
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

    private Customer getCustomer() throws NotFoundException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> optionalCustomer = customerRepository.findByEmailAndDeleted(email, false);

        return optionalCustomer
                .orElseThrow(() -> new NotFoundException("Customer does not exist in data base"));
    }

    @Override
    public LoyaltyCard extend(LoyaltyCard loyaltyCard) {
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
                .orElseThrow(() -> new EntityNotFoundException("Can not extend given loyalty card"));
    }

    @Override
    public LoyaltyCard getById(Long id) {
        Optional<LoyaltyCard> optionalLoyaltyCard = loyaltyCardRepository.findByIdAndDeleted(id, false);

        return optionalLoyaltyCard
                .orElseThrow(() -> new EntityNotFoundException("Loyalty card with id " + id + " does not exist in database"));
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

    @Scheduled(cron = "0 0 0 * * *")
    @Override
    public void expireLoyaltyCards() {
        List<LoyaltyCard> loyaltyCards = loyaltyCardRepository
                .findByExpirationDateBeforeAndDeleted(LocalDate.now(), false);

        loyaltyCards
                .forEach(loyaltyCard -> {
                    loyaltyCard.setDeleted(true);
                    loyaltyCardRepository.save(loyaltyCard);
                });
    }
}
