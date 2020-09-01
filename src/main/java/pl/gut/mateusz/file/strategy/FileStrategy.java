package pl.gut.mateusz.file.strategy;


import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import pl.gut.mateusz.file.model.FileType;
import pl.gut.mateusz.repository.TicketRepository;
import pl.gut.mateusz.utils.GenericStrategy;


public abstract class FileStrategy implements GenericStrategy<FileType> {

    @Autowired
    protected TicketRepository ticketRepository;

    public abstract byte[] generateTicketReport(Long customerId);
}
