package pl.gut.mateusz.service;

public interface SecurityService {
    boolean hasAccessToUser(Long userId);

    boolean hasOwnAccessToAddress(Long addressId);

    boolean hasOwnAccessOrContains(String... roles);

    boolean hasAccessToTicket(Long ticketId);

    boolean hasAccessToLoyaltyCard(Long cardId);
}
