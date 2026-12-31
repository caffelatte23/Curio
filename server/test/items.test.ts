import { env } from "cloudflare:workers";
import { describe, expect, it } from "vitest";
import { NEXT_SEQ, titleKey } from "../src/items";

describe("titleKey", () => {
  it.each([
    ["前後の空白", "  案の箱\n", "案の箱"],
    ["続いた空白", "API \t 差分", "api 差分"],
    ["全角の空白", "API　差分", "api 差分"],
    ["全角の英数字", "ＡＰＩ２", "api2"],
    ["半角のカタカナ", "ｱﾌﾟﾘ", "アプリ"],
    ["濁点を分けた書き方", "\u30ab\u3099", "\u30ac"],
    ["大文字", "Curio", "curio"],
  ])("%sの違いをなくす", (_, title, key) => {
    expect(titleKey(title)).toBe(key);
  });

  it("空白のあるなしは、別の題名とみなす", () => {
    expect(titleKey("API 差分")).not.toBe(titleKey("API差分"));
  });
});

describe("NEXT_SEQ", () => {
  const insert = (id: string) =>
    env.DB.prepare(
      `INSERT INTO items (id, source, title, title_key, state, created_at, updated_at, seq)
       VALUES (?, 'claude', '題', '題', 'proposed', '', '', ${NEXT_SEQ})`,
    ).bind(id);
  const update = (id: string) =>
    env.DB.prepare(`UPDATE items SET note = 'メモ', seq = ${NEXT_SEQ} WHERE id = ?`).bind(id);
  const seqs = async () => {
    const { results } = await env.DB.prepare("SELECT id, seq FROM items ORDER BY seq").all<{
      id: string;
      seq: number;
    }>();
    return results.map(({ id, seq }) => [id, seq]);
  };

  it("1から順に振る", async () => {
    await insert("a").run();
    await insert("b").run();

    expect(await seqs()).toEqual([
      ["a", 1],
      ["b", 2],
    ]);
  });

  it("変えた案は、いちばん新しい番号になる", async () => {
    await env.DB.batch([insert("a"), insert("b"), update("a"), update("a")]);

    expect(await seqs()).toEqual([
      ["b", 2],
      ["a", 4],
    ]);
  });

  it("同時に書いても重ならない", async () => {
    await Promise.all(Array.from({ length: 20 }, (_, i) => insert(`${i}`).run()));

    expect((await seqs()).map(([, seq]) => seq)).toEqual(Array.from({ length: 20 }, (_, i) => i + 1));
  });
});
