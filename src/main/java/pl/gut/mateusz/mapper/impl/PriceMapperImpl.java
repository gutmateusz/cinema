package pl.gut.mateusz.mapper.impl;

import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Price;
import pl.gut.mateusz.domain.dto.PriceDto;
import pl.gut.mateusz.mapper.PriceMapper;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class PriceMapperImpl implements PriceMapper {

    @Override
    public PriceDto priceToPriceDto(Price price) {
        return price ==  null ? null :PriceDto.builder()
                .id(price.getId())
                .type(price.getType())
                .price(price.getPriceValue())
                .currency(price.getCurrency())
                .build();
    }

    @Override
    public Price priceDtoToPrice(PriceDto priceDto) {
        return priceDto ==  null ? null : Price.builder()
                .id(priceDto.getId())
                .type(priceDto.getType())
                .priceValue(priceDto.getPrice())
                .currency(priceDto.getCurrency())
                .build();
    }

    @Override
    public Set<PriceDto> setPriceToSetPriceDto(Set<Price> prices) {
        return prices ==  null ? null : prices
                .stream()
                .map(this::priceToPriceDto)
                .collect(Collectors.toSet());
    }

    @Override
    public Set<Price> setPricesDtoToSetPrice(Set<PriceDto> prices) {
        return prices == null ? null: prices
                .stream()
                .map(this::priceDtoToPrice)
                .collect(Collectors.toSet());
    }
}
