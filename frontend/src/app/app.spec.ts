import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { App } from './app';
import { DashboardSummary } from './dashboard-summary';

const summary: DashboardSummary = {
  profile: {
    login: 'octocat',
    name: 'The Octocat',
    bio: null,
    location: 'Tunis',
    blog: null,
    avatarUrl: null,
    htmlUrl: 'https://github.com/octocat',
  },
  stats: {
    publicRepos: 8,
    followers: 7,
    following: 28,
    mergedPullRequests: 11,
    externalContributions: 1,
    contributedRepositories: 1,
  },
  contributions: [
    {
      repository: 'spring-petclinic/spring-petclinic-microservices',
      repositoryUrl: 'https://github.com/spring-petclinic/spring-petclinic-microservices',
      number: 607,
      title: 'Keep genai-service on WebMVC',
      url: 'https://github.com/spring-petclinic/spring-petclinic-microservices/pull/607',
      mergedAt: '2026-12-02T21:13:00Z',
    },
  ],
  languages: [{ language: 'Java', repositories: 3 }],
  topRepositories: [],
};

describe('App', () => {
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('loads the default user and shows their contributions', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();

    http.expectOne('/api/summary').flush(summary);
    await fixture.whenStable();

    const page = fixture.nativeElement as HTMLElement;
    expect(page.querySelector('.profile h2')?.textContent).toContain('The Octocat');
    expect(page.querySelector('table')?.textContent).toContain('#607 Keep genai-service on WebMVC');
  });

  it('searches for another user', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    http.expectOne('/api/summary').flush(summary);
    await fixture.whenStable();

    const page = fixture.nativeElement as HTMLElement;
    const input = page.querySelector('input') as HTMLInputElement;
    input.value = 'torvalds';
    page.querySelector('form')?.dispatchEvent(new SubmitEvent('submit', { cancelable: true }));
    fixture.detectChanges();

    const request = http.expectOne((req) => req.url === '/api/summary');
    expect(request.request.params.get('username')).toBe('torvalds');
    request.flush(summary);
    await fixture.whenStable();
  });

  it('shows the problem detail returned by the backend', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();

    http
      .expectOne('/api/summary')
      .flush({ detail: 'This GitHub user does not exist.' }, { status: 404, statusText: 'Not Found' });
    await fixture.whenStable();

    const alert = (fixture.nativeElement as HTMLElement).querySelector('[role="alert"]');
    expect(alert?.textContent).toContain('This GitHub user does not exist.');
  });
});
