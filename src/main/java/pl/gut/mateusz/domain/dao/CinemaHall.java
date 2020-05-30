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
public class CinemaHall extends BaseEntity{
    private String name;

    private Integer width;

    private Integer height;

    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "cinemaHall")
    private Set<Repertoire> repertoires;

    @ManyToOne
    private Cinema cinema;
}
