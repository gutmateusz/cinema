package pl.gut.mateusz.service.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dao.LoyaltyCard;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotFoundLoyaltyCardException;
import pl.gut.mateusz.exception.NotValidLoyaltyCardException;
import pl.gut.mateusz.repository.CustomerRepository;
import pl.gut.mateusz.repository.LoyaltyCardRepository;
import pl.gut.mateusz.service.impl.LoyaltyCardServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoyaltyCardTest {

    @Mock
    private LoyaltyCardRepository loyaltyCardRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private LoyaltyCardServiceImpl loyaltyCardService;


    @Test
    @DisplayName("should throw exception if customer has already loyalty card ")
    void test1A() {
        // GIVEN
        var customerId = 1L;

        // WHEN
        when(loyaltyCardRepository.findByCustomer_IdAndDeleted(eq(customerId), eq(false)))
                .thenReturn(Optional.of(getLoyaltyCardDb()));

        // THEN
        assertThatThrownBy(() -> loyaltyCardService.add(customerId))
                .isInstanceOf(NotValidLoyaltyCardException.class);
    }

    @Test
    @DisplayName("should add loyalty card for customer and check if method has been invoked only once")
    void test1B() {
        // GIVEN
        var customerId = 1L;
        var customer = getCustomer();

        // WHEN
        when(loyaltyCardRepository.findByCustomer_IdAndDeleted(eq(customerId), eq(false)))
                .thenReturn(Optional.empty());

        when(customerRepository.findByIdAndDeleted(eq(customerId), eq(false)))
                .thenReturn(Optional.of(customer));

        try {
            loyaltyCardService.add(customerId);
        } catch (NotFoundCustomerException | NotValidLoyaltyCardException e) {
            Assertions.fail("Unexpected error", e);
            return;
        }

        // THEN
        Mockito.verify(loyaltyCardRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("should throw exception if loyalty card does not exist")
    void test2A() {
        // GIVEN
        var customerId = 1L;

        // WHEN
        when(loyaltyCardRepository.findByCustomer_IdAndDeleted(eq(customerId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> loyaltyCardService.getByCustomerId(customerId))
                .isInstanceOf(NotFoundLoyaltyCardException.class);
    }

    @Test
    @DisplayName("should return loyalty card with correct id")
    void test2B() {
        // GIVEN
        var customerId = 1L;
        var loyaltyCard = getLoyaltyCardDb();

        // WHEN
        when(loyaltyCardRepository.findByCustomer_IdAndDeleted(eq(customerId), eq(false)))
                .thenReturn(Optional.of(loyaltyCard));

        // THEN
        LoyaltyCard lCard;
        try {
            lCard = loyaltyCardService.getByCustomerId(customerId);
        } catch (NotFoundLoyaltyCardException e) {
            Assertions.fail("Unexpected error", e);
            return;
        }

        Assertions.assertEquals(1L, lCard.getId());
    }

    @Test
    @DisplayName("should update loyalty card and invoke method save method")
    void test3A() {
        // GIVEN
        var cardId = 1L;
        var loyaltyCardDb = getLoyaltyCardDb();
        var loyaltyCard = getLoyaltyCard();
        loyaltyCard.setExpirationDate(LocalDate.now().plusMonths(3));

        // WHEN
        when(loyaltyCardRepository.findByIdAndDeleted(eq(cardId), eq(false)))
                .thenReturn(Optional.of(loyaltyCardDb));

        try {
            loyaltyCardService.update(cardId, loyaltyCard);
        } catch (NotFoundLoyaltyCardException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Mockito.verify(loyaltyCardRepository).save(any());
    }

    @Test
    @DisplayName("should delete loyalty card and check if status of card is deleted")
    void test4A() {
        // GIVEN
        var cardId = 1L;
        var loyaltyCard = getLoyaltyCard();

        // WHEN
        when(loyaltyCardRepository.findByIdAndDeleted(eq(cardId), eq(false)))
                .thenReturn(Optional.of(loyaltyCard));

        try {
            loyaltyCardService.deleteById(cardId);
        } catch (NotFoundLoyaltyCardException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Assertions.assertTrue(loyaltyCard.isDeleted(), "Can not delete LoyaltyCard");
    }

    @Test
    @DisplayName("should check if number of customer loyalty cards on page is correct")
    void test5A() {
        // GIVEN
        var customerId = 1L;
        Page<LoyaltyCard> foundPage = new PageImpl<>(LoyaltyCards());
        Pageable pageable = PageRequest.of(0, 10);

        // WHEN
        when(loyaltyCardRepository.findByCustomer_Id(eq(customerId), eq(pageable)))
                .thenReturn(foundPage);

        Page<LoyaltyCard> foundPageResult = loyaltyCardService.getPageByCustomerId(customerId, pageable);

        // THEN
        Assertions.assertEquals(2, foundPageResult.getSize());
    }

    @Test
    @DisplayName("check if number of loyalty cards is wrong")
    void test5B() {
        // GIVEN
        var customerId = 1L;
        Page<LoyaltyCard> foundPage = new PageImpl<>(LoyaltyCards());
        Pageable pageable = PageRequest.of(0, 10);

        // WHEN
        when(loyaltyCardRepository.findByCustomer_Id(eq(customerId), eq(pageable)))
                .thenReturn(foundPage);

        Page<LoyaltyCard> foundPageResult = loyaltyCardService.getPageByCustomerId(customerId, pageable);

        // THEN
        Assertions.assertNotEquals(20, foundPageResult.getSize());
    }

    private LoyaltyCard getLoyaltyCard() {
        return LoyaltyCard.builder()
                .expirationDate(LocalDate.now().plusYears(1))
                .discount(new BigDecimal("0.02"))
                .build();
    }

    private LoyaltyCard getLoyaltyCardDb() {
        return LoyaltyCard.builder()
                .id(1L)
                .expirationDate(LocalDate.now().plusYears(1))
                .discount(new BigDecimal("0.02"))
                .build();
    }

    private Customer getCustomer() {
        return Customer.builder()
                .id(1L)
                .build();
    }

    private List<LoyaltyCard> LoyaltyCards() {
        return List.of(
                LoyaltyCard.builder()
                        .id(1L)
                        .expirationDate(LocalDate.now().plusYears(1))
                        .discount(new BigDecimal("0.02"))
                        .build(),

                LoyaltyCard.builder()
                        .id(2L)
                        .expirationDate(LocalDate.now().plusYears(2))
                        .discount(new BigDecimal("0.03"))
                        .build());
    }
}
