package pl.gut.mateusz.file.strategy;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Ticket;
import pl.gut.mateusz.file.model.FileType;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Slf4j
@Component
public class PDFGenerator extends FileStrategy{

    @Override
    public byte[] generateTicketReport(Long customerId) {
        List<Ticket> tickets = ticketRepository.findByCustomer_IdAndDeleted(customerId, false);

        Document document = new Document(PageSize.A4, 10F, 10F, 10F, 10F);

        ByteArrayOutputStream b = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, b);
            document.open();

            PdfPTable pdfPTable = new PdfPTable(4);
            pdfPTable.addCell("Name");
            pdfPTable.addCell("Date");
            pdfPTable.addCell("Row No");
            pdfPTable.addCell("Col No");

            tickets.forEach(t -> {
                pdfPTable.addCell(t.getRepertoire().getMovie().getTitle());
                pdfPTable.addCell(t.getRepertoire().getDataTimeStart().toString());
                pdfPTable.addCell(t.getRowNo().toString());
                pdfPTable.addCell(t.getColumnNo().toString());
            });

            document.add(pdfPTable);
            document.close();

        } catch (DocumentException e) {
            log.error(e.getMessage(), e);
        }
        return b.toByteArray();
    }

    @Override
    public FileType getType() {
        return FileType.PDF;
    }
}
