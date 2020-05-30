package pl.gut.mateusz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.Address;

public interface AddressRepository extends JpaRepository<Address, Long> {
}
