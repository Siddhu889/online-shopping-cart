import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// React calls /api on its own origin. Vite forwards these requests to Spring Boot.
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      "/api": {
        target: process.env.BACKEND_URL || "http://localhost:8080",
        changeOrigin: true,
      },
    },
  },
});
