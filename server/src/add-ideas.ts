import type { McpServer } from "@modelcontextprotocol/server";
import { z } from "zod";
import { NEXT_SEQ, titleKey } from "./items";
import { newUlid } from "./ulid";

const text = z.string().trim().min(1);
const list = z.array(text).max(3).optional();

const Idea = z.object({
  title: text.max(60).describe("題名。60字まで"),
  line: text.max(200).describe("何を作るかの一言。200字まで"),
  field: text.optional().describe("分野。できれば CLI・バックエンド・モバイル・生活・デザイン のどれか"),
  size: z.enum(["weekend", "two_weekends", "month"]).optional().describe("かかる長さ。週末1回・週末2回・1か月"),
  learn: list.describe("作ると学べること。3つまで"),
  steps: list.describe("最初の手順。3つまで"),
});

const { $schema: _, ...ideaShape } = z.toJSONSchema(Idea, { io: "input" });

const inputSchema = z.object({
  // 決まりに合わない案だけを弾き、残りは入れる。形は相手に伝えるだけにし、1件ずつ自分で調べる
  ideas: z.array(z.unknown().meta(ideaShape)).min(1).max(10),
});

const outputSchema = z.object({
  added: z.array(z.object({ id: z.string(), title: z.string() })),
  rejected: z.array(z.object({ title: z.string(), reason: z.enum(["duplicate", "invalid"]) })),
});

type Result = z.infer<typeof outputSchema>;

export function registerAddIdeas(server: McpServer, db: D1Database) {
  server.registerTool(
    "add_ideas",
    {
      title: "案を入れる",
      description:
        "作るものの案を、本人の「届いた案」に入れる。新しい案を出す前に list_items を呼び、同じ案を避け、採用と見送りの傾向を見ること。1回に1〜10件。同じ題名の案がすでにあれば duplicate、長さや値が決まりに合わなければ invalid として弾き、残りは入れる。",
      inputSchema,
      outputSchema,
      annotations: { readOnlyHint: false, destructiveHint: false, idempotentHint: true, openWorldHint: false },
    },
    async ({ ideas }) => {
      const result = await addIdeas(db, ideas, new Date());
      return { content: [{ type: "text", text: JSON.stringify(result) }], structuredContent: result };
    },
  );
}

async function addIdeas(db: D1Database, ideas: unknown[], now: Date): Promise<Result> {
  const result: Result = { added: [], rejected: [] };
  const valid = ideas.flatMap((value) => {
    const { data } = Idea.safeParse(value);
    if (data) return [{ id: newUlid(now), ...data }];
    result.rejected.push({ title: givenTitle(value), reason: "invalid" });
    return [];
  });
  if (valid.length === 0) return result;

  const written = await db.batch(valid.map((idea) => insertIfNew(db, idea, now.toISOString())));
  valid.forEach(({ id, title }, i) => {
    if (written[i]?.meta.changes) result.added.push({ id, title });
    else result.rejected.push({ title, reason: "duplicate" });
  });
  return result;
}

/** 題名の重なりを、書き込みと同じ文の中で調べる。同じ呼び出しの中の重なりも、同時の呼び出しも見つかる。 */
function insertIfNew(db: D1Database, idea: z.infer<typeof Idea> & { id: string }, now: string) {
  const { id, title, line, field, size, learn, steps } = idea;
  const details = learn || steps ? JSON.stringify({ learn: learn ?? [], steps: steps ?? [] }) : null;
  return db
    .prepare(
      `INSERT INTO items (id, source, title, title_key, line, field, size, details, state, created_at, updated_at, seq)
       SELECT ?1, 'claude', ?2, ?3, ?4, ?5, ?6, ?7, 'proposed', ?8, ?8, ${NEXT_SEQ}
       WHERE NOT EXISTS (SELECT 1 FROM items WHERE title_key = ?3)`,
    )
    .bind(id, title, titleKey(title), line, field ?? null, size ?? null, details, now);
}

function givenTitle(value: unknown) {
  const title = typeof value === "object" && value !== null && "title" in value ? value.title : undefined;
  return typeof title === "string" ? title : "";
}
