package pl.gut.mateusz.domain.dao;

import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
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
@Table(
        uniqueConstraints =
        @UniqueConstraint(columnNames = {"street", "number", "secondNumber", "code", "city", "country"})
)
public class Address extends BaseEntity {
    private String street;

    private Integer number;

    private Integer secondNumber;

    private Integer code;

    private String city;

    private String country;

    @BatchSize(size = 10) //--> zaznaczylem fetch
    @Fetch(FetchMode.SUBSELECT)
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.DETACH, CascadeType.MERGE, CascadeType.REFRESH}, fetch = FetchType.EAGER)
    private Set<User> users = new HashSet<>();

    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.DETACH, CascadeType.MERGE, CascadeType.REFRESH})
    private Cinema cinema;
}
