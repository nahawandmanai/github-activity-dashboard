package io.github.nahawandmanai.dashboard.summary;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import io.github.nahawandmanai.dashboard.github.GitHubClient;
import io.github.nahawandmanai.dashboard.github.model.GitHubRepository;
import io.github.nahawandmanai.dashboard.github.model.GitHubUser;
import io.github.nahawandmanai.dashboard.github.model.PullRequestSearchResult;
import io.github.nahawandmanai.dashboard.summary.DashboardSummary.Contribution;
import io.github.nahawandmanai.dashboard.summary.DashboardSummary.LanguageCount;
import io.github.nahawandmanai.dashboard.summary.DashboardSummary.Profile;
import io.github.nahawandmanai.dashboard.summary.DashboardSummary.Repository;
import io.github.nahawandmanai.dashboard.summary.DashboardSummary.Stats;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class SummaryService {

    static final int TOP_REPOSITORIES = 6;

    private final GitHubClient gitHubClient;

    public SummaryService(GitHubClient gitHubClient) {
        this.gitHubClient = gitHubClient;
    }

    /**
     * Cached for a few minutes (see application.yml) so the dashboard stays well within
     * GitHub's rate limits.
     */
    @Cacheable(cacheNames = "summaries", key = "#username.toLowerCase()")
    public DashboardSummary getSummary(String username) {
        GitHubUser user = gitHubClient.getUser(username);
        List<GitHubRepository> ownRepositories = gitHubClient.getRepositories(username).stream()
                .filter(repository -> !repository.fork())
                .toList();
        PullRequestSearchResult mergedPullRequests = gitHubClient.searchMergedPullRequests(username);

        List<Contribution> contributions = externalContributions(user.login(), mergedPullRequests);
        long contributedRepositories = contributions.stream().map(Contribution::repository).distinct().count();

        Stats stats = new Stats(user.publicRepos(), user.followers(), user.following(),
                mergedPullRequests.totalCount(), contributions.size(), (int) contributedRepositories);

        return new DashboardSummary(toProfile(user), stats, contributions,
                languages(ownRepositories), topRepositories(ownRepositories));
    }

    /** Merged pull requests to repositories owned by someone else, newest first. */
    static List<Contribution> externalContributions(String login, PullRequestSearchResult result) {
        return result.items().stream()
                .filter(item -> !item.repositoryOwner().equalsIgnoreCase(login))
                .map(item -> new Contribution(item.repositoryFullName(),
                        "https://github.com/" + item.repositoryFullName(),
                        item.number(), item.title(), item.htmlUrl(), item.mergedAt()))
                .sorted(Comparator.comparing(Contribution::mergedAt,
                        Comparator.nullsLast(Comparator.<Instant>reverseOrder())))
                .toList();
    }

    /** Number of the user's own repositories per main language, most used first. */
    static List<LanguageCount> languages(List<GitHubRepository> repositories) {
        Map<String, Long> counts = repositories.stream()
                .map(GitHubRepository::language)
                .filter(language -> language != null && !language.isBlank())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        return counts.entrySet().stream()
                .map(entry -> new LanguageCount(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingLong(LanguageCount::repositories).reversed()
                        .thenComparing(LanguageCount::language))
                .toList();
    }

    /** Most starred repositories, then most recently pushed. */
    static List<Repository> topRepositories(List<GitHubRepository> repositories) {
        return repositories.stream()
                .sorted(Comparator.comparingInt(GitHubRepository::stars).reversed()
                        .thenComparing(GitHubRepository::pushedAt,
                                Comparator.nullsLast(Comparator.<Instant>reverseOrder())))
                .limit(TOP_REPOSITORIES)
                .map(repository -> new Repository(repository.name(), repository.htmlUrl(),
                        repository.description(), repository.language(), repository.stars(),
                        repository.forks(), repository.pushedAt()))
                .toList();
    }

    private static Profile toProfile(GitHubUser user) {
        return new Profile(user.login(), user.name(), user.bio(), user.location(), user.blog(),
                user.avatarUrl(), user.htmlUrl());
    }
}
