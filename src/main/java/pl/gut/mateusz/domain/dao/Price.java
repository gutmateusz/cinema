package pl.gut.mateusz.domain.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.enums.PriceType;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
public class Price extends BaseEntity {
    private BigDecimal pricePln;

    private BigDecimal priceValue;

    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "price")
    private Set<Ticket> tickets;

    @Enumerated(EnumType.STRING)
    private PriceType type;

    @Enumerated(EnumType.STRING)
    private ForeignCurrency currency;

    @ManyToOne
    private Repertoire repertoire;
}
