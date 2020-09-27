package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pl.gut.mateusz.exception.NotFoundMovieException;
import pl.gut.mateusz.service.AWSS3Service;


@RequiredArgsConstructor
@RestController
@RequestMapping("/api/files/")
public class AWSSController {

    private final AWSS3Service AWSS3Service;


    @PostMapping
    public ResponseEntity<String> uploadFile(@RequestPart(value = "file") final MultipartFile multipartFile, @RequestParam Long movieId) throws NotFoundMovieException {
        AWSS3Service.uploadFile(multipartFile, movieId);
        final String response = "[" + multipartFile.getOriginalFilename() + "] uploaded successfully.";
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
