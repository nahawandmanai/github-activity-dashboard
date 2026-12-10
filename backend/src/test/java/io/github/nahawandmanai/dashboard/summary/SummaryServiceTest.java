package io.github.nahawandmanai.dashboard.summary;

import java.time.Instant;
import java.util.List;

import io.github.nahawandmanai.dashboard.github.GitHubClient;
import io.github.nahawandmanai.dashboard.github.model.GitHubRepository;
import io.github.nahawandmanai.dashboard.github.model.GitHubUser;
import io.github.nahawandmanai.dashboard.github.model.PullRequestSearchResult;
import io.github.nahawandmanai.dashboard.github.model.PullRequestSearchResult.Item;
import io.github.nahawandmanai.dashboard.github.model.PullRequestSearchResult.PullRequest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

class SummaryServiceTest {

    private final GitHubClient gitHubClient = mock(GitHubClient.class);

    private final SummaryService service = new SummaryService(gitHubClient);

    @Test
    void buildsSummaryFromProfileRepositoriesAndPullRequests() {
        given(gitHubClient.getUser("octocat")).willReturn(new GitHubUser("octocat", "The Octocat", null, null, null,
                "https://avatars.example/1", "https://github.com/octocat", 4, 20, 9));
        given(gitHubClient.getRepositories("octocat")).willReturn(List.of(
                repository("api", "Java", false, 5),
                repository("web", "TypeScript", false, 9),
                repository("tools", "Java", false, 1),
                repository("forked-lib", "Kotlin", true, 100)));
        given(gitHubClient.searchMergedPullRequests("octocat")).willReturn(new PullRequestSearchResult(4, List.of(
                pullRequest(124, "quarkiverse/quarkus-antivirus", "2026-11-30T10:00:00Z"),
                pullRequest(607, "spring-petclinic/spring-petclinic-microservices", "2026-12-02T21:13:00Z"),
                pullRequest(125, "quarkiverse/quarkus-antivirus", "2026-11-30T12:00:00Z"),
                pullRequest(5, "octocat/octocat", "2026-11-30T09:00:00Z"))));

        DashboardSummary summary = service.getSummary("octocat");

        assertThat(summary.profile().login()).isEqualTo("octocat");
        assertThat(summary.stats().mergedPullRequests()).isEqualTo(4);
        assertThat(summary.stats().externalContributions()).isEqualTo(3);
        assertThat(summary.stats().contributedRepositories()).isEqualTo(2);
        assertThat(summary.contributions()).extracting(DashboardSummary.Contribution::number)
                .containsExactly(607, 125, 124);
        assertThat(summary.languages()).extracting(DashboardSummary.LanguageCount::language)
                .containsExactly("Java", "TypeScript");
        assertThat(summary.topRepositories()).extracting(DashboardSummary.Repository::name)
                .containsExactly("web", "api", "tools");
    }

    @Test
    void ownerComparisonIgnoresCase() {
        PullRequestSearchResult result = new PullRequestSearchResult(1,
                List.of(pullRequest(1, "OctoCat/profile", "2026-11-30T09:00:00Z")));

        assertThat(SummaryService.externalContributions("octocat", result)).isEmpty();
    }

    private static GitHubRepository repository(String name, String language, boolean fork, int stars) {
        return new GitHubRepository(name, "octocat/" + name, "https://github.com/octocat/" + name, null,
                language, fork, stars, 0, Instant.parse("2026-12-01T10:00:00Z"));
    }

    private static Item pullRequest(int number, String repository, String mergedAt) {
        return new Item(number, "PR " + number, "https://github.com/" + repository + "/pull/" + number,
                "https://api.github.com/repos/" + repository, new PullRequest(Instant.parse(mergedAt)));
    }
}
