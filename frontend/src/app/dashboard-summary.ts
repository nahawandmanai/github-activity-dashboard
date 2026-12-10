/** Shape of GET /api/summary, mirroring the backend's DashboardSummary record. */
export interface DashboardSummary {
  profile: Profile;
  stats: Stats;
  contributions: Contribution[];
  languages: LanguageCount[];
  topRepositories: Repository[];
}

export interface Profile {
  login: string;
  name: string | null;
  bio: string | null;
  location: string | null;
  blog: string | null;
  avatarUrl: string | null;
  htmlUrl: string;
}

export interface Stats {
  publicRepos: number;
  followers: number;
  following: number;
  mergedPullRequests: number;
  externalContributions: number;
  contributedRepositories: number;
}

export interface Contribution {
  repository: string;
  repositoryUrl: string;
  number: number;
  title: string;
  url: string;
  mergedAt: string | null;
}

export interface LanguageCount {
  language: string;
  repositories: number;
}

export interface Repository {
  name: string;
  url: string;
  description: string | null;
  language: string | null;
  stars: number;
  forks: number;
  pushedAt: string | null;
}
