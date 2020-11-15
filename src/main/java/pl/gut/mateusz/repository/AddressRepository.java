package pl.gut.mateusz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.gut.mateusz.domain.dao.Address;

import java.util.Optional;
import java.util.Set;

public interface AddressRepository extends JpaRepository<Address, Long> {

    Optional<Address> findByStreetAndNumberAndSecondNumberAndCodeAndCityAndCountry(String street, Integer number,
                                                                                   Integer secondNumber, Integer code,
                                                                                   String city, String country);

    Optional<Address> findByCinema_IdAndDeleted(Long cinemaId, boolean deleted);


    @Query(value = "SELECT a " +
            "FROM Address a " +
            "JOIN a.users u " +
            "WHERE u.id = ?1 " +
            "AND u.deleted = ?2 ")
    Set<Address> findByUserId(Long userId, boolean deleted);

    Optional<Address> findByIdAndDeleted(Long addressId, boolean deleted);

    Optional<Address>findByUsers_EmailAndDeleted(String email, boolean delete);


}
