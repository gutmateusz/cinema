package pl.gut.mateusz.service.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.dao.*;
import pl.gut.mateusz.domain.dto.CurrencyDto;
import pl.gut.mateusz.domain.enums.PriceType;
import pl.gut.mateusz.exception.NotFoundPriceException;
import pl.gut.mateusz.exception.NotFoundRepertoireException;
import pl.gut.mateusz.exception.PriceNotFoundException;
import pl.gut.mateusz.repository.*;
import pl.gut.mateusz.service.CurrencyService;
import pl.gut.mateusz.service.impl.PriceServiceImpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PriceTest {

    @Mock
    private PriceRepository priceRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private LoyaltyCardRepository loyaltyCardRepository;

    @Mock
    private CurrencyService currencyService;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RepertoireRepository repertoireRepository;

    @InjectMocks
    private PriceServiceImpl priceService;


    @Test
    @DisplayName("check if price has been added and if it has correct id")
    void test1A() {
        // GIVEN
        var price = getPrice();

        // WHEN
        when(priceRepository.findByPricePlnAndPriceValueAndTypeAndCurrency(
                price.getPricePln(), price.getPriceValue(), price.getType(), price.getCurrency()
        )).thenReturn(Optional.empty());

        boolean[] executed = new boolean[]{false};
        doAnswer(invocation -> {
            Price priceArg = invocation.getArgument(0);
            priceArg.setId(1L);
            executed[0] = true;
            return priceArg;
        }).when(priceRepository).save(any());

        Price savedPrice = priceService.add(price);

        // THEN
        Assertions.assertTrue(executed[0], "price has not been added");
        Assertions.assertEquals(1L, savedPrice.getId());
    }

    @Test
    @DisplayName("should check if added price is not deleted")
    void test1B() {
        // GIVEN
        var price = getPrice();
        var priceDb = getPriceDb();

        // WHEN
        when(priceRepository.findByPricePlnAndPriceValueAndTypeAndCurrency(
                price.getPricePln(), price.getPriceValue(), price.getType(), price.getCurrency()
        )).thenReturn(Optional.of(priceDb));

        boolean[] executed = new boolean[]{false};
        doAnswer(invocation -> {
            Price priceArg = invocation.getArgument(0);
            priceArg.setId(1L);
            priceArg.setDeleted(false);
            executed[0] = true;
            return priceArg;
        }).when(priceRepository).save(any());

        Price priceArg = priceService.add(price);

        // THEN
        Assertions.assertFalse(priceArg.isDeleted());
    }


    @Test
    @DisplayName("should throw exception if price does not exist")
    void test2A() {
        // GIVEN
        var priceId = 1L;

        // WHEN
        when(priceRepository.findByIdAndDeleted(eq(priceId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> priceService.getById(priceId))
                .isInstanceOf(NotFoundPriceException.class);
    }

    @Test
    @DisplayName("should check if method returns price with correct id")
    void test2B() {
        // GIVEN
        var priceId = 1L;
        var priceDb = getPriceDb();

        // WHEN
        when(priceRepository.findByIdAndDeleted(eq(priceId), eq(false)))
                .thenReturn(Optional.of(priceDb));

        Price price;
        try {
            price = priceService.getById(priceId);
        } catch (NotFoundPriceException e) {
            Assertions.fail("Unexpected error", e);
            return;
        }

        // THEN
        Assertions.assertEquals(1L, price.getId());
    }

    @Test
    @DisplayName("should check if updated price has correct id")
    void test3A() {
        // GIVEN
        var price = getPrice();
        var priceDb = getPriceDb();
        priceDb.setDeleted(true);

        // WHEN
        when(priceRepository.findByPricePlnAndPriceValueAndTypeAndCurrency(
                price.getPricePln(), price.getPriceValue(), price.getType(), price.getCurrency()
        )).thenReturn(Optional.empty());

        boolean[] executed = new boolean[]{false};
        doAnswer(invocation -> {
            Price priceArg = invocation.getArgument(0);
            priceArg.setId(1L);
            executed[0] = true;
            return priceArg;
        }).when(priceRepository).save(any());

        Price priceRet = priceService.update(price);

        // THEN
        Assertions.assertEquals(1, priceRet.getId());
    }

    @Test
    @DisplayName("should price has been deleted and save method has been invoked only once")
    void test4A() {
        // GIVEN
        var priceId = 1L;
        var priceDb = getPriceDb();

        // WHEN
        when(priceRepository.findByIdAndDeleted(eq(priceId), eq(false))
        ).thenReturn(Optional.of(priceDb));

        try {
            priceService.delete(priceId);
        } catch (NotFoundPriceException e) {
            Assertions.fail("Unexpected error", e);
            return;
        }

        // THEN
        Mockito.verify(priceRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("should throw exception if repertoire for price does not exist")
    void test5A() {
        // GIVEN
        var repertoireId = 1L;
        var currency = ForeignCurrency.PL;

        // WHEN
        when(repertoireRepository.findByIdAndDeleted(eq(repertoireId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> priceService.getByRepertoireId(currency, repertoireId))
                .isInstanceOf(NotFoundRepertoireException.class);
    }

    @Test
    @DisplayName("should throw exception if movie for price does not exist")
    void test5B() {
        // GIVEN
        var repertoireId = 1L;
        var repertoire = getRepertoire();
        var movie = getMovie();
        movie.setId(2L);
        repertoire.setMovie(movie);
        var currency = ForeignCurrency.PL;

        // WHEN
        when(repertoireRepository.findByIdAndDeleted(eq(repertoireId), eq(false)))
                .thenReturn(Optional.of(repertoire));

        when(movieRepository.findByIdAndDeleted(eq(repertoire.getMovie().getId()), eq(false)))
                .thenReturn(Optional.empty());

        // WHEN
        assertThatThrownBy(() -> priceService.getByRepertoireId(currency, repertoireId))
                .isInstanceOf(PriceNotFoundException.class);
    }

    @Test
    @DisplayName("should returns correct set of prices")
    void test5C() {
        // GIVEN
        BigDecimal moviePrice = new BigDecimal("100");
        BigDecimal loyaltyCardDiscount = new BigDecimal("0.1");
        BigDecimal usdCourse = BigDecimal.TEN;
        var repertoireId = 1L;
        var repertoire = getRepertoire();
        var movieDb = getMovie();
        movieDb.setId(1L);
        movieDb.setPrice(moviePrice);
        repertoire.setMovie(movieDb);
        LoyaltyCard loyaltyCard = new LoyaltyCard();
        loyaltyCard.setId(1L);
        loyaltyCard.setDiscount(loyaltyCardDiscount);
        CurrencyDto currencyDto = new CurrencyDto();
        currencyDto.setValue(usdCourse);

        Customer customer = new Customer();
        customer.setId(1L);

        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        when(repertoireRepository.findByIdAndDeleted(eq(repertoireId), eq(false)))
                .thenReturn(Optional.of(repertoire));

        when(movieRepository.findByIdAndDeleted(eq(repertoire.getMovie().getId()), eq(false)))
                .thenReturn(Optional.of(movieDb));

        when(currencyService.getCurrency(any()))
                .thenReturn(currencyDto);

        when(customerRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(customer));

        when(loyaltyCardRepository.findByCustomer_IdAndDeleted(eq(customer.getId()), eq(false)))
                .thenReturn(Optional.of(loyaltyCard));

        doAnswer(invocation -> invocation.getArgument(0))
                .when(priceRepository)
                .save(any());

        // WHEN
        Set<Price> prices;
        try {
            prices = priceService.getByRepertoireId(ForeignCurrency.USD, 1L);
        } catch (NotFoundRepertoireException | PriceNotFoundException e) {
            Assertions.fail("Unexpected error", e);
            return;
        }

        // THEN
        Assertions.assertNotNull(prices, "Prices are null");
        Assertions.assertEquals(4, prices.size(), "It is expected to have 4 prices");

        for (Price price : prices) {
            Assertions.assertNotNull(price.getType(), "Price doesn't have type");
            Assertions.assertNotNull(price.getPricePln(), "Price doesn't have price pln: " + price.getType());
            Assertions.assertNotNull(price.getPriceValue(), "Price doesn't have price value: " + price.getType());

            BigDecimal discountConfig;
            if (price.getType() == PriceType.LOYALTY_CARD_DISCOUNT) {
                discountConfig = loyaltyCardDiscount;
            } else {
                discountConfig = price.getType().getDiscount();
            }

            BigDecimal discount = moviePrice.subtract(moviePrice.multiply(discountConfig)).setScale(0, RoundingMode.HALF_DOWN);
            Assertions.assertEquals(discount, price.getPricePln(), "Price pln does correspond to incorrect value for " + price.getType());

            BigDecimal discountInUsd = discount
                    .divide(usdCourse, 2, RoundingMode.HALF_DOWN);
            if (isIntegerValue(discountInUsd)) {
                discountInUsd = discountInUsd.setScale(0, RoundingMode.HALF_DOWN);
            }
            Assertions.assertEquals(discountInUsd, price.getPriceValue(), "Price value does correspond to incorrect value for " + price.getType());
        }
    }

    private boolean isIntegerValue(BigDecimal bd) {
        return bd.stripTrailingZeros().scale() <= 0;
    }

    private Price getPrice() {
        return Price.builder()
                .pricePln(new BigDecimal("10"))
                .priceValue(new BigDecimal("40"))
                .type(PriceType.NO_DISCOUNT)
                .currency(ForeignCurrency.USD)
                .build();
    }

    private Price getPriceDb() {
        return Price.builder()
                .id(1L)
                .pricePln(new BigDecimal("10"))
                .priceValue(new BigDecimal("40"))
                .type(PriceType.NO_DISCOUNT)
                .currency(ForeignCurrency.USD)
                .build();
    }

    private Repertoire getRepertoire() {
        return Repertoire.builder()
                .id(1L)
                .deleted(false)
                .build();
    }

    private Movie getMovie() {
        return Movie.builder()
                .id(1L)
                .title("mockedMovie")
                .deleted(false)
                .build();
    }
}
