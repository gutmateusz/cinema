package pl.gut.mateusz.domain.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
public class Cinema extends BaseEntity {
    private String name;

    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.DETACH, CascadeType.MERGE, CascadeType.REFRESH})
    private Address address;

    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "cinema")
    private Set<Employee> employees;

    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "cinema")
    private Set<CinemaHall> cinemaHalls;
}
