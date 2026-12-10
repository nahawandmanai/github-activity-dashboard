package io.github.nahawandmanai.dashboard.web;

import java.util.regex.Pattern;

import io.github.nahawandmanai.dashboard.summary.DashboardSummary;
import io.github.nahawandmanai.dashboard.summary.SummaryService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class SummaryController {

    /** GitHub usernames: alphanumeric or single hyphens, up to 39 characters. */
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9](?:[A-Za-z0-9]|-(?=[A-Za-z0-9])){0,38}$");

    private final SummaryService summaryService;

    private final String defaultUsername;

    public SummaryController(SummaryService summaryService,
                             @Value("${github.default-username:nahawandmanai}") String defaultUsername) {
        this.summaryService = summaryService;
        this.defaultUsername = defaultUsername;
    }

    /**
     * GET /api/summary?username=octocat — profile, stats, open source contributions, languages and
     * top repositories. Without a username, the configured default user is shown.
     */
    @GetMapping("/summary")
    public DashboardSummary summary(@RequestParam(required = false) String username) {
        String login = (username == null || username.isBlank()) ? defaultUsername : username.trim();
        if (!USERNAME.matcher(login).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid GitHub username: " + login);
        }
        return summaryService.getSummary(login);
    }
}
