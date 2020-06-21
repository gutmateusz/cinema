package pl.gut.mateusz.scheduler;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.LoyaltyCard;
import pl.gut.mateusz.repository.LoyaltyCardRepository;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class LoyaltyCardScheduler {

    private final LoyaltyCardRepository loyaltyCardRepository;

    @Scheduled(cron = "0 0 0 * * *")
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
