import { spawn } from 'node:child_process';
import { readFile, writeFile } from 'node:fs/promises';
import { resolve } from 'node:path';

const frontend = process.cwd();
const portPath = resolve(frontend, '../data/systemos.port');
const proxyPath = resolve(frontend, '.runtime-proxy.conf.json');

let port;
try {
  port = (await readFile(portPath, 'utf8')).trim();
} catch {
  console.error('Spring Boot is not running yet. Start it from the project root with: ./gradlew bootRun');
  process.exit(1);
}

if (!/^\d+$/.test(port) || Number(port) < 1 || Number(port) > 65535) {
  console.error(`Invalid Spring Boot port in ${portPath}: ${port}`);
  process.exit(1);
}

await writeFile(proxyPath, JSON.stringify({ '/api': { target: `http://127.0.0.1:${port}`, secure: false, changeOrigin: true } }, null, 2));
console.log(`Proxying /api to Spring Boot on port ${port}`);

const cli = resolve(frontend, 'node_modules/@angular/cli/bin/ng.js');
const server = spawn(process.execPath, [cli, 'serve', '--host', '0.0.0.0', '--proxy-config', proxyPath], { stdio: 'inherit', cwd: frontend });
server.on('exit', code => process.exit(code ?? 1));
for (const signal of ['SIGINT', 'SIGTERM']) process.on(signal, () => server.kill(signal));
