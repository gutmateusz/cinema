package pl.gut.mateusz.domain.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
public class Employee extends User{
    private boolean activatedByManager;

    @ManyToOne
    private Cinema cinema;

    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "employee")
    private Set<Ticket> tickets;
}
