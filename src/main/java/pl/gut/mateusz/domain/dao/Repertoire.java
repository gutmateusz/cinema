package pl.gut.mateusz.domain.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
public class Repertoire extends BaseEntity{
    private LocalDateTime start;

    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "repertoire")
    private Set<Price> prices;

    @ManyToOne
    private Movie movie;

    @ManyToOne
    private CinemaHall cinemaHall;

    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "repertoire")
    private Set<Ticket> tickets;
}
