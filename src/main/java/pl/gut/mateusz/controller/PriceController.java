package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.dto.PriceDto;
import pl.gut.mateusz.exception.NotFoundRepertoireException;
import pl.gut.mateusz.exception.PriceNotFoundException;
import pl.gut.mateusz.mapper.PriceMapper;
import pl.gut.mateusz.service.PriceService;

import javax.validation.Valid;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/prices")
public class PriceController {

    private final PriceService priceService;
    private final PriceMapper priceMapper;

    @PostMapping
    public PriceDto savePrice(@RequestBody @Valid PriceDto priceDto){
        return priceMapper.priceToPriceDto(priceService.savePrice(priceMapper.priceDtoToPrice(priceDto)));
    }

    @GetMapping
    public Set<PriceDto> getPrices(@RequestParam ForeignCurrency currency, @RequestParam Long repertoireId) throws NotFoundRepertoireException, PriceNotFoundException {
        return priceMapper.setPriceToSetPriceDto(priceService.getPrices(currency, repertoireId));
    }

    @DeleteMapping("/{id}")
    public void deletePrice(@PathVariable Long id) {
        priceService.deletePrice(id);
    }
}
