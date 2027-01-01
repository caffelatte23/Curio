import { z } from "zod";

const Query = z.object({
  after: z.coerce.number().int().min(0).default(0),
  limit: z.coerce.number().int().min(1).max(500).default(500),
});

interface Row {
  wasStarted: number;
  seq: number;
}

/** 番号が after より大きい案を、番号の小さい順に返す。変えた案は新しい番号になるので、ここにもう一度出る。 */
export async function readSync(params: URLSearchParams, db: D1Database): Promise<Response> {
  const query = Query.safeParse(Object.fromEntries(params));
  if (!query.success) return new Response(null, { status: 400 });
  const { after, limit } = query.data;

  // 1件多く読み、続きがあるかを見る
  const { results } = await db
    .prepare(
      `SELECT id, source, title, line, note, field, size, details, state, was_started AS wasStarted,
              duo_project_id AS duoProjectId, created_at AS createdAt, updated_at AS updatedAt, seq
       FROM items WHERE seq > ? ORDER BY seq LIMIT ?`,
    )
    .bind(after, limit + 1)
    .all<Row>();
  const items = results.slice(0, limit).map((row) => ({ ...row, wasStarted: row.wasStarted === 1 }));
  return Response.json({ items, lastSeq: items.at(-1)?.seq ?? after, hasMore: results.length > limit });
}
