# GitHub Activity Dashboard

[![CI](https://github.com/nahawandmanai/github-activity-dashboard/actions/workflows/ci.yml/badge.svg)](https://github.com/nahawandmanai/github-activity-dashboard/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-6DB33F?logo=springboot&logoColor=white)
![Angular](https://img.shields.io/badge/Angular-22-DD0031?logo=angular&logoColor=white)
![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)

A full-stack integration with the **GitHub REST API**: a Spring Boot backend collects a developer's
profile, repositories and merged open source pull requests, and an Angular dashboard displays them.

It answers the question a recruiter or maintainer usually asks: *what has this developer actually
contributed, and where?*

## Features

- **Open source contributions**: merged pull requests to repositories the user doesn't own, newest first
- **Stats**: merged PRs, open source PRs, projects contributed to, public repositories, followers
- **Languages**: main language of each of the user's own (non-fork) repositories
- **Top repositories**: most starred, then most recently updated
- **Search any GitHub user** from the dashboard
- **Caching** (Caffeine, 10 minutes) to stay within GitHub's rate limits
- **Clear errors**: unknown user, rate limit reached and GitHub unavailable are returned as
  [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) problem details and shown in the UI

## Tech stack

| Layer    | Technologies |
|----------|--------------|
| Backend  | Java 17, Spring Boot 4.2, Spring MVC, `RestClient`, Spring Cache + Caffeine, Actuator |
| Frontend | Angular 22 (standalone components, signals, `httpResource`), TypeScript |
| Tests    | JUnit 5, Mockito, `MockRestServiceServer`, `@WebMvcTest`, Vitest |
| CI       | GitHub Actions |

## GitHub API endpoints used

| Endpoint | Purpose |
|----------|---------|
| `GET /users/{username}` | Profile and follower counts |
| `GET /users/{username}/repos?type=owner&sort=pushed` | The user's own repositories |
| `GET /search/issues?q=author:{username} type:pr is:merged` | Merged pull requests across GitHub |

Requests use the `application/vnd.github+json` media type and the `2022-11-28` API version. A
dedicated `RestClient` bean is built from a copy of Spring Boot's `RestClient.Builder`, so the
GitHub base URL and headers never leak into other HTTP clients.

## Getting started

### Prerequisites

- Java 17+
- Node.js 22+

### 1. Backend (port 8080)

```bash
cd backend
./mvnw spring-boot:run
```

Optional environment variables:

| Variable | Default | Description |
|----------|---------|-------------|
| `GITHUB_TOKEN` | *(none)* | Personal access token: raises the rate limit from 60 to 5,000 requests/hour. No scopes are needed for public data. |
| `GITHUB_USERNAME` | `nahawandmanai` | User shown when no username is given |

```bash
GITHUB_TOKEN=ghp_xxx ./mvnw spring-boot:run
```

### 2. Frontend (port 4200)

```bash
cd frontend
npm install
npm start
```

Open http://localhost:4200. The dev server proxies `/api` to the backend (`proxy.conf.json`).

## API

`GET /api/summary?username={username}`

```json
{
  "profile": { "login": "nahawandmanai", "name": "Nahawand Manai", "avatarUrl": "…", "htmlUrl": "…" },
  "stats": { "mergedPullRequests": 11, "externalContributions": 2, "contributedRepositories": 2, "publicRepos": 12, "followers": 7, "following": 28 },
  "contributions": [
    { "repository": "spring-petclinic/spring-petclinic-microservices", "number": 607, "title": "…", "url": "…", "mergedAt": "2026-12-02T21:13:00Z" }
  ],
  "languages": [{ "language": "Java", "repositories": 5 }],
  "topRepositories": [{ "name": "…", "stars": 2, "language": "TypeScript" }]
}
```

| Status | When |
|--------|------|
| `400` | Invalid GitHub username |
| `404` | The GitHub user doesn't exist |
| `503` | GitHub rate limit reached (set `GITHUB_TOKEN`) |
| `502` | GitHub API unreachable or failing |

## Running the tests

```bash
cd backend && ./mvnw test
cd frontend && npx ng test --watch=false
```

## Project structure

```
backend/
  src/main/java/io/github/nahawandmanai/dashboard/
    github/    GitHub REST API client, RestClient configuration, API models
    summary/   Aggregation logic (contributions, languages, top repositories) + cache
    web/       REST controller and error handling
frontend/
  src/app/     Dashboard component, API types
```

## License

[MIT](LICENSE)
