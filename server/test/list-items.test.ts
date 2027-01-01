import { env } from "cloudflare:workers";
import { expect, it } from "vitest";
import { NEXT_SEQ } from "../src/items";
import { callTool } from "./call-tool";

/** 日を1つずつ進めながら、書いた順に入れる。 */
async function insert(...items: { id: string; state?: string; day?: number }[]) {
  await env.DB.batch(
    items.map(({ id, state = "box", day = 1 }) =>
      env.DB.prepare(
        `INSERT INTO items (id, source, title, title_key, line, note, state, was_started, created_at, updated_at, seq)
         VALUES (?1, 'share', '題', '題', '一言', 'ひみつのメモ', ?2, 1, ?3, ?3, ${NEXT_SEQ})`,
      ).bind(id, state, `2026-12-0${day}T00:00:00.000Z`),
    ),
  );
}

async function ids(args: object) {
  const { structuredContent } = await callTool("list_items", args);
  return (structuredContent as { items: { id: string }[] }).items.map(({ id }) => id);
}

it("決めた項目だけを返し、メモは返さない", async () => {
  await insert({ id: "a" });

  const result = await callTool("list_items", {});

  const items = [
    {
      id: "a",
      title: "題",
      line: "一言",
      field: null,
      size: null,
      source: "share",
      state: "box",
      wasStarted: true,
      updatedAt: "2026-12-01T00:00:00.000Z",
    },
  ];
  expect(result.structuredContent).toEqual({ items });
  expect(JSON.parse(result.content[0]?.text ?? "")).toEqual({ items });
  expect(JSON.stringify(result)).not.toContain("ひみつ");
});

it("変わった日時の新しい順に並ぶ", async () => {
  await insert({ id: "a", day: 2 }, { id: "b", day: 3 }, { id: "c", day: 1 }, { id: "d", day: 1 });

  expect(await ids({})).toEqual(["b", "a", "d", "c"]);
});

it("状態で絞れる", async () => {
  await insert({ id: "a", state: "box" }, { id: "b", state: "skipped" }, { id: "c", state: "done" });

  expect(await ids({ states: ["box", "skipped"] })).toEqual(["b", "a"]);
  expect(await ids({ states: ["building"] })).toEqual([]);
});

it("件数は、省けば200、多くても500", async () => {
  await insert(...Array.from({ length: 501 }, (_, i) => ({ id: `${i}` })));

  expect(await ids({})).toHaveLength(200);
  expect(await ids({ limit: 1 })).toHaveLength(1);
  expect(await ids({ limit: 500 })).toHaveLength(500);
});

it.each([{ limit: 501 }, { limit: 0 }, { states: ["unknown"] }, { states: [] }])(
  "決まりに合わない入力は誤りにする: %o",
  async (args) => {
    expect(await callTool("list_items", args)).toMatchObject({ isError: true });
  },
);
