package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.dao.*;
import pl.gut.mateusz.domain.enums.PriceType;
import pl.gut.mateusz.exception.NotFoundRepertoireException;
import pl.gut.mateusz.repository.*;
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
    private final RepertoireRepository repertoireRepository;

    @Override
    public Set<Price> getPrices(ForeignCurrency currency, Long repertoireId) {
        Repertoire repertoire = getRepertoire(repertoireId);
        Optional<Movie> optionalMovie = movieRepository.findByIdAndDeleted(repertoire.getMovie().getId(), false);
        Set<Price> prices;

        if (optionalMovie.isPresent()) {
            prices = Arrays.stream(PriceType.values())
                    .map(type -> {
                        return new Price(countPLNPrice(optionalMovie.get().getRegularPrice(), type.getDiscount()), countPrice(optionalMovie.get()
                                .getRegularPrice(), currency, type.getDiscount()), null, type, currency, repertoire);
                    })
                    .map(this::getLoyaltyCardDiscount)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
        } else {
            throw new NotFoundRepertoireException("Can not find prices for repertoire with id " + repertoireId);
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
                    price.setPriceValue(countPrice(price.getPriceValue(), price.getCurrency(), loyaltyCard.getDiscount()));
                }
            } else {
                price = null;
            }
        }
        return price;
    }

    private BigDecimal countPrice(BigDecimal regularValue, ForeignCurrency currency, BigDecimal discount) {
        return (regularValue.divide(currencyService.getCurrency(currency).getValue(), 2, RoundingMode.DOWN))
                .multiply(BigDecimal.ONE.subtract(discount));
    }

    private BigDecimal countPLNPrice(BigDecimal regularPrice, BigDecimal discount) {
        return regularPrice.multiply(BigDecimal.ONE.subtract(discount));
    }

    private Repertoire getRepertoire(Long repertoireId) {
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(repertoireId, false);

        return optionalRepertoire
                .orElseThrow(() -> new NotFoundRepertoireException("Repertoire does not exist in data base"));
    }

    @Override
    public void deletePrices(Long movieId) {
        Set<Price> prices = priceRepository.findByRepertoire_Movie_IdAndDeleted(movieId, false);
        prices.forEach(price -> price.setDeleted(true));

        priceRepository.saveAll(prices);
    }
}
