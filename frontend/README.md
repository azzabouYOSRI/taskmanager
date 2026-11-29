# Dayframe UI

A mobile-friendly Angular PWA for the System OS life scrum.

## Run locally

1. Start the Spring Boot app from the project root: `./gradlew bootRun` (Spring chooses an available port and writes it to `data/systemos.port`).
2. In `frontend/`, install packages with `npm install`.
3. Start Angular with `npm start` and open `http://localhost:4200`.

The Angular dev server reads `data/systemos.port` and proxies `/api` requests to the selected Spring port, so the API does not need separate CORS configuration. It listens on all network interfaces so another device on the same Wi-Fi can reach it. Requires Node.js 22.12+ for the Angular 21 toolchain.

## Install on iPhone

The app has a web app manifest, iPhone home-screen icon, standalone display mode, and an offline-cached app shell. Service workers and PWA installation require a **secure HTTPS origin** (except `localhost`). The development server is HTTP, so a phone can open it on the same Wi-Fi for a responsive preview, but that address is not the installable PWA setup. For Home Screen installation, serve the built app over HTTPS and make `/api` reach the Spring server from that same origin.

On iPhone, open the HTTPS app address in Safari, tap **Share**, then **Add to Home Screen**. Launch it from the new Dayframe icon for the standalone view. The app shell can open offline after its first online visit; task data and writes still need the Spring API connection.

The UI includes Today, Inbox, This week, and Completed views; task capture, planning, postponing, completing, dropping and reopening; and daily floor/check-in interactions.
