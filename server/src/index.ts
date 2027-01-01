import OAuthProvider from "@cloudflare/workers-oauth-provider";
import { handleApi } from "./api";
import { handleAuthorize, isOwner, type OAuthEnv, type Props } from "./authorize";
import { serveMcp } from "./mcp";

/** 公開するURLを設定に書かずに済むよう、呼ばれたURLから作る。 */
function oauthProvider(origin: string) {
  return new OAuthProvider<Env>({
    apiRoute: "/mcp",
    apiHandler: { fetch: handleMcp },
    defaultHandler: { fetch: (request, env) => handleAuthorize(request, env as OAuthEnv) },
    authorizeEndpoint: "/authorize",
    tokenEndpoint: "/token",
    clientRegistrationEndpoint: "/register",
    clientIdMetadataDocumentEnabled: false,
    resourceMetadata: { resource: `${origin}/mcp`, authorization_servers: [origin], resource_name: "Curio" },
  });
}

/** トークンが正しいときだけ呼ばれる。 */
async function handleMcp(request: Request, env: Env, ctx: ExecutionContext) {
  // 許すメールアドレスを変えたら、前に渡したトークンも使えなくする
  if (!isOwner(env, (ctx.props as Props).email)) return new Response(null, { status: 403 });
  return serveMcp(request, env);
}

export default {
  fetch(request, env, ctx) {
    const { origin, pathname } = new URL(request.url);
    if (pathname.startsWith("/api/")) return handleApi(request, env);
    return oauthProvider(origin).fetch(request, env, ctx);
  },
} satisfies ExportedHandler<Env>;
