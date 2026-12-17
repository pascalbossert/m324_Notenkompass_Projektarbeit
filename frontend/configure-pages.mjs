import { copyFile, writeFile } from 'node:fs/promises';

const output = new URL('./dist/frontend/browser/', import.meta.url);
const api = new URL(process.env.BACKEND_API_URL);
if (api.protocol !== 'https:' || api.username || api.password || api.search || api.hash) {
  throw new Error('BACKEND_API_URL must be an HTTPS base URL without credentials, query or fragment.');
}

// The browser reads this public setting before Angular starts.
const url = api.href.replace(/\/$/, '');
await writeFile(new URL('api-config.js', output), `window.gradeCompassApiUrl = ${JSON.stringify(url)};\n`);
// GitHub Pages serves this file when a copied Angular route is opened directly.
await copyFile(new URL('index.html', output), new URL('404.html', output));
