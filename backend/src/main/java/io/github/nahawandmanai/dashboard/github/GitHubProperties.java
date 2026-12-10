package io.github.nahawandmanai.dashboard.github;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Settings for the GitHub REST API.
 *
 * @param apiUrl          base URL of the GitHub REST API
 * @param token           optional personal access token; raises the rate limit from 60 to 5,000 requests per hour
 * @param defaultUsername user shown when the client does not ask for a specific one
 */
@ConfigurationProperties(prefix = "github")
public record GitHubProperties(
        @DefaultValue("https://api.github.com") String apiUrl,
        String token,
        @DefaultValue("nahawandmanai") String defaultUsername) {

    public boolean hasToken() {
        return token != null && !token.isBlank();
    }
}
