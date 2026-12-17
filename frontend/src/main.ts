import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig } from './app/app.config';
import { App } from './app/app';

bootstrapApplication(App, appConfig)
  .catch((err: unknown) => {
    // Angular may not have started, so report bootstrap errors to the browser.
    reportError(err);
  });
