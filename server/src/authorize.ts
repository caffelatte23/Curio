import {
  AuthorizationError,
  authorizationErrorRedirect,
  type ConsentDescription,
  type OAuthHelpers,
} from "@cloudflare/workers-oauth-provider";
import { type LoginSecrets, loggedInEmail, loginUrl, newLoginSecrets } from "./access";

export type OAuthEnv = Env & { OAUTH_PROVIDER: OAuthHelpers };

/** /mcp の処理に渡す、ログインした人の情報。 */
export interface Props {
  email: string;
}

export function isOwner(env: Pick<Env, "ALLOWED_EMAIL">, email: unknown): email is string {
  // 設定を忘れたときに、空どうしで通さない
  return typeof email === "string" && email !== "" && email.toLowerCase() === env.ALLOWED_EMAIL?.toLowerCase();
}

/** 承認画面と、Accessでのログイン。ほかのOAuthの窓口はライブラリが受け持つ。 */
export async function handleAuthorize(request: Request, env: OAuthEnv): Promise<Response> {
  const { pathname } = new URL(request.url);
  try {
    switch (`${request.method} ${pathname}`) {
      case "GET /authorize":
        return await showConsent(request, env);
      case "POST /authorize":
        return await submitConsent(request, env);
      case "GET /callback":
        return await finishLogin(request, env);
      default:
        return new Response(null, { status: 404 });
    }
  } catch (error) {
    if (!(error instanceof AuthorizationError)) throw error;
    // 戻り先を確かめられたときだけ、つなぐ側へ返す
    if (error.redirectTo) return Response.redirect(error.redirectTo, 302);
    return message(400, "手続きの期限が切れたか、正しくない呼び出しです。Claudeからつなぎ直してください。");
  }
}

async function showConsent(request: Request, env: OAuthEnv) {
  const authRequest = await env.OAUTH_PROVIDER.parseAuthRequest(request);
  const details = await env.OAUTH_PROVIDER.describeConsent(authRequest);
  const { handle, headers } = await env.OAUTH_PROVIDER.beginConsent(authRequest);
  headers.set("Content-Type", "text/html; charset=utf-8");
  return new Response(consentPage(details, handle), { headers });
}

async function submitConsent(request: Request, env: OAuthEnv) {
  const form = await request.formData();
  const handle = String(form.get("handle"));
  if (form.get("decision") !== "approve") {
    const denied = await env.OAUTH_PROVIDER.denyConsent(request, handle);
    return new Response(null, { status: 302, headers: denied.headers });
  }
  const approved = await env.OAUTH_PROVIDER.approveConsent(request, handle);
  const secrets = newLoginSecrets();
  const { state, headers } = await env.OAUTH_PROVIDER.beginUpstream(approved.request, {
    data: secrets,
    headers: approved.headers,
  });
  headers.set("Location", await loginUrl(env, callbackUrl(request), state, secrets));
  return new Response(null, { status: 302, headers });
}

async function finishLogin(request: Request, env: OAuthEnv) {
  const {
    request: authRequest,
    data: secrets,
    headers,
  } = await env.OAUTH_PROVIDER.finishUpstream<LoginSecrets>(request);
  const code = new URL(request.url).searchParams.get("code");
  if (!code) {
    headers.set("Location", authorizationErrorRedirect(authRequest, "access_denied"));
    return new Response(null, { status: 302, headers });
  }

  let email: unknown;
  try {
    email = await loggedInEmail(env, callbackUrl(request), code, secrets);
  } catch (error) {
    console.error("ログインを確かめられない", error);
    return message(403, "ログインを確かめられませんでした。Claudeからつなぎ直してください。");
  }
  if (!isOwner(env, email)) return message(403, "このメールアドレスでは使えません。");

  const { redirectTo } = await env.OAUTH_PROVIDER.completeAuthorization({
    request: authRequest,
    // 使うのは1人だけ。トークンの文字列に入る値なので、メールアドレスにしない
    userId: "owner",
    metadata: {},
    scope: authRequest.scope,
    props: { email } satisfies Props,
  });
  headers.set("Location", redirectTo);
  return new Response(null, { status: 302, headers });
}

function callbackUrl(request: Request) {
  return new URL("/callback", request.url).href;
}

function message(status: number, text: string) {
  return new Response(text, { status, headers: { "Content-Type": "text/plain; charset=utf-8" } });
}

/** 名前や戻り先は、つなぐ側が自由に決められる。必ずこれを通す。 */
function escapeHtml(value: string) {
  return value.replace(/[&<>"']/g, (char) => `&#${char.charCodeAt(0)};`);
}

function consentPage(details: ConsentDescription, handle: string) {
  return `<!doctype html>
<html lang="ja">
<meta charset="utf-8">
<meta name="viewport" content="width=device-width">
<title>Curioにつなぐ</title>
<h1>${escapeHtml(details.clientName)} をCurioにつなぎますか？</h1>
<p>つなぐと、案の一覧を読み、新しい案を入れられるようになります。メモは渡しません。</p>
<p>名前は相手が名乗っているものです。戻り先が思ったとおりかを確かめてください。</p>
<p>戻り先: <strong>${escapeHtml(details.redirectHost)}</strong></p>
${details.redirectIsLoopback ? "<p><strong>この端末の中のアプリに渡します。</strong>自分で始めた手続きでなければ、やめてください。</p>" : ""}
<form method="post">
<input type="hidden" name="handle" value="${escapeHtml(handle)}">
<button name="decision" value="approve">つなぐ</button>
<button name="decision" value="deny">やめる</button>
</form>
</html>`;
}
