import { readFileSync } from "node:fs";
import { cloudflareTest, readD1Migrations } from "@cloudflare/vitest-plugin";
import { defineConfig } from "vitest/config";

/** 詳細設計に書いたSQL。移行を全部当てた形と同じかをテストで比べる。 */
function specQueries() {
  const spec = readFileSync("../docs/spec.md", "utf8");
  const sql = /```sql\n(.*?)```/s.exec(spec)?.[1] ?? "";
  return sql
    .replace(/--.*$/gm, "")
    .split(";")
    .map((query) => query.trim())
    .filter(Boolean);
}

export default defineConfig({
  plugins: [
    cloudflareTest(async () => ({
      config: true,
      miniflare: {
        d1Databases: { SPEC_DB: "spec" },
        bindings: {
          MIGRATIONS: await readD1Migrations("migrations"),
          SPEC_QUERIES: specQueries(),
          ACCESS_ISSUER: "https://team.test/oidc/curio",
          ACCESS_CLIENT_ID: "access-client",
          ACCESS_CLIENT_SECRET: "access-secret",
          ALLOWED_EMAIL: "me@example.com",
          APP_TOKEN: "app-token",
        },
      },
    })),
  ],
  test: { setupFiles: ["./test/setup.ts"] },
});
