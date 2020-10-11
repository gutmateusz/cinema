package pl.gut.mateusz.file.strategy;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Ticket;
import pl.gut.mateusz.file.model.FileType;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Slf4j
@Component
public class DOCGenerator extends FileStrategy {

    @Override
    public byte[] generateTicketReport(Long customerId) {
        List<Ticket> tickets = ticketRepository.findByCustomer_IdAndDeleted(customerId, false);

        try (XWPFDocument document = new XWPFDocument()) {

            ByteArrayOutputStream b = new ByteArrayOutputStream();
            XWPFTable table = document.createTable();


            XWPFTableRow row = table.getRow(0);
            row.getCell(0).setText("movieName");
            row.addNewTableCell().setText("date");
            row.addNewTableCell().setText("rowNo");
            row.addNewTableCell().setText("colNo");


            tickets.forEach(t -> {
                XWPFTableRow rowT = table.createRow();
                rowT.addNewTableCell().setText(t.getRepertoire().getMovie().getTitle());
                rowT.addNewTableCell().setText(t.getRepertoire().getDataTimeStart().toString());
                rowT.addNewTableCell().setText(t.getRowNo().toString());
                rowT.addNewTableCell().setText(t.getColumnNo().toString());

            });

            writeToDocument(document, b);

            return b.toByteArray();
        } catch (Exception e) {
            return new byte[0];
        }
    }

    @Override
    public FileType getType() {
        return FileType.DOC;
    }

    private void writeToDocument(XWPFDocument document, ByteArrayOutputStream b) {
        try {
            document.write(b);
        } catch (IOException e) {
            log.error(e.getMessage(), e);
        }
    }
}
