import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
import react from '@vitejs/plugin-react';
import { defineConfig, loadEnv } from 'vite';

export default defineConfig(({ mode }) => {
  // Set BACKEND_URL in frontend/.env.local if the backend is not on port 8080.
  const env = loadEnv(mode, process.cwd(), '');
  const backendUrl = env.BACKEND_URL || 'http://localhost:8080';

  return {
    plugins: [react()],
    server: {
      port: 5173,
      // The browser calls /api on the frontend, and Vite passes it on to Spring Boot.
      // That avoids CORS problems. nginx.conf does the same job in Docker.
      proxy: { '/api': backendUrl },
    },
    preview: {
      proxy: { '/api': backendUrl },
    },
  };
});
