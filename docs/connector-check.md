# コネクタのOAuthを手元で確かめる

カスタムコネクタが、GitHubログインのOAuthでつながるかを、サーバーを作る前に確かめます（[計画](plan.md)のv0.2-C）。公式ドキュメントではつながる条件がそろっていて、残る確認はデプロイして1回つなぐことだけです。

## 公式に分かったこと

| 項目 | 内容 | 出典 |
| --- | --- | --- |
| 対応する認証 | OAuth（DCRとCIMD）と認証なしは標準で対応。固定のヘッダーは一部の組織だけのベータ | [Claudeのコネクタ認証](https://claude.com/docs/connectors/building/authentication) |
| 戻り先URL | `https://claude.ai/api/mcp/auth_callback`（Web・デスクトップ・モバイル共通） | 同上 |
| 最初の応答 | 未認証には401と、認証の案内（resource_metadata）を返す | 同上 |
| その他 | PKCE（S256）必須。tokenはフォーム形式で受ける。応答は10秒以内 | 同上 |
| Cloudflare側 | workers-oauth-provider がDCRを持ち、付与とトークンをKVに保存。GitHubでログインする例がある | [認可の解説](https://developers.cloudflare.com/agents/model-context-protocol/protocol/authorization/)、[リモートMCPの紹介](https://blog.cloudflare.com/remote-model-context-protocol-servers-mcp/)、[リモートMCPの手引き](https://developers.cloudflare.com/agents/model-context-protocol/guides/remote-mcp-server/)、[npm](https://www.npmjs.com/package/@cloudflare/workers-oauth-provider) |

つなぐときの流れは[詳細設計の認証](spec.md#7-認証)と同じです。

## 手順

どれも自分のCloudflareとGitHubのアカウントで、本人が実行します。テンプレート名は未確認で、KVとシークレットの名前はテンプレートのREADMEで確かめます。

1. **テンプレートから作る：** CloudflareのGitHubログイン付きの例をそのまま使います。
2. **GitHubでOAuth Appを作る：** Homepage URL と Authorization callback URL に、WorkerのURLとその /callback を入れます。
3. **KVとシークレット：** KVを作って wrangler.jsonc に書き、GitHubのClient ID・SecretとCookie用の鍵をシークレットに入れます。
4. **デプロイする。**
5. **claude.aiでカスタムコネクタを追加：** 設定のコネクタから、WorkerのMCPのURL（末尾は /mcp か /sse、テンプレート次第）を入れます。
6. **つなぐ：** GitHubのログイン画面で承認し、claude.aiに戻ったら、チャットでテンプレートのツールを呼んでもらいます。
7. **本人だけ通す：** /callback で受け取ったログイン名を許可リストと比べる処理を足し、別のGitHubアカウントでは入れないことを確かめます。
8. **片付け：** Worker、KV、GitHubのOAuth Appを消します。

```bash
# 1. テンプレートから作る
npm create cloudflare@latest -- curio-mcp-test --template=cloudflare/ai/demos/remote-mcp-github-oauth
cd curio-mcp-test

# 3. KVとシークレット
npx wrangler kv namespace create OAUTH_KV
npx wrangler secret put GITHUB_CLIENT_ID
npx wrangler secret put GITHUB_CLIENT_SECRET
openssl rand -hex 32   # 出た値を次で貼る
npx wrangler secret put COOKIE_ENCRYPTION_KEY

# 4. デプロイ
npx wrangler deploy

# 8. 片付け
npx wrangler delete
```

```ts
// 7. /callback でGitHubのユーザー情報を取った直後に足す
const ALLOWED_LOGINS = new Set(["<自分のGitHubログイン名>"]);
if (!ALLOWED_LOGINS.has(login)) {
  return new Response("Forbidden", { status: 403 });
}
```

## 見るところ

| 見ること | 良い結果 | 困る結果 |
| --- | --- | --- |
| 接続 | GitHubで承認したあとclaude.aiに戻り、接続済みになる | 「Couldn’t reach the MCP server」「Authorization with the MCP server failed」 |
| ツール | チャットからツールが呼べる | 一覧に出ない |
| 本人だけ | 別のGitHubアカウントは403で入れない | 入れてしまう |
| スマホ | Claudeアプリからも同じコネクタが使える | スマホだけ使えない |
| チャンネルと定期タスク | ideaチャンネルや定期タスクのClaudeからも呼べる | 普通のチャットでしか使えない |

つながらなければ、公式のトラブルシューティングで原因を見て、だめなら認証の形を見直します。チャンネルや定期タスクから呼べなければ、案の受け取り方から考え直します。
