package io.github.nahawandmanai.dashboard.github;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(GitHubProperties.class)
public class GitHubClientConfig {

    static final String API_VERSION = "2022-11-28";

    /**
     * A dedicated RestClient for GitHub, built from a copy of Spring Boot's builder so the
     * default RestClient.Builder stays untouched for the rest of the application.
     */
    @Bean
    RestClient gitHubRestClient(RestClient.Builder builder, GitHubProperties properties) {
        RestClient.Builder gitHub = builder.clone()
                .baseUrl(properties.apiUrl())
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .defaultHeader("X-GitHub-Api-Version", API_VERSION)
                .defaultHeader(HttpHeaders.USER_AGENT, "github-activity-dashboard");
        if (properties.hasToken()) {
            gitHub.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.token());
        }
        return gitHub.build();
    }

    @Bean
    GitHubClient gitHubClient(RestClient gitHubRestClient) {
        return new GitHubClient(gitHubRestClient);
    }
}
