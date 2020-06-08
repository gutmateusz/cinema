package pl.gut.mateusz.controller;

import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.dao.Price;
import pl.gut.mateusz.mapper.PriceMapper;
import pl.gut.mateusz.service.PriceService;

import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/prices")
public class PriceController {

    private final PriceService priceService;
    private final PriceMapper priceMapper;

    @GetMapping("/{movieId}")
    public Set<Price> getPrices(@PathVariable Long movieId, @RequestParam ForeignCurrency currency) throws NotFoundException {
        return priceService.getPrices(movieId, currency);
    }

   @DeleteMapping("/{movieId}")
    public void deletePrices(@PathVariable Long movieId){
        priceService.deletePrices(movieId);
   }
}
