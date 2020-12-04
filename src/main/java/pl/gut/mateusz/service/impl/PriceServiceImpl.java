package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

    public static final String PRICE_DOES_NOT_EXIST_IN_DATABASE = "Price does not exist in database";
    private final PriceRepository priceRepository;
    private final CustomerRepository customerRepository;
    private final LoyaltyCardRepository loyaltyCardRepository;
    private final CurrencyService currencyService;
    private final MovieRepository movieRepository;
    private final RepertoireRepository repertoireRepository;

    @Override
    public Price add(Price price) {
        return checkPriceInDb(price);
    }

    @Override
    public Price getById(Long priceId) throws NotFoundPriceException {
        Optional<Price> optionalPrice = priceRepository.findByIdAndDeleted(priceId, false);

        return optionalPrice
                .orElseThrow(() -> new NotFoundPriceException(PRICE_DOES_NOT_EXIST_IN_DATABASE));
    }

    @Override
    public Price update(Price price) {
        return checkPriceInDb(price);
    }

    @Transactional(rollbackFor = {NotFoundRepertoireException.class, PriceNotFoundException.class})
    @Override
    public Set<Price> getByRepertoireId(ForeignCurrency currency, Long repertoireId) throws NotFoundRepertoireException, PriceNotFoundException {
        Repertoire repertoire = getRepertoire(repertoireId);
        Optional<Movie> optionalMovie = movieRepository.findByIdAndDeleted(repertoire.getMovie().getId(), false);
        Set<Price> prices;

        if (optionalMovie.isPresent()) {
            prices = createContentForPriceReturn(currency, optionalMovie);
        } else {
            throw new PriceNotFoundException("Prices for given repertoire does not exist");
        }

        return getSavedAndCheckedPrices(prices);
    }

    @Override
    public void delete(Long id) throws NotFoundPriceException {
        Price price = getPrice(id);
        price.setDeleted(true);

        priceRepository.save(price);
    }

    private Set<Price> createContentForPriceReturn(ForeignCurrency currency, Optional<Movie> optionalMovie) {
        Set<Price> prices;
        prices = Arrays.stream(PriceType.values())
                .map(type -> new Price(countBasicValue(optionalMovie.get().getPrice(), type.getDiscount()),
                        countPrice(optionalMovie.get().getPrice(),
                                currency, type.getDiscount()), null, type, currency))
                .map(this::getLoyaltyCardDiscount)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        return prices;
    }

    private Price getLoyaltyCardDiscount(Price price) {
        if (PriceType.LOYALTY_CARD_DISCOUNT.equals(price.getType())) {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            Optional<Customer> optionalCustomer = customerRepository.findByEmailAndDeleted(email, false);

            if (optionalCustomer.isPresent()) {
                Customer customer = optionalCustomer.get();
                Optional<LoyaltyCard> loyaltyCardOptional = loyaltyCardRepository.findByCustomer_IdAndDeleted(customer.getId(), false);

                if (loyaltyCardOptional.isPresent()) {
                    LoyaltyCard loyaltyCard = loyaltyCardOptional.get();
                    price.setPriceValue(countBasicValue(price.getPriceValue(), loyaltyCard.getDiscount()));
                    price.setPricePln(countBasicValue(price.getPricePln(), loyaltyCard.getDiscount()));
                } else {
                    price = null;
                }
            } else {
                price = null;
            }
        }
        return price;
    }

    private BigDecimal countPrice(BigDecimal regularValue, ForeignCurrency currency, BigDecimal discount) {
        return (regularValue.divide(currencyService.getCurrency(currency).getValue(), 0, RoundingMode.HALF_UP))
                .multiply(BigDecimal.ONE.subtract(discount));
    }

    private BigDecimal countBasicValue(BigDecimal regularPrice, BigDecimal discount) {
        return regularPrice.multiply(BigDecimal.ONE.subtract(discount)).setScale(0, RoundingMode.HALF_UP);
    }

    private Repertoire getRepertoire(Long repertoireId) throws NotFoundRepertoireException {
        Optional<Repertoire> optionalRepertoire = repertoireRepository.findByIdAndDeleted(repertoireId, false);

        return optionalRepertoire
                .orElseThrow(() -> new NotFoundRepertoireException(PRICE_DOES_NOT_EXIST_IN_DATABASE));
    }

    private Price getPrice(Long id) throws NotFoundPriceException {
        Optional<Price> optionalPrice = priceRepository.findByIdAndDeleted(id, false);

        return optionalPrice
                .orElseThrow(() -> new NotFoundPriceException(PRICE_DOES_NOT_EXIST_IN_DATABASE));
    }

    private Price checkPriceInDb(Price price) {
        Price priceReturn;
        Optional<Price> optionalPrice = priceRepository
                .findByPricePlnAndPriceValueAndTypeAndCurrency(price.getPricePln(), price.getPriceValue(),
                        price.getType(), price.getCurrency());

        if (optionalPrice.isPresent()) {
            priceReturn = optionalPrice.get();
            checkIfDeleted(priceReturn);
        } else {
            priceReturn = price;
        }

        return priceRepository.save(priceReturn);
    }

    private Set<Price> getSavedAndCheckedPrices(Set<Price> prices) {
        for (Price price : prices) {
            Price checkedPrice = checkPriceInDb(price);
            price.setId(checkedPrice.getId());
        }
        return prices;
    }

    private void checkIfDeleted(Price priceReturn) {
        if (priceReturn.isDeleted()) {
            priceReturn.setDeleted(false);
        }
    }
}
