import { env } from "cloudflare:workers";
import { expect, it } from "vitest";
import { NEXT_SEQ } from "../src/items";
import { callApi } from "./call-api";

interface Page {
  items: { id: string }[];
  lastSeq: number;
  hasMore: boolean;
}

const insert = (...ids: string[]) =>
  env.DB.batch(
    ids.map((id) =>
      env.DB.prepare(
        `INSERT INTO items (id, source, title, title_key, line, note, details, state, was_started, created_at, updated_at, seq)
         VALUES (?, 'claude', '題', '題', '一言', 'メモ', '{"learn":[],"steps":["1"]}', 'box', 1, 'c', 'u', ${NEXT_SEQ})`,
      ).bind(id),
    ),
  );
const sync = async (query = "") => (await callApi(`/api/sync${query}`)).json<Page>();
const summary = ({ items, ...rest }: Page) => ({ ids: items.map(({ id }) => id), ...rest });

it("案を、アプリが使う名前で全部返す", async () => {
  await insert("a");

  expect(await sync()).toEqual({
    items: [
      {
        id: "a",
        source: "claude",
        title: "題",
        line: "一言",
        note: "メモ",
        field: null,
        size: null,
        details: '{"learn":[],"steps":["1"]}',
        state: "box",
        wasStarted: true,
        duoProjectId: null,
        createdAt: "c",
        updatedAt: "u",
        seq: 1,
      },
    ],
    lastSeq: 1,
    hasMore: false,
  });
});

it("番号の小さい順に分けて返し、続きがあるかを知らせる", async () => {
  await insert("c", "b", "a");

  expect(summary(await sync("?limit=2"))).toEqual({ ids: ["c", "b"], lastSeq: 2, hasMore: true });
  expect(summary(await sync("?after=2&limit=2"))).toEqual({ ids: ["a"], lastSeq: 3, hasMore: false });
  expect(summary(await sync("?after=1&limit=2"))).toEqual({ ids: ["b", "a"], lastSeq: 3, hasMore: false });
});

it("新しいものがなければ、番号は進まない", async () => {
  await insert("a");

  expect(await sync("?after=1")).toEqual({ items: [], lastSeq: 1, hasMore: false });
});

it.each(["?after=-1", "?after=x", "?after=1.5", "?limit=0", "?limit=501"])("%sは400", async (query) => {
  expect((await callApi(`/api/sync${query}`)).status).toBe(400);
});
