package pl.gut.mateusz.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.dao.Employee;
import pl.gut.mateusz.repository.UserRepository;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository<pl.gut.mateusz.domain.dao.User> userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository
                .findByEmailAndDeletedAndBlocked(email, false, false)
                .filter(user -> {
                    if (user instanceof Employee) {
                        return ((Employee) user).isActivatedByManager();
                    }
                    return true;
                })
                .map(user -> new User(user.getEmail(), user.getPassword(), user.getRoles()
                        .stream()
                        .map(role -> new SimpleGrantedAuthority(role.getName()))

                        .collect(Collectors.toSet()))
                ).orElseThrow(() -> new UsernameNotFoundException("User with email " + email + " does not exist"));
    }
}

