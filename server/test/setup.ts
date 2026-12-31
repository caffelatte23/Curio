import { applyD1Migrations, type D1Migration } from "cloudflare:test";
import { env } from "cloudflare:workers";
import { beforeEach } from "vitest";

declare global {
  namespace Cloudflare {
    // vitest.config.ts で足す、テストだけのもの
    interface Env {
      MIGRATIONS: D1Migration[];
      SPEC_DB: D1Database;
      SPEC_QUERIES: string[];
    }
  }
}

await applyD1Migrations(env.DB, env.MIGRATIONS);

// 中身はファイルの中で持ち越されるので、テストごとに空にする
beforeEach(async () => {
  await env.DB.exec("DELETE FROM items");
  const { keys } = await env.OAUTH_KV.list();
  await Promise.all(keys.map(({ name }) => env.OAUTH_KV.delete(name)));
});
