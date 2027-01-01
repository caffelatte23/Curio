import { createExecutionContext } from "cloudflare:test";
import { env } from "cloudflare:workers";
import { exportJWK, generateKeyPair, type JWTPayload, SignJWT } from "jose";
import { afterEach, beforeAll, beforeEach, expect, it, vi } from "vitest";
import worker from "../src/index";

const ORIGIN = "https://curio.test";
const CLAUDE = "https://claude.ai/api/mcp/auth_callback";
const VERIFIER = "v".repeat(43);
const CHALLENGE = "7w_YNF9DSfIdPf_pRjSq646_kPr-2-o9NAl16JGghdM";

let keys: CryptoKeyPair;
let otherKeys: CryptoKeyPair;
/** Accessのトークン窓口が受け取ったもの。 */
let exchanged: URLSearchParams | undefined;
/** 次のログインで、Accessが返す id_token を作る。 */
let idToken: (nonce: string) => Promise<string>;
let nonce = "";

function sign(claims: JWTPayload, { key = keys, expires = "5m" } = {}) {
  return new SignJWT({ iss: env.ACCESS_ISSUER, aud: env.ACCESS_CLIENT_ID, email: env.ALLOWED_EMAIL, ...claims })
    .setProtectedHeader({ alg: "RS256", kid: "1" })
    .setIssuedAt()
    .setExpirationTime(expires)
    .sign(key.privateKey);
}

beforeAll(async () => {
  keys = (await generateKeyPair("RS256")) as CryptoKeyPair;
  otherKeys = (await generateKeyPair("RS256")) as CryptoKeyPair;
});

beforeEach(() => {
  exchanged = undefined;
  idToken = (nonce) => sign({ nonce });
  // 本物のAccessの代わり。ほかへの通信は落とす
  vi.spyOn(globalThis, "fetch").mockImplementation(async (input, init) => {
    const request = new Request(input, init);
    if (request.url === `${env.ACCESS_ISSUER}/jwks`) {
      return Response.json({ keys: [{ ...(await exportJWK(keys.publicKey)), kid: "1", alg: "RS256" }] });
    }
    if (request.url === `${env.ACCESS_ISSUER}/token`) {
      exchanged = new URLSearchParams(await request.text());
      return Response.json({ id_token: await idToken(nonce) });
    }
    throw new Error(`思わぬ通信: ${request.url}`);
  });
});

afterEach(() => {
  vi.restoreAllMocks();
});

function call(path: string, init?: RequestInit, bindings: Env = env) {
  const request = new Request(new URL(path, ORIGIN), { redirect: "manual", ...init });
  return worker.fetch(request as Parameters<typeof worker.fetch>[0], bindings, createExecutionContext());
}

/** 応答が置いたCookieを、次の要求に付ける形にする。 */
function cookies(response: Response) {
  return response.headers
    .getSetCookie()
    .map((cookie) => cookie.split(";")[0])
    .join("; ");
}

function location(response: Response) {
  return new URL(response.headers.get("Location") ?? "about:blank");
}

async function openConsent(clientName = "Claude") {
  const registered = await call("/register", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ client_name: clientName, redirect_uris: [CLAUDE], token_endpoint_auth_method: "none" }),
  });
  expect(registered.status).toBe(201);
  const { client_id: clientId } = await registered.json<{ client_id: string }>();
  const query = new URLSearchParams({
    client_id: clientId,
    redirect_uri: CLAUDE,
    response_type: "code",
    state: "claude-state",
    resource: `${ORIGIN}/mcp`,
    code_challenge: CHALLENGE,
    code_challenge_method: "S256",
  });
  const page = await call(`/authorize?${query}`);
  const html = await page.text();
  const handle = /name="handle" value="([^"]+)"/.exec(html)?.[1] ?? "";
  return { clientId, page, html, handle, cookie: cookies(page) };
}

function decide(consent: { handle: string; cookie: string }, decision: string) {
  return call("/authorize", {
    method: "POST",
    headers: { Cookie: consent.cookie },
    body: new URLSearchParams({ handle: consent.handle, decision }),
  });
}

/** 承認してAccessへ送られるところまで進む。 */
async function toAccess() {
  const consent = await openConsent();
  const response = await decide(consent, "approve");
  expect(response.status).toBe(302);
  const url = location(response);
  nonce = url.searchParams.get("nonce") ?? "";
  const back = `/callback?code=access-code&state=${url.searchParams.get("state")}`;
  return { ...consent, url, back, cookie: cookies(response) };
}

async function login() {
  const { clientId, back, cookie } = await toAccess();
  const response = await call(back, { headers: { Cookie: cookie } });
  return { clientId, response };
}

async function accessToken() {
  const { clientId, response } = await login();
  const token = await call("/token", {
    method: "POST",
    body: new URLSearchParams({
      grant_type: "authorization_code",
      client_id: clientId,
      code: location(response).searchParams.get("code") ?? "",
      redirect_uri: CLAUDE,
      code_verifier: VERIFIER,
      resource: `${ORIGIN}/mcp`,
    }),
  });
  expect(token.status).toBe(200);
  return (await token.json<{ access_token: string }>()).access_token;
}

it("トークンがなければ、401と認証の案内を返す", async () => {
  const response = await call("/mcp", { method: "POST" });

  expect(response.status).toBe(401);
  const metadata = `${ORIGIN}/.well-known/oauth-protected-resource/mcp`;
  expect(response.headers.get("WWW-Authenticate")).toContain(`resource_metadata="${metadata}"`);
  expect(await (await call(metadata)).json()).toMatchObject({
    resource: `${ORIGIN}/mcp`,
    authorization_servers: [ORIGIN],
  });
  expect(await (await call("/.well-known/oauth-authorization-server")).json()).toMatchObject({
    issuer: ORIGIN,
    registration_endpoint: `${ORIGIN}/register`,
    code_challenge_methods_supported: ["S256"],
  });
});

