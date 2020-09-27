package pl.gut.mateusz.domain.dao;

import org.hibernate.annotations.Cache;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;
import com.hazelcast.nio.serialization.IdentifiedDataSerializable;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import pl.gut.mateusz.domain.enums.Genre;
import javax.persistence.Lob;

import javax.persistence.*;
import java.io.IOException;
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
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class Movie extends BaseEntity implements IdentifiedDataSerializable {
    private String title;

    @Lob
    private String description;

    private Integer duration;

    private BigDecimal price;

    private LocalDate releaseDate;

    @Lob
    private String movieUrl;

    @Lob
    private String posterUrl;

    @Enumerated(EnumType.STRING)
    private Genre genre;

    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    @OneToMany(mappedBy = "movie")
    @JsonIgnore
    private Set<Repertoire> repertoires = new HashSet<>();

    @Override
    public int getFactoryId() {
        return 2;
    }

    @Override
    public int getClassId() {
        return 2;
    }

    @Override
    public void writeData(ObjectDataOutput out) throws IOException {
        out.writeLong(getId());
        out.writeUTF(title);
        out.writeUTF(description);
        out.writeInt(duration);
        out.writeObject(price);
        out.writeObject(releaseDate);
        out.writeUTF(movieUrl);
        out.writeUTF(posterUrl);
        out.writeObject(genre);
    }

    @Override
    public void readData(ObjectDataInput in) throws IOException {
        setId(in.readLong());
        title = in.readUTF();
        description = in.readUTF();
        duration = in.readInt();
        price = in.readObject();
        releaseDate = in.readObject();
        movieUrl = in.readUTF();
        posterUrl = in.readUTF();
        genre = in.readObject();

    }
}
