import { provideHttpClient } from '@angular/common/http';
import { bootstrapApplication } from '@angular/platform-browser';
import { AppComponent } from './os/app.component';

bootstrapApplication(AppComponent, { providers: [provideHttpClient()] })
  .then(() => {
    if ('serviceWorker' in navigator && (location.protocol === 'https:' || location.hostname === 'localhost')) {
      window.addEventListener('load', () => navigator.serviceWorker.register('/sw.js').catch((error: unknown) => console.warn('PWA offline support could not be enabled', error)));
    }
  })
  .catch((error: unknown) => console.error(error));
