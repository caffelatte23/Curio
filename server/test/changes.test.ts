import { env } from "cloudflare:workers";
import { expect, it } from "vitest";
import { callApi } from "./call-api";

const at = (second: number) => `2026-12-01T00:00:0${second}.000Z`;
const item = {
  id: "a",
  source: "share",
  title: "題",
  line: "一言",
  note: "",
  field: null,
  size: null,
  state: "box",
  wasStarted: false,
  createdAt: at(1),
  updatedAt: at(1),
};
const create = (values = {}) => ({ op: "create", item: { ...item, ...values } });
const update = (set: object, second: number, id = "a") => ({ op: "update", id, set, updatedAt: at(second) });

const post = (body: unknown) => callApi("/api/changes", { method: "POST", body: JSON.stringify(body) });
async function send(...changes: object[]) {
  const response = await post({ changes });
  expect(response.status).toBe(200);
  const { results } = await response.json<{ results: { id: string; result: string }[] }>();
  return results.map(({ id, result }) => `${id} ${result}`);
}
const rows = async () => (await env.DB.prepare("SELECT * FROM items ORDER BY seq").all()).results;
async function sync(after: number, limit = 500) {
  const response = await callApi(`/api/sync?after=${after}&limit=${limit}`);
  return response.json<{ items: { id: string; note: string }[]; lastSeq: number; hasMore: boolean }>();
}

it("作った案が、そのまま入る", async () => {
  expect(
    await send(create({ title: " Ｃｕｒｉｏ ", field: "CLI", size: "month", note: "メモ", wasStarted: true })),
  ).toEqual(["a applied"]);

  expect(await rows()).toEqual([
    {
      id: "a",
      source: "share",
      title: " Ｃｕｒｉｏ ",
      title_key: "curio",
      line: "一言",
      note: "メモ",
      field: "CLI",
      size: "month",
      details: null,
      state: "box",
      was_started: 1,
      duo_project_id: null,
      created_at: at(1),
      updated_at: at(1),
      seq: 1,
    },
  ]);
});

it("送った項目だけを変え、新しい番号にする", async () => {
  await send(create({ note: "前のメモ" }), create({ id: "b" }));

  expect(await send(update({ title: "新しい題　名", wasStarted: true, field: "CLI" }, 2))).toEqual(["a applied"]);

  expect((await rows())[1]).toMatchObject({
    id: "a",
    title: "新しい題　名",
    title_key: "新しい題 名",
    line: "一言",
    note: "前のメモ",
    field: "CLI",
    was_started: 1,
    created_at: at(1),
    updated_at: at(2),
    seq: 3,
  });
});

it("値をなしに戻せる", async () => {
  await send(create({ field: "CLI", size: "month" }), update({ field: null, size: null }, 2));

  expect(await rows()).toMatchObject([{ field: null, size: null }]);
});

it("古い変更は書かず、番号も変えない", async () => {
  await send(create({ updatedAt: at(5) }));

  expect(await send(update({ note: "古い" }, 4), update({ note: "同じ時刻" }, 5))).toEqual(["a stale", "a stale"]);
  expect(await rows()).toMatchObject([{ note: "", seq: 1 }]);
});

it("ない案は not_found にし、ほかの変更は書く", async () => {
  expect(await send(update({ note: "x" }, 2, "none"), create())).toEqual(["none not_found", "a applied"]);
});

it.each<[string, unknown]>([
  ["Claudeの案を作る", { changes: [create({ source: "claude" })] }],
  ["決まりにない状態", { changes: [update({ state: "unknown" }, 2)] }],
  ["決まりにない大きさ", { changes: [update({ size: "year" }, 2)] }],
  ["変えられない項目", { changes: [update({ source: "manual" }, 2)] }],
  ["変える項目がない", { changes: [update({}, 2)] }],
  ["題名が空", { changes: [create({ title: "" })] }],
  ["ミリ秒のない時刻", { changes: [create({ updatedAt: "2026-12-01T00:00:00Z" })] }],
  ["UTCでない時刻", { changes: [create({ updatedAt: "2026-12-01T00:00:00.000+09:00" })] }],
  ["知らない操作", { changes: [{ op: "delete", id: "a" }] }],
  ["変更がない", { changes: [] }],
  ["形が違う", null],
])("%sなら400で、一緒に送った変更も書かない", async (_, body) => {
  const changes = (body as { changes?: object[] } | null)?.changes;
  const response = await post(changes?.length ? { changes: [create({ id: "ok" }), ...changes] } : body);

  expect(response.status).toBe(400);
  expect(await rows()).toEqual([]);
});

it("JSONでなければ400", async () => {
  expect((await callApi("/api/changes", { method: "POST", body: "{" })).status).toBe(400);
});

it("100件は書け、101件は1件も書かずに413", async () => {
  const changes = Array.from({ length: 101 }, (_, i) => create({ id: `${i}` }));

  expect((await post({ changes })).status).toBe(413);
  expect(await rows()).toEqual([]);
  expect(await send(...changes.slice(1))).toHaveLength(100);
  expect(await rows()).toHaveLength(100);
});

it("同じ変更を2回送っても、1回送ったのと同じになる", async () => {
  const changes = [create(), update({ state: "started" }, 2), update({ state: "box", wasStarted: true }, 3)];
  await send(...changes);
  const once = await rows();

  expect(await send(...changes)).toEqual(["a duplicate", "a stale", "a stale"]);
  expect(await rows()).toEqual(once);
});

it("分けて受け取る途中で案が変わっても、取りこぼさない", async () => {
  const ids = ["a", "b", "c", "d", "e"];
  await send(...ids.map((id) => create({ id })));
  const phone = new Map<string, string>();
  let second = 2;
  let after = 0;
  for (let hasMore = true; hasMore; ) {
    const page = await sync(after, 2);
    for (const { id, note } of page.items) phone.set(id, note);
    ({ lastSeq: after, hasMore } = page);
    // 受け取った案と、まだの案を、続きを読む前に変える
    if (second < 4)
      await send(update({ note: `${second}` }, second, "a"), update({ note: `${second}` }, second++, "e"));
  }

  const server = (await rows()).map(({ id, note }) => [id, note]);
  expect([...phone].sort()).toEqual(server.sort());
  expect(phone.get("a")).toBe("3");
});

it("同時に送られても、受け取る番号は重ならない", async () => {
  await Promise.all(["a", "b", "c", "d"].map((id) => send(create({ id }), update({ note: "x" }, 2, id))));

  const { items, lastSeq } = await sync(0);
  expect(items.map(({ id }) => id).sort()).toEqual(["a", "b", "c", "d"]);
  expect(lastSeq).toBe(8);
});
