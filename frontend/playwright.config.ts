import { defineConfig } from '@playwright/test';
import path from 'node:path';

/**
 * E2E config — serves the Angular production build (dist/.../browser/browser)
 * on port 4300 via a zero-dependency static server with SPA fallback, and
 * mocks the backend API (http://localhost:8080) in the browser.
 * Only Chromium is installed in this environment.
 */
export default defineConfig({
  testDir: './e2e',
  testMatch: /.*\.spec\.ts$/,
  fullyParallel: true,
  forbidOnly: !!process.env.CI,
  retries: process.env.CI ? 2 : 1,
  workers: 2,
  timeout: 60_000,
  expect: { timeout: 10_000 },
  reporter: [
    ['list'],
    ['html', { open: 'never', outputFolder: 'playwright-report' }],
  ],
  outputDir: path.join(__dirname, 'test-results'),
  use: {
    baseURL: 'http://localhost:4300',
    trace: 'retain-on-failure',
    screenshot: 'only-on-failure',
    video: 'retain-on-failure',
  },
  projects: [
    { name: 'chromium', use: { browserName: 'chromium', viewport: { width: 1366, height: 768 } } },
    { name: 'chromium-mobile', use: { browserName: 'chromium', viewport: { width: 375, height: 667 } } },
  ],
  webServer: {
    command: 'node e2e/serve-dist.mjs',
    url: 'http://localhost:4300',
    timeout: 60_000,
    reuseExistingServer: !process.env.CI,
  },
});