it("でたらめなトークンは通さない", async () => {
  const response = await call("/mcp", { method: "POST", headers: { Authorization: "Bearer owner:x:y" } });

  expect(response.status).toBe(401);
});

it("本人がログインすると、/mcp を呼べるトークンがclaude.aiに渡る", async () => {
  const token = await accessToken();

  const response = await call("/mcp", {
    method: "POST",
    headers: {
      Authorization: `Bearer ${token}`,
      Accept: "application/json, text/event-stream",
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ jsonrpc: "2.0", id: 1, method: "tools/list" }),
  });
  expect(response.status).toBe(200);
  expect(await response.text()).toContain("add_ideas");
  expect(token).not.toContain(env.ALLOWED_EMAIL);
});

it("claude.aiへは、元の state を付けて戻す", async () => {
  const { response } = await login();

  const url = location(response);
  expect(url.origin + url.pathname).toBe(CLAUDE);
  expect(url.searchParams.get("state")).toBe("claude-state");
});

it("AccessへはPKCEと nonce を付けて送り、戻ったら同じ組で引き換える", async () => {
  const { url, back, cookie } = await toAccess();
  await call(back, { headers: { Cookie: cookie } });

  expect(url.href.split("?")[0]).toBe(`${env.ACCESS_ISSUER}/authorization`);
  const verifier = new TextEncoder().encode(exchanged?.get("code_verifier") ?? "");
  const digest = new Uint8Array(await crypto.subtle.digest("SHA-256", verifier));
  expect(url.searchParams.get("code_challenge")).toBe(Buffer.from(digest).toString("base64url"));
  expect(url.searchParams.get("nonce")).toHaveLength(43);
  expect(exchanged?.get("code")).toBe("access-code");
  expect(exchanged?.get("redirect_uri")).toBe(`${ORIGIN}/callback`);
});

it("メールアドレスの大文字と小文字は区別しない", async () => {
  idToken = (nonce) => sign({ nonce, email: "Me@Example.com" });

  expect((await login()).response.status).toBe(302);
});

it.each<[string, (nonce: string) => Promise<string>]>([
  ["許していないメールアドレス", (nonce) => sign({ nonce, email: "other@example.com" })],
  ["メールアドレスがない", (nonce) => sign({ nonce, email: undefined })],
  ["別の鍵の署名", (nonce) => sign({ nonce }, { key: otherKeys })],
  ["期限切れ", (nonce) => sign({ nonce }, { expires: "-5m" })],
  ["別の発行元", (nonce) => sign({ nonce, iss: "https://team.test/oidc/other" })],
  ["別のアプリ宛て", (nonce) => sign({ nonce, aud: "other" })],
  ["別のログインの nonce", () => sign({ nonce: "other" })],
])("%sなら403で、何も渡さない", async (_, token) => {
  vi.spyOn(console, "error").mockImplementation(() => {});
  idToken = token;

  const { response } = await login();

  expect(response.status).toBe(403);
  expect(response.headers.get("Location")).toBeNull();
  expect((await env.OAUTH_KV.list({ prefix: "grant:" })).keys).toEqual([]);
});

it("ALLOWED_EMAIL が空でも、空のメールアドレスは通さない", async () => {
  vi.spyOn(console, "error").mockImplementation(() => {});
  idToken = (nonce) => sign({ nonce, email: "" });
  const { back, cookie } = await toAccess();

  const response = await call(back, { headers: { Cookie: cookie } }, { ...env, ALLOWED_EMAIL: "" });

  expect(response.status).toBe(403);
});

it("許すメールアドレスを変えると、前のトークンは使えなくなる", async () => {
  const token = await accessToken();

  const init = { method: "POST", headers: { Authorization: `Bearer ${token}` } };
  expect((await call("/mcp", init, { ...env, ALLOWED_EMAIL: "new@example.com" })).status).toBe(403);
});

it("別のブラウザで開いた戻り先は受け付けない", async () => {
  const { back } = await toAccess();

  expect((await call(back)).status).toBe(400);
  expect(exchanged).toBeUndefined();
});

it("同じ戻り先は1回しか使えない", async () => {
  const { back, cookie } = await toAccess();
  const init = { headers: { Cookie: cookie } };

  expect((await call(back, init)).status).toBe(302);
  expect((await call(back, init)).status).toBe(400);
});

it("Accessで断られたら、claude.aiへ断りとして返す", async () => {
  const { url, cookie } = await toAccess();

  const response = await call(`/callback?error=access_denied&state=${url.searchParams.get("state")}`, {
    headers: { Cookie: cookie },
  });

  expect(location(response).searchParams.get("error")).toBe("access_denied");
});

it("「やめる」を押すと、Accessへ送らずに断る", async () => {
  const response = await decide(await openConsent(), "deny");

  expect(location(response).href).toContain(CLAUDE);
  expect(location(response).searchParams.get("error")).toBe("access_denied");
});

it("承認画面は戻り先を見せ、名乗った名前をそのままHTMLにしない", async () => {
  const { page, html } = await openConsent("<script>alert(1)</script>");

  expect(html).toContain("claude.ai");
  expect(html).not.toContain("<script>");
  expect(page.headers.get("Content-Security-Policy")).toContain("frame-ancestors 'none'");
});

it("登録していない相手には、戻り先へ送らずに400を返す", async () => {
  const response = await call(`/authorize?client_id=unknown&response_type=code&redirect_uri=${CLAUDE}`);

  expect(response.status).toBe(400);
  expect(response.headers.get("Location")).toBeNull();
});

it("決めていないパスには404を返す", async () => {
  expect((await call("/")).status).toBe(404);
});
