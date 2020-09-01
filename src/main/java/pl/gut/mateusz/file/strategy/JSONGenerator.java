package pl.gut.mateusz.file.strategy;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Ticket;
import pl.gut.mateusz.file.model.FileType;

import java.util.List;

@Slf4j
@Component
public class JSONGenerator extends FileStrategy{

    private ObjectMapper objectMapper;

    @Override
    public byte[] generateTicketReport(Long customerId) {
        List<Ticket> tickets = ticketRepository.findByCustomer_IdAndDeleted(customerId, false);

        try {
            return objectMapper.writeValueAsBytes(tickets);
        } catch (JsonProcessingException e) {
            log.error(e.getMessage(), e);
        }
        return new byte[0];
    }

    @Override
    public FileType getType() {
        return FileType.JSON;
    }
}
