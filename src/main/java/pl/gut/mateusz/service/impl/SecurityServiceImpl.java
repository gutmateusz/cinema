package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.dao.Address;
import pl.gut.mateusz.domain.dao.LoyaltyCard;
import pl.gut.mateusz.domain.dao.Ticket;
import pl.gut.mateusz.domain.dao.User;
import pl.gut.mateusz.repository.AddressRepository;
import pl.gut.mateusz.repository.LoyaltyCardRepository;
import pl.gut.mateusz.repository.TicketRepository;
import pl.gut.mateusz.repository.UserRepository;
import pl.gut.mateusz.service.SecurityService;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SecurityServiceImpl implements SecurityService {

    private final UserRepository<User> userRepository;
    private final TicketRepository ticketRepository;
    private final AddressRepository addressRepository;
    private final LoyaltyCardRepository loyaltyCardRepository;


    @Override
    public boolean hasOwnAccessToAddress(Long userId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> optionalUser = userRepository.findByEmailAndDeleted(email, false);

        Set<Address> userAddresses = addressRepository.findByUserId(userId, false);

        return optionalUser.isPresent() &&
                userAddresses
                        .stream()
                        .anyMatch(address -> address.getUsers().stream().anyMatch(user -> user.getId().equals(userId)));
    }

    @Override
    public boolean hasAccessToUser(Long userId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> optionalUser = userRepository.findByEmailAndDeleted(email, false);

        return optionalUser.isPresent() && optionalUser.get().getId().equals(userId);
    }

    @Override
    public boolean hasOwnAccessOrContains(String... roles) {
        List<String> roleList = Arrays.asList(roles);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> optionalUser = userRepository.findByEmailAndDeleted(auth.getName(), false);

        return optionalUser.isPresent() && auth.getAuthorities()
                .stream()
                .anyMatch(authorities -> roleList.contains(authorities.getAuthority()));
    }

    @Override
    public boolean hasAccessToTicket(Long ticketId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> optionalUser = userRepository.findByEmailAndDeleted(auth.getName(), false);

        Optional<Ticket> optionalTicket = ticketRepository.findByIdAndDeleted(ticketId, false);

        return optionalTicket.isPresent()
                && optionalUser.isPresent()
                && optionalTicket.get().getCustomer().getId().equals(optionalUser.get().getId());
    }

    @Override
    public boolean hasAccessToLoyaltyCardByUser(Long customerId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> optionalUser = userRepository.findByEmailAndDeleted(auth.getName(), false);

        Optional<LoyaltyCard> optionalLoyaltyCard = loyaltyCardRepository.findByCustomer_IdAndDeleted(customerId, false);

        return optionalLoyaltyCard.isPresent()
                && optionalUser.isPresent()
                && optionalLoyaltyCard.get().getCustomer().getId().equals(optionalUser.get().getId());
    }

    @Override
    public boolean hasAccessToLoyaltyCardByCard(Long cardId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> optionalUser = userRepository.findByEmailAndDeleted(auth.getName(), false);

        Optional<LoyaltyCard> optionalLoyaltyCard = loyaltyCardRepository.findByIdAndDeleted(cardId, false);

        return optionalLoyaltyCard.isPresent()
                && optionalUser.isPresent()
                && optionalLoyaltyCard.get().getCustomer().getId().equals(optionalUser.get().getId());
    }
}
