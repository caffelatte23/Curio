import { base64url, createRemoteJWKSet, type JWTVerifyGetKey, jwtVerify } from "jose";

/** Cloudflare Access for SaaS（OIDC）のアプリ。URLはどれも発行元の下にある。 */
type AccessEnv = Pick<Env, "ACCESS_ISSUER" | "ACCESS_CLIENT_ID" | "ACCESS_CLIENT_SECRET">;

/** ログインのたびに作り、戻ってきたときに照らし合わせる値。 */
export interface LoginSecrets {
  verifier: string;
  nonce: string;
}

const keySets = new Map<string, JWTVerifyGetKey>();

/** 公開鍵はリクエストをまたいで使い回す。知らない鍵が来たときだけ取り直される。 */
function keySet(issuer: string): JWTVerifyGetKey {
  const keys = keySets.get(issuer) ?? createRemoteJWKSet(new URL(`${issuer}/jwks`));
  keySets.set(issuer, keys);
  return keys;
}

export function newLoginSecrets(): LoginSecrets {
  return { verifier: randomText(), nonce: randomText() };
}

function randomText(): string {
  return base64url.encode(crypto.getRandomValues(new Uint8Array(32)));
}

export async function loginUrl(env: AccessEnv, redirectUri: string, state: string, secrets: LoginSecrets) {
  const digest = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(secrets.verifier));
  const url = new URL(`${env.ACCESS_ISSUER}/authorization`);
  url.search = new URLSearchParams({
    client_id: env.ACCESS_CLIENT_ID,
    redirect_uri: redirectUri,
    response_type: "code",
    scope: "openid email",
    state,
    nonce: secrets.nonce,
    code_challenge: base64url.encode(new Uint8Array(digest)),
    code_challenge_method: "S256",
  }).toString();
  return url.href;
}

/** ログインした人のメールアドレス。id_token の署名・期限・発行元・宛先・nonce のどれかが違えば例外にする。 */
export async function loggedInEmail(env: AccessEnv, redirectUri: string, code: string, secrets: LoginSecrets) {
  const response = await fetch(`${env.ACCESS_ISSUER}/token`, {
    method: "POST",
    body: new URLSearchParams({
      grant_type: "authorization_code",
      client_id: env.ACCESS_CLIENT_ID,
      client_secret: env.ACCESS_CLIENT_SECRET,
      redirect_uri: redirectUri,
      code,
      code_verifier: secrets.verifier,
    }),
  });
  if (!response.ok) throw new Error(`Accessがトークンを返さない: ${response.status}`);
  const { id_token: idToken } = await response.json<{ id_token: string }>();
  const { payload } = await jwtVerify(idToken, keySet(env.ACCESS_ISSUER), {
    algorithms: ["RS256"],
    issuer: env.ACCESS_ISSUER,
    audience: env.ACCESS_CLIENT_ID,
    requiredClaims: ["exp"],
  });
  if (payload.nonce !== secrets.nonce) throw new Error("nonce が違う");
  return payload.email;
}
