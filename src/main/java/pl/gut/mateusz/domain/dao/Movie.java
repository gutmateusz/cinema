package pl.gut.mateusz.domain.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import pl.gut.mateusz.domain.enums.Genre;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.OneToMany;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
public class Movie extends BaseEntity{
    private String title;

    private String description;

    private Integer duration;

    private LocalDate releaseDate;

    private BigDecimal regularPrice;

    @Enumerated(EnumType.STRING)
    private Genre genre;

    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "movie")
    private Set<Repertoire> repertoires;
}
