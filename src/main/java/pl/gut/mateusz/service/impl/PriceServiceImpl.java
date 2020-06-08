package pl.gut.mateusz.service.impl;

import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dao.LoyaltyCard;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.dao.Price;
import pl.gut.mateusz.domain.enums.PriceType;
import pl.gut.mateusz.repository.CustomerRepository;
import pl.gut.mateusz.repository.LoyaltyCardRepository;
import pl.gut.mateusz.repository.MovieRepository;
import pl.gut.mateusz.repository.PriceRepository;
import pl.gut.mateusz.service.CurrencyService;
import pl.gut.mateusz.service.PriceService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PriceServiceImpl implements PriceService {

    private final PriceRepository priceRepository;
    private final CustomerRepository customerRepository;
    private final LoyaltyCardRepository loyaltyCardRepository;
    private final CurrencyService currencyService;
    private final MovieRepository movieRepository;

    @Override
    public Set<Price> getPrices(Long movieId, ForeignCurrency currency) throws NotFoundException {
        Optional<Movie> optionalMovie = movieRepository.findByIdAndDeleted(movieId, false);
        Set<Price> prices;

        if (optionalMovie.isPresent()) {
            prices = Arrays.stream(PriceType.values())
                    .map(type -> new Price(priceCounter(optionalMovie.get()
                            .getRegularPrice(), currency, type.getDiscount()), null, type, currency, null))
                    .map(this::getLoyaltyCardDiscount)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
        } else {
            throw new NotFoundException("Can not find prices for movie with id " + movieId);
        }
        return prices;
    }

    private Price getLoyaltyCardDiscount(Price price) {
        if (PriceType.LOYALTY_CARD_DISCOUNT.equals(price.getType())) {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            Optional<Customer> optionalCustomer = customerRepository.findByEmailAndDeleted(email, false);

            if (optionalCustomer.isPresent()) {
                Customer customer = optionalCustomer.get();
                Optional<LoyaltyCard> loyaltyCardOptional = loyaltyCardRepository.findByIdAndDeleted(customer.getId(), false);

                if (loyaltyCardOptional.isPresent()) {
                    LoyaltyCard loyaltyCard = loyaltyCardOptional.get();
                    price.setPriceValue(priceCounter(price.getPriceValue(), price.getCurrency(), loyaltyCard.getDiscount()));
                }
            } else {
                price = null;
            }
        }
        return price;
    }

    private BigDecimal priceCounter(BigDecimal regularValue, ForeignCurrency currency, BigDecimal discount) {
        return (regularValue.divide(currencyService.getCurrency(currency).getValue(), 2, RoundingMode.DOWN))
                .multiply(BigDecimal.ONE.subtract(discount));
    }

    @Override
    public void deletePrices(Long movieId) {
        Set<Price> prices = priceRepository.findByRepertoire_Movie_IdAndDeleted(movieId, false);
        prices.forEach(price -> price.setDeleted(true));

        priceRepository.saveAll(prices);
    }
}
