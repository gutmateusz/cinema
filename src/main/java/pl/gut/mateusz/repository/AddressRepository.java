package pl.gut.mateusz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.Address;

import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {

    Optional<Address> findByStreetAndNumberAndSecondNumberAndCodeAndCityAndCountry(String street, Integer number,
                                                                                   Integer secondNumber, Integer code,
                                                                                   String city, String country);

    Optional<Address> findByIdAndDeleted(Long id, boolean deleted);
}
