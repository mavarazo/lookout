package io.github.mavarazo.lookout.series.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

import java.net.URI;

public class PatchSeriesBadRequestException extends ErrorResponseException {

    public PatchSeriesBadRequestException() {
        super(HttpStatus.BAD_REQUEST, problemDetail(), null);
    }

    private static ProblemDetail problemDetail() {
        final ProblemDetail problem =
                ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "At least one property is required");

        problem.setTitle("Invalid patch request");
        problem.setType(URI.create("https://lookout.example/problems/series-bad-request"));
        problem.setProperty("code", "series.bad-request");

        return problem;
    }
}
