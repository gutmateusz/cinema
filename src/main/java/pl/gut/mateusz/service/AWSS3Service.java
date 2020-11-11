package pl.gut.mateusz.service;

import org.springframework.web.multipart.MultipartFile;
import pl.gut.mateusz.exception.NotFoundMovieException;


public interface AWSS3Service {

    void uploadFile(MultipartFile multipartFile, Long movieId) throws NotFoundMovieException;

    void removeFile(Long movieId) throws NotFoundMovieException;

}
