package io.github.nahawandmanai.dashboard.github;

import java.util.List;

import io.github.nahawandmanai.dashboard.github.model.GitHubRepository;
import io.github.nahawandmanai.dashboard.github.model.GitHubUser;
import io.github.nahawandmanai.dashboard.github.model.PullRequestSearchResult;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

/**
 * Thin wrapper around the GitHub REST API endpoints used by the dashboard.
 */
public class GitHubClient {

    private static final int PAGE_SIZE = 100;

    private final RestClient restClient;

    public GitHubClient(RestClient restClient) {
        this.restClient = restClient;
    }

    /** GET /users/{username} */
    public GitHubUser getUser(String username) {
        return restClient.get()
                .uri("/users/{username}", username)
                .retrieve()
                .body(GitHubUser.class);
    }

    /** GET /users/{username}/repos — public repositories owned by the user, most recently pushed first. */
    public List<GitHubRepository> getRepositories(String username) {
        List<GitHubRepository> repositories = restClient.get()
                .uri(uri -> uri.path("/users/{username}/repos")
                        .queryParam("type", "owner")
                        .queryParam("sort", "pushed")
                        .queryParam("per_page", PAGE_SIZE)
                        .build(username))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
        return repositories != null ? repositories : List.of();
    }

    /** GET /search/issues — merged pull requests authored by the user, in any repository. */
    public PullRequestSearchResult searchMergedPullRequests(String username) {
        PullRequestSearchResult result = restClient.get()
                .uri(uri -> uri.path("/search/issues")
                        .queryParam("q", "{query}")
                        .queryParam("sort", "updated")
                        .queryParam("order", "desc")
                        .queryParam("per_page", PAGE_SIZE)
                        .build("author:" + username + " type:pr is:merged"))
                .retrieve()
                .body(PullRequestSearchResult.class);
        return result != null ? result : new PullRequestSearchResult(0, List.of());
    }
}
