import { Component, computed, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { HttpErrorResponse, httpResource } from '@angular/common/http';
import { DashboardSummary } from './dashboard-summary';

@Component({
  selector: 'app-root',
  imports: [DatePipe],
  templateUrl: './app.html',
})
export class App {
  /** Empty means "let the backend use its configured default user". */
  protected readonly username = signal('');

  protected readonly summary = httpResource<DashboardSummary>(() => {
    const username = this.username();
    return username ? { url: '/api/summary', params: { username } } : { url: '/api/summary' };
  });

  protected readonly errorMessage = computed(() => {
    const error = this.summary.error();
    if (!error) {
      return null;
    }
    if (error instanceof HttpErrorResponse && typeof error.error?.detail === 'string') {
      return error.error.detail as string;
    }
    return 'Could not load the dashboard. Is the backend running on port 8080?';
  });

  protected readonly maxLanguageCount = computed(() =>
    Math.max(1, ...(this.summary.value()?.languages.map((l) => l.repositories) ?? [])),
  );

  protected search(event: SubmitEvent, value: string): void {
    event.preventDefault();
    this.username.set(value.trim());
  }

  protected languageWidth(repositories: number): string {
    return `${Math.round((repositories / this.maxLanguageCount()) * 100)}%`;
  }
}
