import { defineConfig } from "cf/config";

export default defineConfig({
  worker: {
    name: "curio",
    entrypoint: "src/index.ts",
    compatibilityDate: "2026-12-17",
    compatibilityFlags: ["nodejs_compat"],
    observability: { enabled: true },
  },
});
