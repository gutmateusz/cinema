package pl.gut.mateusz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.dao.User;

import java.util.Optional;

public interface UserRepository<T extends User> extends JpaRepository<T, Long> {
    Optional<T> findByEmailAndDeleted(String email, boolean deleted);

    Optional<T> findByEmailAndDeletedAndBlocked(String email, boolean deleted, boolean blocked);

    Optional<T> findByIdAndDeleted(Long userId, boolean deleted);
}
