package pl.gut.mateusz.service.impl;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3Client;
import com.amazonaws.services.s3.model.DeleteObjectRequest;
import com.amazonaws.services.s3.model.PutObjectRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.exception.NotFoundMovieException;
import pl.gut.mateusz.repository.MovieRepository;
import pl.gut.mateusz.service.AWSS3Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

import static pl.gut.mateusz.service.impl.MovieServiceImpl.MOVIE_DOES_NOT_EXIST_IN_DATABASE;

@Slf4j
@Service
@RequiredArgsConstructor
public class AWSS3ServiceImpl implements AWSS3Service {

    private final AmazonS3 amazonS3;
    private final MovieRepository movieRepository;

    @Value("${aws.s3.bucket}")
    private String bucketName;

    @Transactional(rollbackFor = {NotFoundMovieException.class})
    @Override
    public void uploadFile(final MultipartFile multipartFile, Long movieId) throws NotFoundMovieException {
        Movie movie = findMovieById(movieId);

        try {
            final File file = convertMultiPartFileToFile(multipartFile);
            String s3Url = uploadFileToS3Bucket(bucketName, file);

            movie.setPosterUrl(s3Url);
            movieRepository.save(movie);
        } catch (final AmazonServiceException ex) {
            log.error(ex.getMessage(), ex);
        }
    }

    @Transactional(rollbackFor = {NotFoundMovieException.class})
    @Override
    public void removeFile(Long movieId) throws NotFoundMovieException {
        Movie movie = findMovieById(movieId);

        String urlToRemove = movie.getMovieUrl()
                .substring(movie.getMovieUrl().lastIndexOf("/" + 1));

        amazonS3.deleteObject(new DeleteObjectRequest(bucketName, urlToRemove));
        movie.setMovieUrl(null);

        movieRepository.save(movie);
    }

    private File convertMultiPartFileToFile(final MultipartFile multipartFile) {
        final File file = new File(multipartFile.getOriginalFilename());
        try (final FileOutputStream outputStream = new FileOutputStream(file)) {
            outputStream.write(multipartFile.getBytes());
        } catch (final IOException ex) {
            log.error(ex.getMessage(), ex);
        }
        return file;
    }

    private String uploadFileToS3Bucket(final String bucketName, final File file) {
        final String uniqueFileName = LocalDateTime.now() + "_" + file.getName();
        final PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, uniqueFileName, file);
        amazonS3.putObject(putObjectRequest);

        return ((AmazonS3Client) amazonS3).getResourceUrl(bucketName, uniqueFileName);
    }

    private Movie findMovieById(Long movieId) throws NotFoundMovieException {
        Optional<Movie> optionalMovie = movieRepository.findByIdAndDeleted(movieId, false);

        return optionalMovie
                .orElseThrow(() -> new NotFoundMovieException(MOVIE_DOES_NOT_EXIST_IN_DATABASE));
    }
}
