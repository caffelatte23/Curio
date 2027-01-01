import { applyChanges } from "./changes";
import { readSync } from "./sync";

/** アプリ用の窓口。トークンが合わなければ、どのパスでも401だけを返す。 */
export async function handleApi(request: Request, env: Pick<Env, "APP_TOKEN" | "DB">): Promise<Response> {
  if (!(await hasAppToken(request, env.APP_TOKEN))) {
    return new Response(null, { status: 401, headers: { "WWW-Authenticate": "Bearer" } });
  }
  const { pathname, searchParams } = new URL(request.url);
  switch (`${request.method} ${pathname}`) {
    case "GET /api/sync":
      return readSync(searchParams, env.DB);
    case "POST /api/changes":
      return applyChanges(request, env.DB);
    default:
      return new Response(null, { status: 404 });
  }
}

async function hasAppToken(request: Request, appToken: string) {
  const given = /^Bearer (.+)$/i.exec(request.headers.get("Authorization") ?? "")?.[1];
  if (!given || !appToken) return false;
  // 長さの違いも時間に出ないよう、ハッシュにしてから比べる
  const [a, b] = await Promise.all([digest(given), digest(appToken)]);
  return crypto.subtle.timingSafeEqual(a, b);
}

function digest(text: string) {
  return crypto.subtle.digest("SHA-256", new TextEncoder().encode(text));
}
