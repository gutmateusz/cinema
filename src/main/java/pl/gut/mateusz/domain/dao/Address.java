package pl.gut.mateusz.domain.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import pl.gut.mateusz.domain.enums.AddressType;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
public class Address extends BaseEntity{
    private String street;

    private Integer number;

    private Integer secondNumber;

    private Integer code;

    private String city;

    private String country;

    @Enumerated(EnumType.STRING)
    private AddressType type;

    @EqualsAndHashCode.Exclude
    @ManyToMany(mappedBy = "addresses", cascade = {CascadeType.PERSIST, CascadeType.DETACH, CascadeType.MERGE, CascadeType.REFRESH})
    private Set<User> users = new HashSet<>();

    @EqualsAndHashCode.Exclude
    @OneToOne(mappedBy = "address", cascade = {CascadeType.PERSIST, CascadeType.DETACH, CascadeType.MERGE, CascadeType.REFRESH})
    private Cinema cinema;
}
