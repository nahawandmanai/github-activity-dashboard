package io.github.nahawandmanai.dashboard.web;

import java.nio.charset.StandardCharsets;
import java.util.List;

import io.github.nahawandmanai.dashboard.summary.DashboardSummary;
import io.github.nahawandmanai.dashboard.summary.SummaryService;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.HttpClientErrorException;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SummaryController.class)
class SummaryControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    SummaryService summaryService;

    @Test
    void returnsSummaryForRequestedUser() throws Exception {
        given(summaryService.getSummary("octocat")).willReturn(summary("octocat"));

        mvc.perform(get("/api/summary").param("username", "octocat"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profile.login").value("octocat"))
                .andExpect(jsonPath("$.stats.externalContributions").value(2));
    }

    @Test
    void usesDefaultUserWhenNoneIsGiven() throws Exception {
        given(summaryService.getSummary("nahawandmanai")).willReturn(summary("nahawandmanai"));

        mvc.perform(get("/api/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profile.login").value("nahawandmanai"));
    }

    @Test
    void rejectsInvalidUsername() throws Exception {
        mvc.perform(get("/api/summary").param("username", "not a user!"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void mapsUnknownGitHubUserToNotFound() throws Exception {
        given(summaryService.getSummary("ghost-user")).willThrow(HttpClientErrorException.create(
                HttpStatus.NOT_FOUND, "Not Found", new HttpHeaders(), new byte[0], StandardCharsets.UTF_8));

        mvc.perform(get("/api/summary").param("username", "ghost-user"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("This GitHub user does not exist."));
    }

    @Test
    void mapsRateLimitToServiceUnavailable() throws Exception {
        given(summaryService.getSummary("octocat")).willThrow(HttpClientErrorException.create(
                HttpStatus.FORBIDDEN, "rate limit exceeded", new HttpHeaders(), new byte[0], StandardCharsets.UTF_8));

        mvc.perform(get("/api/summary").param("username", "octocat"))
                .andExpect(status().isServiceUnavailable());
    }

    private static DashboardSummary summary(String login) {
        return new DashboardSummary(
                new DashboardSummary.Profile(login, null, null, null, null, null, "https://github.com/" + login),
                new DashboardSummary.Stats(4, 7, 28, 11, 2, 2),
                List.of(), List.of(), List.of());
    }
}
