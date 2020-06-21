package pl.gut.mateusz.domain.dao;

import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.enums.PriceType;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@EntityListeners(AuditingEntityListener.class)
public class Price extends BaseEntity {
    private BigDecimal pricePln;

    private BigDecimal priceValue;

    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    @OneToMany(mappedBy = "price")
    private Set<Ticket> tickets = new HashSet<>();

    @Enumerated(EnumType.STRING)
    private PriceType type;

    @Enumerated(EnumType.STRING)
    private ForeignCurrency currency;
}
