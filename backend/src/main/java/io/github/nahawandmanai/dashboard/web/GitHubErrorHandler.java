package io.github.nahawandmanai.dashboard.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

/**
 * Turns GitHub API failures into RFC 9457 problem details the frontend can show.
 */
@RestControllerAdvice
public class GitHubErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(GitHubErrorHandler.class);

    @ExceptionHandler(HttpClientErrorException.NotFound.class)
    ProblemDetail userNotFound(HttpClientErrorException.NotFound exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "This GitHub user does not exist.");
    }

    @ExceptionHandler(HttpClientErrorException.class)
    ProblemDetail gitHubClientError(HttpClientErrorException exception) {
        if (exception.getStatusCode().value() == 403 || exception.getStatusCode().value() == 429) {
            return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                    "GitHub API rate limit reached. Set the GITHUB_TOKEN environment variable or try again later.");
        }
        log.warn("GitHub API returned {}", exception.getStatusCode(), exception);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "GitHub API request failed.");
    }

    @ExceptionHandler(RestClientException.class)
    ProblemDetail gitHubUnavailable(RestClientException exception) {
        log.warn("Could not reach the GitHub API", exception);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "Could not reach the GitHub API.");
    }
}
