import { env } from "cloudflare:workers";
import { expect, it } from "vitest";

/** 表と索引の定義。コメントと空白の違いは見ない。 */
async function schema(db: D1Database) {
  const { results } = await db
    .prepare("SELECT name, sql FROM sqlite_master WHERE tbl_name = 'items' AND sql IS NOT NULL ORDER BY name")
    .all<{ name: string; sql: string }>();
  return results.map(({ name, sql }) => [name, sql.replace(/--.*$/gm, "").replace(/\s+/g, "")]);
}

function insert(values: Record<string, string | number | null>) {
  const row = {
    id: "1",
    source: "claude",
    title: "題",
    title_key: "題",
    state: "proposed",
    created_at: "2026-12-25T00:00:00.000Z",
    updated_at: "2026-12-25T00:00:00.000Z",
    seq: 1,
    ...values,
  };
  const names = Object.keys(row);
  return env.DB.prepare(`INSERT INTO items (${names}) VALUES (${names.map(() => "?")})`)
    .bind(...Object.values(row))
    .run();
}

it("移行を全部当てると、詳細設計のSQLと同じ表と索引になる", async () => {
  await env.SPEC_DB.batch(env.SPEC_QUERIES.map((query) => env.SPEC_DB.prepare(query)));

  const actual = await schema(env.DB);
  expect(actual).toHaveLength(4);
  expect(actual).toEqual(await schema(env.SPEC_DB));
});

it("書かなかった項目には既定の値が入る", async () => {
  await insert({});

  expect(await env.DB.prepare("SELECT line, note, was_started, field FROM items").first()).toEqual({
    line: "",
    note: "",
    was_started: 0,
    field: null,
  });
});

it.each<Record<string, string>>([{ source: "web" }, { state: "unknown" }, { size: "year" }])(
  "決まりにない値は入らない: %o",
  async (values) => {
    await expect(insert(values)).rejects.toThrow("CHECK constraint failed");
  },
);

it("同じ番号は2つ入らない", async () => {
  await insert({});

  await expect(insert({ id: "2" })).rejects.toThrow("UNIQUE constraint failed: items.seq");
});
