// Zero-dependency static server for the Angular production build.
// Serves the SPA root (dist/marketplace-frontend/browser/browser) with SPA
// fallback: any extension-less path that has no file returns index.html
// (Angular Router uses the Path strategy). Port: 4300 (E2E_PORT to override).
import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const here = path.dirname(fileURLToPath(import.meta.url));
const distRoot = path.resolve(here, '../dist/marketplace-frontend/browser/browser');
const port = Number(process.env.E2E_PORT || 4300);

const MIME = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'text/javascript; charset=utf-8',
  '.mjs': 'text/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.map': 'application/json; charset=utf-8',
  '.svg': 'image/svg+xml',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.gif': 'image/gif',
  '.ico': 'image/x-icon',
  '.woff': 'font/woff',
  '.woff2': 'font/woff2',
  '.txt': 'text/plain; charset=utf-8',
  '.webmanifest': 'application/manifest+json',
};

if (!fs.existsSync(distRoot)) {
  console.error(`[serve-dist] SPA root not found: ${distRoot}`);
  console.error('[serve-dist] Run "ng build --configuration production" first.');
  process.exit(1);
}

const server = http.createServer((req, res) => {
  let urlPath;
  try {
    urlPath = decodeURIComponent(new URL(req.url || '/', `http://localhost:${port}`).pathname);
  } catch {
    res.writeHead(400).end('Bad request');
    return;
  }

  const filePath = path.normalize(path.join(distRoot, urlPath));
  if (!filePath.startsWith(distRoot + path.sep) && filePath !== distRoot) {
    res.writeHead(403).end('Forbidden');
    return;
  }

  const exists = fs.existsSync(filePath) && fs.statSync(filePath).isFile();

  if (exists) {
    const ext = path.extname(filePath).toLowerCase();
    res.writeHead(200, { 'Content-Type': MIME[ext] || 'application/octet-stream' });
    fs.createReadStream(filePath).pipe(res);
    return;
  }

  // SPA fallback: non-asset paths without a file extension -> index.html.
  const ext = path.extname(urlPath).toLowerCase();
  if (!ext) {
    res.writeHead(200, { 'Content-Type': MIME['.html'] });
    fs.createReadStream(path.join(distRoot, 'index.html')).pipe(res);
    return;
  }

  res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
  res.end('Not found');
});

server.listen(port, () => {
  console.log(`[serve-dist] http://localhost:${port} -> ${distRoot}`);
});

export default server;
