// Pages supplies the API URL in a public configuration file during the build.
const settings = globalThis as typeof globalThis & { gradeCompassApiUrl?: string };

export const environment = {
  production: true,
  apiUrl: settings.gradeCompassApiUrl ?? 'http://localhost:8080',
};
