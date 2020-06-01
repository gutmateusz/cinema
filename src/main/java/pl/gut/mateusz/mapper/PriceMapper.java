package pl.gut.mateusz.mapper;

import pl.gut.mateusz.domain.dao.Price;
import pl.gut.mateusz.domain.dto.PriceDto;

import java.util.Set;

public interface PriceMapper {

    PriceDto priceToPriceDto(Price price);

    Price priceDtoToPrice(PriceDto priceDto);

    Set<PriceDto> setPriceToSetPriceDto(Set<Price> prices);

    Set<Price> setPricesDtoToSetPrice(Set<PriceDto> prices);
}
