package io.github.nahawandmanai.dashboard.github.model;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Response of GET /search/issues restricted to pull requests. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PullRequestSearchResult(
        @JsonProperty("total_count") int totalCount,
        List<Item> items) {

    public PullRequestSearchResult {
        items = items != null ? items : List.of();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Item(
            int number,
            String title,
            @JsonProperty("html_url") String htmlUrl,
            @JsonProperty("repository_url") String repositoryUrl,
            @JsonProperty("pull_request") PullRequest pullRequest) {

        /** "owner/name", taken from https://api.github.com/repos/{owner}/{name}. */
        public String repositoryFullName() {
            String marker = "/repos/";
            int index = repositoryUrl.indexOf(marker);
            return index >= 0 ? repositoryUrl.substring(index + marker.length()) : repositoryUrl;
        }

        public String repositoryOwner() {
            String fullName = repositoryFullName();
            int slash = fullName.indexOf('/');
            return slash >= 0 ? fullName.substring(0, slash) : fullName;
        }

        public Instant mergedAt() {
            return pullRequest != null ? pullRequest.mergedAt() : null;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PullRequest(@JsonProperty("merged_at") Instant mergedAt) {
    }
}
