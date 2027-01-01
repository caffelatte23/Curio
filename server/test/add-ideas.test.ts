import { env } from "cloudflare:workers";
import { expect, it } from "vitest";
import { callTool, rpc } from "./call-tool";

const idea = { title: "APIの変更差分ウォッチャー", line: "使っているAPIの仕様の変化を毎朝まとめる" };
const addIdeas = async (...ideas: unknown[]) => (await callTool("add_ideas", { ideas })).structuredContent;
const rows = async () => (await env.DB.prepare("SELECT * FROM items ORDER BY seq").all()).results;

it("届いた案として、書いたとおりに入る", async () => {
  const full = { ...idea, field: "バックエンド", size: "weekend", learn: ["差分の取り方"], steps: ["APIを1つ決める"] };

  const result = await callTool("add_ideas", { ideas: [full] });

  const id = expect.stringMatching(/^[0-9A-HJKMNP-TV-Z]{26}$/);
  const added = { added: [{ id, title: idea.title }], rejected: [] };
  expect(result.structuredContent).toEqual(added);
  expect(JSON.parse(result.content[0]?.text ?? "")).toEqual(added);
  const time = expect.stringMatching(/^\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d\.\d{3}Z$/);
  expect(await rows()).toEqual([
    {
      id,
      source: "claude",
      title: idea.title,
      title_key: "apiの変更差分ウォッチャー",
      line: idea.line,
      note: "",
      field: "バックエンド",
      size: "weekend",
      details: '{"learn":["差分の取り方"],"steps":["APIを1つ決める"]}',
      state: "proposed",
      was_started: 0,
      duo_project_id: null,
      created_at: time,
      updated_at: time,
      seq: 1,
    },
  ]);
});

it("なくてもよい項目は、なしのまま入る", async () => {
  await addIdeas(idea);

  expect(await rows()).toMatchObject([{ field: null, size: null, details: null }]);
});

it("題名が重なる案は、見送った案とでも、同じ呼び出しの中でも弾く", async () => {
  await addIdeas({ ...idea, title: "Curio" });
  await env.DB.exec("UPDATE items SET state = 'skipped'");

  expect(await addIdeas({ ...idea, title: " ｃｕｒｉｏ " }, idea, idea)).toMatchObject({
    added: [{ title: idea.title }],
    rejected: [
      { title: "ｃｕｒｉｏ", reason: "duplicate" },
      { title: idea.title, reason: "duplicate" },
    ],
  });
  expect(await rows()).toHaveLength(2);
});

it("同時に呼ばれても、同じ題名は1つしか入らない", async () => {
  await Promise.all(Array.from({ length: 5 }, () => addIdeas(idea)));

  expect(await rows()).toHaveLength(1);
});

it.each<[string, unknown]>([
  ["題名が61字", { ...idea, title: "あ".repeat(61) }],
  ["題名が空白だけ", { ...idea, title: "　" }],
  ["題名がない", { line: idea.line }],
  ["一言が201字", { ...idea, line: "あ".repeat(201) }],
  ["一言がない", { title: idea.title }],
  ["決まりにない大きさ", { ...idea, size: "year" }],
  ["学べることが4つ", { ...idea, learn: ["1", "2", "3", "4"] }],
  ["手順が4つ", { ...idea, steps: ["1", "2", "3", "4"] }],
  ["案ではない", "案"],
])("%sの案だけを弾き、残りは入れる", async (_, bad) => {
  const good = { title: "よい案", line: "一言" };

  expect(await addIdeas(bad, good)).toMatchObject({
    added: [{ title: "よい案" }],
    rejected: [{ reason: "invalid" }],
  });
});

it("長さの上限ちょうどは入る", async () => {
  const longest = { title: "あ".repeat(60), line: "あ".repeat(200), learn: ["1", "2", "3"], steps: ["1", "2", "3"] };

  expect(await addIdeas(longest)).toMatchObject({ rejected: [] });
});

it.each([0, 11])("%i件なら、1件も入れずに誤りを返す", async (length) => {
  const ideas = Array.from({ length }, (_, i) => ({ ...idea, title: `案${i}` }));

  expect(await callTool("add_ideas", { ideas })).toMatchObject({ isError: true });
  expect(await rows()).toEqual([]);
});

it("10件は入る", async () => {
  await addIdeas(...Array.from({ length: 10 }, (_, i) => ({ ...idea, title: `案${i}` })));

  expect(await rows()).toHaveLength(10);
});

it("案の決まりが、ツールの説明に出る", async () => {
  const { tools } = await rpc<{ tools: { name: string; inputSchema: object }[] }>("tools/list");

  expect(tools.find(({ name }) => name === "add_ideas")?.inputSchema).toMatchObject({
    properties: {
      ideas: {
        minItems: 1,
        maxItems: 10,
        items: { required: ["title", "line"], properties: { title: { maxLength: 60 }, line: { maxLength: 200 } } },
      },
    },
  });
});
