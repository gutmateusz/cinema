package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.dao.Ticket;
import pl.gut.mateusz.domain.dao.User;
import pl.gut.mateusz.repository.TicketRepository;
import pl.gut.mateusz.repository.UserRepository;
import pl.gut.mateusz.service.SecurityService;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SecurityServiceImpl implements SecurityService {

    private final UserRepository<User> userRepository;
    private final TicketRepository ticketRepository;

    @Override
    public boolean hasOwnAccessToAddress(Long addressId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> optionalUser = userRepository.findByEmailAndDeleted(email, false);

        return optionalUser.isPresent() && optionalUser.get().getAddresses()
                .stream()
                .anyMatch(address -> address.getId().equals(addressId));
    }

    @Override
    public boolean hasAccessToUser(Long userId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> user = userRepository.findByEmailAndDeleted(email, false);

        return user.isPresent() && user.get().getId().equals(userId);
    }

    @Override
    public boolean hasOwnAccessOrContains(String... roles) {
        List<String> roleList = Arrays.asList(roles);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> user = userRepository.findByEmailAndDeleted(auth.getName(), false);

        return user.isPresent() && auth.getAuthorities()
                .stream()
                .anyMatch(authorities -> roleList.contains(authorities.getAuthority()));
    }

    @Override
    public boolean hasAccessToTicket(Long ticketId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> user = userRepository.findByEmailAndDeleted(auth.getName(), false);

        Optional<Ticket> optionalTicket = ticketRepository.findByIdAndDeleted(ticketId, false);

        return optionalTicket.isPresent() && user.isPresent()
                && optionalTicket.get().getCustomer().getId().equals(user.get().getId());
    }
}
