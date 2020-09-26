package pl.gut.mateusz.mapper.impl;

import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.dao.Price;
import pl.gut.mateusz.domain.dto.PriceDto;
import pl.gut.mateusz.mapper.PriceMapper;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class PriceMapperImpl implements PriceMapper {

    @Override
    public PriceDto priceToPriceDto(Price price) {
        if (price == null) {
            return null;
        } else {
            return PriceDto.builder()
                    .id(price.getId())
                    .pricePln(price.getPricePln().toString())
                    .type(price.getType())
                    .price(price.getPriceValue().toString())
                    .currency(price.getCurrency().toString())
                    .build();
        }
    }

    @Override
    public Price priceDtoToPrice(PriceDto priceDto) {
        if (priceDto == null) {
            return null;
        } else {
            return Price.builder()
                    .id(priceDto.getId())
                    .pricePln(new BigDecimal(priceDto.getPricePln()))
                    .type(priceDto.getType())
                    .priceValue(new BigDecimal(priceDto.getPrice()))
                    .currency(ForeignCurrency.valueOf(priceDto.getCurrency()))
                    .build();
        }
    }

    @Override
    public Set<PriceDto> setPriceToSetPriceDto(Set<Price> prices) {
        if (prices == null) {
            return new HashSet<>();
        } else {
            return prices
                    .stream()
                    .map(this::priceToPriceDto)
                    .collect(Collectors.toSet());
        }
    }

    @Override
    public Set<Price> setPricesDtoToSetPrice(Set<PriceDto> prices) {
        if (prices == null) {
            return new HashSet<>();
        } else {
            return prices
                    .stream()
                    .map(this::priceDtoToPrice)
                    .collect(Collectors.toSet());
        }
    }
}
