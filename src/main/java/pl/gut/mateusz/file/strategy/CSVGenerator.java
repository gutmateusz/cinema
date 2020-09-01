package pl.gut.mateusz.file.strategy;

import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Ticket;
import pl.gut.mateusz.file.model.FileType;

import java.util.List;

@Component
public class CSVGenerator extends FileStrategy{
    @Override
    public byte[] generateTicketReport(Long customerId) {

        List<Ticket> tickets = ticketRepository.findByCustomer_IdAndDeleted(customerId, false);

        StringBuilder sb = new StringBuilder();
        sb.append("movieName;");
        sb.append("date;");
        sb.append("rowNo;");
        sb.append("colNo");
        sb.append("\n");

        tickets.forEach(t -> {
            sb.append(t.getRepertoire().getMovie().getTitle());
            sb.append(";");
            sb.append(t.getRepertoire().getDataTimeStart());
            sb.append(";");
            sb.append(t.getRowNo());
            sb.append(";");
            sb.append(t.getColumnNo());
            sb.append("\n");
        });

        return sb.toString().getBytes();
    }

    @Override
    public FileType getType() {
        return FileType.CSV;
    }
}
