package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pl.gut.mateusz.domain.dto.ApiErrorCodeEnum;
import pl.gut.mateusz.domain.dto.ApiResponseDto;
import pl.gut.mateusz.exception.NotFoundMovieException;
import pl.gut.mateusz.mapper.apiresponse.ApiResponseMapperNotificator;
import pl.gut.mateusz.service.AWSS3Service;


@RequiredArgsConstructor
@RestController
@RequestMapping("/api/files")
public class AWSSController {

    private final AWSS3Service awsS3Service;


    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/movies/{movieId}")
    public ResponseEntity<ApiResponseDto<String>> uploadPosterFile(@RequestPart(value = "file") final MultipartFile multipartFile,
                                                   @PathVariable Long movieId)  {
        try {
            awsS3Service.uploadFile(multipartFile, movieId);
        } catch (NotFoundMovieException e) {
            e.printStackTrace();
        }
        final String response = "[" + multipartFile.getOriginalFilename() + "] uploaded successfully.";

        return ApiResponseMapperNotificator.responseEntity(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/movies/{movieId}")
    public ResponseEntity<ApiResponseDto<String>> removePosterFile(@PathVariable Long movieId) {
        try {
            awsS3Service.removeFile(movieId);
        } catch (NotFoundMovieException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(HttpStatus.OK);
    }
}
