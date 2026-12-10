package io.github.nahawandmanai.dashboard.github;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

import io.github.nahawandmanai.dashboard.github.model.GitHubRepository;
import io.github.nahawandmanai.dashboard.github.model.GitHubUser;
import io.github.nahawandmanai.dashboard.github.model.PullRequestSearchResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GitHubClientTest {

    private MockRestServiceServer server;

    private GitHubClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://api.github.com");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new GitHubClient(builder.build());
    }

    @Test
    void getsUserProfile() {
        server.expect(requestTo("https://api.github.com/users/octocat"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"login": "octocat", "name": "The Octocat", "avatar_url": "https://avatars.example/1",
                         "html_url": "https://github.com/octocat", "public_repos": 8, "followers": 20,
                         "following": 9, "site_admin": false}
                        """, MediaType.APPLICATION_JSON));

        GitHubUser user = client.getUser("octocat");

        assertThat(user.login()).isEqualTo("octocat");
        assertThat(user.name()).isEqualTo("The Octocat");
        assertThat(user.publicRepos()).isEqualTo(8);
        assertThat(user.followers()).isEqualTo(20);
        server.verify();
    }

    @Test
    void listsOwnedRepositories() {
        server.expect(requestTo("https://api.github.com/users/octocat/repos?type=owner&sort=pushed&per_page=100"))
                .andRespond(withSuccess("""
                        [{"name": "hello-world", "full_name": "octocat/hello-world",
                          "html_url": "https://github.com/octocat/hello-world", "language": "Java",
                          "fork": false, "stargazers_count": 3, "forks_count": 1,
                          "pushed_at": "2026-12-01T10:00:00Z"}]
                        """, MediaType.APPLICATION_JSON));

        List<GitHubRepository> repositories = client.getRepositories("octocat");

        assertThat(repositories).singleElement().satisfies(repository -> {
            assertThat(repository.fullName()).isEqualTo("octocat/hello-world");
            assertThat(repository.stars()).isEqualTo(3);
            assertThat(repository.pushedAt()).isEqualTo(Instant.parse("2026-12-01T10:00:00Z"));
        });
        server.verify();
    }

    @Test
    void searchesMergedPullRequestsAuthoredByTheUser() {
        server.expect(request -> {
                    String query = URLDecoder.decode(request.getURI().getRawQuery(), StandardCharsets.UTF_8);
                    assertThat(request.getURI().getPath()).isEqualTo("/search/issues");
                    assertThat(query).contains("q=author:octocat type:pr is:merged");
                })
                .andRespond(withSuccess("""
                        {"total_count": 1, "incomplete_results": false, "items": [
                          {"number": 607, "title": "Keep genai-service on WebMVC",
                           "html_url": "https://github.com/spring-petclinic/spring-petclinic-microservices/pull/607",
                           "repository_url": "https://api.github.com/repos/spring-petclinic/spring-petclinic-microservices",
                           "pull_request": {"merged_at": "2026-12-02T21:13:00Z"}}]}
                        """, MediaType.APPLICATION_JSON));

        PullRequestSearchResult result = client.searchMergedPullRequests("octocat");

        assertThat(result.totalCount()).isEqualTo(1);
        assertThat(result.items()).singleElement().satisfies(item -> {
            assertThat(item.repositoryFullName()).isEqualTo("spring-petclinic/spring-petclinic-microservices");
            assertThat(item.repositoryOwner()).isEqualTo("spring-petclinic");
            assertThat(item.mergedAt()).isEqualTo(Instant.parse("2026-12-02T21:13:00Z"));
        });
        server.verify();
    }
}
