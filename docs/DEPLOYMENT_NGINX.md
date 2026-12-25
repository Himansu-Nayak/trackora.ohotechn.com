# TRACKORA — Isolated Deployment & Nginx Proposal (PHASE E/F/G/J)

## 1. Release Source
Because `origin/main` only holds `b2e7bf3 first commit` (README-only), the verified local `frontend/` release will be packaged into a clean release tarball (excluding `node_modules/` and `.next/`) and uploaded via `scp` to `/opt/trackora/frontend/releases/<timestamp>/`, built on the VPS (`npm ci && npm run build`), and linked via `/opt/trackora/frontend/current`.

## 2. Isolated Service (`trackora-frontend.service`)
- Dedicated non-root system user: `trackora`
- Protected env file: `/opt/trackora/shared/frontend.env` (`NODE_ENV=production`, `PORT=3100`, `HOSTNAME=127.0.0.1`, permissions `0640` `root:trackora`)
- `ExecStart=/usr/bin/npm run start -- --hostname 127.0.0.1 --port 3100`

## 3. Isolated Nginx Virtual Host (`/etc/nginx/sites-available/trackora.ohotechn.com`)
- `server_name trackora.ohotechn.com;`
- Proxies `/` to `http://127.0.0.1:3100` with `Host`, `X-Real-IP`, `X-Forwarded-For`, `X-Forwarded-Proto`, HTTP/1.1, and WebSocket upgrade headers.
- Tested with `sudo nginx -t` before graceful `sudo systemctl reload nginx`.
- **Zero modifications** to `ohotechn.com`, `api.ohotechn.com`, `heroineev.com`, or `mect.org.in`.

## 4. SSL (`certbot --nginx`)
- After HTTP routing is verified, issue Let's Encrypt certificate for `trackora.ohotechn.com` using `sudo certbot --nginx -d trackora.ohotechn.com --redirect --non-interactive` (matching existing Certbot Nginx workflow).
