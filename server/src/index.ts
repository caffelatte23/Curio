import OAuthProvider from "@cloudflare/workers-oauth-provider";
import { handleAuthorize, isOwner, type OAuthEnv, type Props } from "./authorize";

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

/** トークンが正しいときだけ呼ばれる。中身のツールはv0.3-B2で作る。 */
async function handleMcp(_request: Request, env: Env, ctx: ExecutionContext) {
  // 許すメールアドレスを変えたら、前に渡したトークンも使えなくする
  if (!isOwner(env, (ctx.props as Props).email)) return new Response(null, { status: 403 });
  return new Response(null, { status: 501 });
}

export default {
  fetch(request, env, ctx) {
    return oauthProvider(new URL(request.url).origin).fetch(request, env, ctx);
  },
} satisfies ExportedHandler<Env>;
