package io.github.mavarazo.lookout.series.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

import java.net.URI;
import java.util.UUID;

public class SeriesNotFoundException extends ErrorResponseException {

    public SeriesNotFoundException(final UUID id) {
        super(HttpStatus.NOT_FOUND, problemDetail(id), null);
    }

    private static ProblemDetail problemDetail(final UUID id) {
        final ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, "Series with ID '%s' was not found".formatted(id));

        problem.setTitle("Series not found");
        problem.setType(URI.create("https://lookout.example/problems/series-not-found"));
        problem.setProperty("code", "series.not-found");

        return problem;
    }
}
