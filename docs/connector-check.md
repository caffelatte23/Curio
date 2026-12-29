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

どれも自分のCloudflareとGitHubのアカウントで、本人が実行します。[`cf`](https://github.com/cloudflare/cf)（CloudflareのCLI）を使い、Node.js 22.19以上が要ります。

`<サブドメイン>` は自分の workers.dev の名前で、Cloudflareの画面の Workers & Pages に出ます。

### 1. テンプレートを写してログインする

CloudflareのGitHubログイン付きの例をそのまま使います。

```bash
git clone --depth 1 https://github.com/cloudflare/ai.git
cp -r ai/demos/remote-mcp-github-oauth curio-mcp-test
cd curio-mcp-test
npm install
npx cf@latest auth login
npx cf@latest kv namespaces create --title curio-mcp-test   # 出た id を次で使う
```

### 2. 設定を書いて、cfの形に変える

テンプレートはまだ `wrangler.jsonc` で書かれているので、次の3か所を直してから変換します。

- `MCP_RESOURCE` を `https://mcp-github-oauth.<サブドメイン>.workers.dev/mcp` にする。違うとトークンが通らない
- `<Add-KV-ID>` を、1で出た id にする
- `"dev": { "port": 8788 },` を消す。残すと変換が途中で止まる

```bash
npx cf@latest migrate   # cloudflare.config.ts ができる
npm install
```

### 3. 本人だけ通す

`src/github-handler.ts` の `/callback` で、`const { login, name, email } = user.data;` のすぐ下に足します。

```ts
if (login !== "<自分のGitHubログイン名>") return c.text("Forbidden", 403);
```

### 4. GitHubでOAuth Appを作る

GitHubの Settings → Developer settings → OAuth Apps で作り、Client IDとClient secretを控えます。

- Homepage URL: `https://mcp-github-oauth.<サブドメイン>.workers.dev`
- Authorization callback URL: `https://mcp-github-oauth.<サブドメイン>.workers.dev/callback`

### 5. シークレットを付けてデプロイする

```bash
echo "COOKIE_ENCRYPTION_KEY=$(openssl rand -hex 32)" > .env.deploy
# .env.deploy をエディターで開き、GITHUB_CLIENT_ID=… と GITHUB_CLIENT_SECRET=… の行を足す
npx cf deploy --dry-run --secrets-file .env.deploy   # 送らずに確かめる
npx cf deploy --secrets-file .env.deploy
rm .env.deploy
```

### 6. claude.aiでつなぐ

設定のコネクタからカスタムコネクタを足し、`MCP_RESOURCE` と同じURLを入れます。GitHubで承認してclaude.aiに戻ったら、チャットで `add` ツールを使って足し算を頼みます。

### 7. 片付け

claude.aiのコネクタとGitHubのOAuth Appは、それぞれの画面で消します。

```bash
npx cf workers delete mcp-github-oauth
npx cf kv namespaces delete <1で出た id>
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
