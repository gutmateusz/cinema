package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.gut.mateusz.file.model.FileType;
import pl.gut.mateusz.file.strategy.FileStrategy;
import pl.gut.mateusz.utils.GenericFactory;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/files")
public class FileController {

    private final GenericFactory<FileType, FileStrategy> genericFactory;

    @GetMapping("/report/tickets")
    public ResponseEntity<byte[]> generateTicketReport(@RequestParam FileType fileType, @RequestParam Long customerId) {
        byte[] bytes = genericFactory.get(fileType).generateTicketReport(customerId);

        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
        httpHeaders.set(HttpHeaders.CONTENT_LENGTH, String.valueOf(bytes.length));
        httpHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=report.".concat(fileType.toString().toLowerCase()));

        return ResponseEntity.ok().headers(httpHeaders).body(bytes);
    }

}
