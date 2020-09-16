package pl.gut.mateusz.domain.dao;

import org.hibernate.annotations.Cache;
import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;
import com.hazelcast.nio.serialization.IdentifiedDataSerializable;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
import java.io.IOException;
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
public class Customer extends User implements IdentifiedDataSerializable {

    @Transient
    private Long age;

    private boolean agreedWithPolicy;

    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    @OneToMany(mappedBy = "customer")
    private Set<Ticket> tickets = new HashSet<>();

    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    @OneToMany(mappedBy = "customer")
    private Set<LoyaltyCard> loyaltyCard;

    @Override
    public int getFactoryId() {
        return 1;
    }

    @Override
    public int getClassId() {
        return 1;
    }

    @Override
    public void writeData(ObjectDataOutput out) throws IOException {
        out.writeLong(getId());
        out.writeUTF(name);
        out.writeUTF(surname);
        out.writeUTF(password);
        out.writeUTF(email);
        out.writeObject(birthDate);
    }

    @Override
    public void readData(ObjectDataInput in) throws IOException {
        setId(in.readLong());
        name = in.readUTF();
        surname = in.readUTF();
        password = in.readUTF();
        email = in.readUTF();
        birthDate = in.readObject();
    }
}
