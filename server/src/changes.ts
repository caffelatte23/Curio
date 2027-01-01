import { z } from "zod";
import { NEXT_SEQ, Size, State, titleKey } from "./items";

const MAX_CHANGES = 100;

const id = z.string().min(1);
/** 文字列の順と時刻の順が同じになるよう、ミリ秒が3桁のUTCだけを受け取る。 */
const time = z.iso.datetime({ precision: 3 });
const editable = {
  title: z.string().min(1),
  line: z.string(),
  note: z.string(),
  field: z.string().nullable(),
  size: Size.nullable(),
  state: State,
  wasStarted: z.boolean(),
};

const Create = z.strictObject({
  op: z.literal("create"),
  item: z.strictObject({ id, source: z.enum(["share", "manual"]), ...editable, createdAt: time, updatedAt: time }),
});
const Update = z.strictObject({
  op: z.literal("update"),
  id,
  set: z
    .strictObject(editable)
    .partial()
    .refine((set) => Object.keys(set).length > 0),
  updatedAt: time,
});
const Body = z.object({ changes: z.array(z.discriminatedUnion("op", [Create, Update])).min(1) });

type Create = z.infer<typeof Create>;
type Update = z.infer<typeof Update>;
type Result = "applied" | "stale" | "not_found" | "duplicate";

/** アプリでの変更を、送られた順に書く。全部書けるか、1つも書かないかのどちらかになる。 */
export async function applyChanges(request: Request, db: D1Database): Promise<Response> {
  const json = await request.json<{ changes?: unknown }>().catch(() => null);
  if (Array.isArray(json?.changes) && json.changes.length > MAX_CHANGES) return new Response(null, { status: 413 });
  const body = Body.safeParse(json);
  if (!body.success) return new Response(null, { status: 400 });
  const { changes } = body.data;

  const ids = changes.map((change) => (change.op === "create" ? change.item.id : change.id));
  const written = await db.batch<{ id: string }>([
    ...changes.map((change) => (change.op === "create" ? create(db, change) : update(db, change))),
    db.prepare("SELECT id FROM items WHERE id IN (SELECT value FROM json_each(?))").bind(JSON.stringify(ids)),
  ]);
  // 案は消えないので、書いたあとにある案を見れば、古くて書かなかったのか、もともとないのかが分かる
  const existing = new Set(written.at(-1)?.results.map((row) => row.id));
  const results = changes.map(({ op }, i) => {
    const id = ids[i] as string;
    return { id, result: resultOf(op, written[i]?.meta.changes === 1, existing.has(id)) };
  });
  return Response.json({ results });
}

function resultOf(op: "create" | "update", applied: boolean, exists: boolean): Result {
  if (applied) return "applied";
  if (op === "create") return "duplicate";
  return exists ? "stale" : "not_found";
}

function create(db: D1Database, { item }: Create) {
  return db
    .prepare(
      `INSERT INTO items (id, source, title, title_key, line, note, field, size, state, was_started, created_at, updated_at, seq)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ${NEXT_SEQ}) ON CONFLICT (id) DO NOTHING`,
    )
    .bind(
      item.id,
      item.source,
      item.title,
      titleKey(item.title),
      item.line,
      item.note,
      item.field,
      item.size,
      item.state,
      item.wasStarted ? 1 : 0,
      item.createdAt,
      item.updatedAt,
    );
}

function update(db: D1Database, { id, set, updatedAt }: Update) {
  const { wasStarted, ...rest } = set;
  const columns: Record<string, string | number | null> = { ...rest };
  if (set.title !== undefined) columns.title_key = titleKey(set.title);
  if (wasStarted !== undefined) columns.was_started = wasStarted ? 1 : 0;
  // 列の名前は上の決まりにあるものだけなので、文に入れてもよい
  const assignments = Object.keys(columns).map((column) => `${column} = ?, `);
  return db
    .prepare(
      `UPDATE items SET ${assignments.join("")}updated_at = ?, seq = ${NEXT_SEQ} WHERE id = ? AND updated_at < ?`,
    )
    .bind(...Object.values(columns), updatedAt, id, updatedAt);
}
