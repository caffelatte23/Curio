# コネクタのOAuthを手元で確かめる

カスタムコネクタが、Cloudflare AccessでログインするOAuthでつながるかを、サーバーを作る前に確かめます（[計画](plan.md)のv0.2-C）。公式ドキュメントではつながる条件がそろっていて、残る確認はデプロイして1回つなぐことだけです。

## 公式に分かったこと

| 項目 | 内容 | 出典 |
| --- | --- | --- |
| 対応する認証 | OAuth（DCRとCIMD）と認証なしは標準で対応。固定のヘッダーは一部の組織だけのベータ | [Claudeのコネクタ認証](https://claude.com/docs/connectors/building/authentication) |
| 戻り先URL | `https://claude.ai/api/mcp/auth_callback`（Web・デスクトップ・モバイル共通） | 同上 |
| 最初の応答 | 未認証には401と、認証の案内（resource_metadata）を返す | 同上 |
| その他 | PKCE（S256）必須。tokenはフォーム形式で受ける。応答は10秒以内 | 同上 |
| Cloudflare側 | workers-oauth-provider がDCRを持ち、付与とトークンをKVに保存。Accessでログインする例がある | [認可の解説](https://developers.cloudflare.com/agents/model-context-protocol/protocol/authorization/)、[リモートMCPの紹介](https://blog.cloudflare.com/remote-model-context-protocol-servers-mcp/)、[リモートMCPの手引き](https://developers.cloudflare.com/agents/model-context-protocol/guides/remote-mcp-server/)、[AccessでMCPを守る](https://developers.cloudflare.com/cloudflare-one/access-controls/ai-controls/secure-mcp-servers/)、[npm](https://www.npmjs.com/package/@cloudflare/workers-oauth-provider) |

つなぐときの流れは[詳細設計の認証](spec.md#7-認証)と同じです。

## 手順

自分のCloudflareのアカウントで、本人が実行します。[`cf`](https://github.com/cloudflare/cf)（CloudflareのCLI）を使い、Node.js 22.19以上が要ります。

`<サブドメイン>` は自分の workers.dev の名前で、Cloudflareの画面の Workers & Pages に出ます。

### 1. テンプレートを写してログインする

CloudflareのAccessログイン付きの例をそのまま使います。

```bash
git clone --depth 1 https://github.com/cloudflare/ai.git
cp -r ai/demos/remote-mcp-cf-access curio-mcp-test
cd curio-mcp-test
npm install
npx cf@latest auth login
npx cf@latest kv namespaces create --title curio-mcp-test   # 出た id を次で使う
```

### 2. 設定を書いて、cfの形に変える

テンプレートはまだ `wrangler.jsonc` で書かれているので、次の3か所を直してから変換します。

- `MCP_RESOURCE` を `https://mcp-access-oauth.<サブドメイン>.workers.dev/mcp` にする。違うとトークンが通らない
- `<Add-KV-ID>` を、1で出た id にする
- `"dev": { "port": 8788 },` を消す。残すと変換が途中で止まる

```bash
npx cf@latest migrate   # cloudflare.config.ts ができる
npm install
```

### 3. Accessのアプリを作り、本人だけ通す

[Cloudflareの画面](https://dash.cloudflare.com/)の Zero Trust で作ります。初めてなら、先にZero Trustの組織を作ります。

1. Integrations → Identity providers で、下の表のログイン方法を足す
2. Access controls → Applications → Create new application → SaaS application で、認証の方式を OIDC にして足す
3. Redirect URLs に `https://mcp-access-oauth.<サブドメイン>.workers.dev/callback` を入れる
4. ポリシーは Allow を1つだけにし、自分のメールアドレスを指定する
5. Client ID、Client secret、Token endpoint、Authorization endpoint、Key endpoint を控える

ログイン方法は組織で1回だけ設定し、Accessを使うほかのアプリでも使い回せます。まずCloudflareかOne-time PINでつながるかを見て、GoogleとGitHubはあとから足しても構いません。

| ログイン方法 | 用意するもの |
| --- | --- |
| Cloudflare | なし。新しい組織には最初から入っている |
| One-time PIN | なし。メールに番号が届く |
| [Google](https://developers.cloudflare.com/cloudflare-one/integrations/identity-providers/google/) | Google CloudでOAuthクライアント（ウェブ アプリケーション）を作る |
| [GitHub](https://developers.cloudflare.com/cloudflare-one/integrations/identity-providers/github/) | GitHubでOAuth Appを作る。Accessに足したあと、Finish setup で許可する |

- GoogleとGitHubに入れる戻り先のURLは `https://<チーム名>.cloudflareaccess.com/cdn-cgi/access/callback`。チーム名は Zero Trust → Settings に出る
- 本人かどうかはメールアドレスで見るので、どの方法でも、ポリシーに書いた同じアドレスでログインする

### 4. シークレットを付けてデプロイする

`.env.deploy` を作り、控えた値を書きます。

```bash
ACCESS_CLIENT_ID=<Client ID>
ACCESS_CLIENT_SECRET=<Client secret>
ACCESS_TOKEN_URL=<Token endpoint>
ACCESS_AUTHORIZATION_URL=<Authorization endpoint>
ACCESS_JWKS_URL=<Key endpoint>
```

```bash
echo "COOKIE_ENCRYPTION_KEY=$(openssl rand -hex 32)" >> .env.deploy
npx cf deploy --dry-run --secrets-file .env.deploy   # 送らずに確かめる
npx cf deploy --secrets-file .env.deploy
rm .env.deploy
```

### 5. claude.aiでつなぐ

設定のコネクタからカスタムコネクタを足し、`MCP_RESOURCE` と同じURLを入れます。Accessの画面でログインしてclaude.aiに戻ったら、チャットで `add` ツールを使って足し算を頼みます。

### 6. 片付け

claude.aiのコネクタとAccessのアプリは、それぞれの画面で消します。Zero Trustの組織とログイン方法は、v0.3やほかのアプリで使うので残します。

```bash
npx cf workers delete mcp-access-oauth
npx cf kv namespaces delete <1で出た id>
```

## 見るところ

| 見ること | 良い結果 | 困る結果 |
| --- | --- | --- |
| 接続 | Accessでログインしたあとclaude.aiに戻り、接続済みになる | 「Couldn’t reach the MCP server」「Authorization with the MCP server failed」 |
| ツール | チャットからツールが呼べる | 一覧に出ない |
| 本人だけ | 別のメールアドレスは、Accessの画面で断られる | 入れてしまう |
| スマホ | Claudeアプリからも同じコネクタが使える | スマホだけ使えない |
| チャンネルと定期タスク | ideaチャンネルや定期タスクのClaudeからも呼べる | 普通のチャットでしか使えない |

つながらなければ、公式のトラブルシューティングで原因を見て、だめなら認証の形を見直します。チャンネルや定期タスクから呼べなければ、案の受け取り方から考え直します。
