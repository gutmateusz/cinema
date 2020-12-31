package pl.gut.mateusz.service;

public interface SecurityService {
    boolean hasAccessToUser(Long userId);

    boolean hasOwnAccessToAddress(Long addressId);

    boolean hasOwnAccessOrContains(String... roles);

    boolean hasAccessToTicket(Long ticketId);

    boolean hasAccessToLoyaltyCardByUser(Long customerId);

    boolean hasAccessToLoyaltyCardByCard(Long cardId);
}
