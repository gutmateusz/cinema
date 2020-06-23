package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.dao.*;
import pl.gut.mateusz.domain.enums.PriceType;
import pl.gut.mateusz.exception.NotFoundPriceException;
import pl.gut.mateusz.exception.NotFoundRepertoireException;
import pl.gut.mateusz.exception.PriceNotFoundException;
import pl.gut.mateusz.repository.*;
import pl.gut.mateusz.service.CurrencyService;
import pl.gut.mateusz.service.PriceService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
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
    public Price savePrice(Price price) {
        return priceRepository.save(price);
    }

    @Override
    public Set<Price> getPrices(ForeignCurrency currency, Long repertoireId) throws PriceNotFoundException, NotFoundRepertoireException {
        Repertoire repertoire = getRepertoire(repertoireId);
        Optional<Movie> optionalMovie = movieRepository.findByIdAndDeleted(repertoire.getMovie().getId(), false);
        Set<Price> prices;

        if (optionalMovie.isPresent()) {
            prices = Arrays.stream(PriceType.values())
                    .map(type -> new Price(countPLNPrice(optionalMovie.get().getPrice(), type.getDiscount()), countPrice(optionalMovie.get()
                            .getPrice(), currency, type.getDiscount()), null, type, currency))
                    .map(this::getLoyaltyCardDiscount)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
        } else {
            throw new PriceNotFoundException("Repertoire does not exists in database");
        }
        return prices;
    }

    @Override
    public void deletePrice(Long id) throws NotFoundPriceException {
        Optional<Price> optionalPrice = priceRepository.findByIdAndDeleted(id, false);

        optionalPrice
                .map(price -> {
                    price.setDeleted(true);
                    return priceRepository.save(price);
                }).orElseThrow(() -> new NotFoundPriceException("Price does not exists in database"));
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

    private Repertoire getRepertoire(Long repertoireId) throws NotFoundRepertoireException {
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(repertoireId, false);

        return optionalRepertoire
                .orElseThrow(() -> new NotFoundRepertoireException("Repertoire does not exist in database"));
    }
}
