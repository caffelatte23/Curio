import type { McpServer } from "@modelcontextprotocol/server";
import { z } from "zod";

const State = z.enum(["proposed", "skipped", "box", "started", "designing", "building", "done"]);

const inputSchema = z.object({
  states: z
    .array(State)
    .min(1)
    .optional()
    .describe(
      "この状態の案だけにする。省くと全部。proposed は届いたまま、skipped は見送り、box は箱、started は着手、designing は設計中、building は実装中、done は形になった",
    ),
  limit: z.int().min(1).max(500).default(200).describe("返す件数の上限"),
});

const Item = z.object({
  id: z.string(),
  title: z.string(),
  line: z.string(),
  field: z.string().nullable(),
  size: z.string().nullable(),
  source: z.string(),
  state: State,
  wasStarted: z.boolean(),
  updatedAt: z.string(),
});

const outputSchema = z.object({ items: z.array(Item) });

export function registerListItems(server: McpServer, db: D1Database) {
  server.registerTool(
    "list_items",
    {
      title: "案の一覧を読む",
      description:
        "これまでの案を、変わった日時の新しい順に返す。採用した案と見送った案の傾向を知り、同じ案を避けるために使う。",
      inputSchema,
      outputSchema,
      annotations: { readOnlyHint: true, openWorldHint: false },
    },
    async ({ states, limit }) => {
      const result = { items: await listItems(db, states ?? State.options, limit) };
      return { content: [{ type: "text", text: JSON.stringify(result) }], structuredContent: result };
    },
  );
}

/** メモ（note）は自分だけのものなので、列ごと読まない。 */
async function listItems(db: D1Database, states: string[], limit: number): Promise<z.infer<typeof Item>[]> {
  const { results } = await db
    .prepare(
      `SELECT id, title, line, field, size, source, state, was_started AS wasStarted, updated_at AS updatedAt
       FROM items WHERE state IN (SELECT value FROM json_each(?)) ORDER BY updated_at DESC, seq DESC LIMIT ?`,
    )
    .bind(JSON.stringify(states), limit)
    .all<Omit<z.infer<typeof Item>, "wasStarted"> & { wasStarted: number }>();
  return results.map((row) => ({ ...row, wasStarted: row.wasStarted === 1 }));
}
