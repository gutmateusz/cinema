package pl.gut.mateusz.domain.dao;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import pl.gut.mateusz.domain.enums.Genre;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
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
public class Movie extends BaseEntity {
    private String title;

    private String description;

    private Integer duration;

    private LocalDate releaseDate;

    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    private Genre genre;

    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    @OneToMany(mappedBy = "movie")
    @JsonIgnore
    private Set<Repertoire> repertoires = new HashSet<>();
}
