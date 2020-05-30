package pl.gut.mateusz.domain.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.persistence.Entity;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Transient;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
public class Customer  extends User{
    @Transient
    private Long age;

    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "customer")
    private Set<Ticket> tickets;

    @OneToOne(mappedBy = "customer")
    private LoyaltyCard loyaltyCard;
}
