import { bindings, defineConfig } from "cf/config";

export default defineConfig({
  worker: {
    name: "curio",
    entrypoint: "src/index.ts",
    compatibilityDate: "2026-12-17",
    compatibilityFlags: ["nodejs_compat"],
    observability: { enabled: true },
    env: {
      // id は書かない。D1は名前で見つかり、KVは最初のデプロイで作られる
      DB: bindings.d1({ name: "curio" }),
      OAUTH_KV: bindings.kv(),
      ACCESS_ISSUER: bindings.secret(),
      ACCESS_CLIENT_ID: bindings.secret(),
      ACCESS_CLIENT_SECRET: bindings.secret(),
      ALLOWED_EMAIL: bindings.secret(),
      APP_TOKEN: bindings.secret(),
    },
  },
});
