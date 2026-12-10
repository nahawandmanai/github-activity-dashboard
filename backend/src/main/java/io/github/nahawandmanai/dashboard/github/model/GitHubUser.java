package io.github.nahawandmanai.dashboard.github.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GitHubUser(
        String login,
        String name,
        String bio,
        String location,
        String blog,
        @JsonProperty("avatar_url") String avatarUrl,
        @JsonProperty("html_url") String htmlUrl,
        @JsonProperty("public_repos") int publicRepos,
        int followers,
        int following) {
}
