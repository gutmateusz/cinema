package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.dao.Price;
import pl.gut.mateusz.domain.dto.PriceDto;
import pl.gut.mateusz.mapper.PriceMapper;
import pl.gut.mateusz.service.PriceService;

import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/prices")
public class PriceController {

    private final PriceService priceService;
    private final PriceMapper priceMapper;

    @GetMapping
    public Set<PriceDto> getPrices(@RequestParam ForeignCurrency currency, @RequestParam Long repertoireId) {
        return priceMapper.setPriceToSetPriceDto(priceService.getPrices(currency, repertoireId));
    }

    @DeleteMapping("/{movieId}")
    public void deletePrices(@PathVariable Long movieId) {
        priceService.deletePrices(movieId);
    }
}
