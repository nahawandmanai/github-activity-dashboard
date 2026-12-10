package io.github.nahawandmanai.dashboard.summary;

import java.time.Instant;
import java.util.List;

/**
 * Everything the dashboard shows for one GitHub user, built from three GitHub API calls.
 */
public record DashboardSummary(
        Profile profile,
        Stats stats,
        List<Contribution> contributions,
        List<LanguageCount> languages,
        List<Repository> topRepositories) {

    public record Profile(String login, String name, String bio, String location, String blog,
                          String avatarUrl, String htmlUrl) {
    }

    /**
     * @param mergedPullRequests     all merged pull requests authored by the user
     * @param externalContributions  merged pull requests to repositories the user does not own
     * @param contributedRepositories distinct repositories that received those external contributions
     */
    public record Stats(int publicRepos, int followers, int following, int mergedPullRequests,
                        int externalContributions, int contributedRepositories) {
    }

    public record Contribution(String repository, String repositoryUrl, int number, String title,
                               String url, Instant mergedAt) {
    }

    public record LanguageCount(String language, long repositories) {
    }

    public record Repository(String name, String url, String description, String language,
                             int stars, int forks, Instant pushedAt) {
    }
}
