# Curioサーバー

Cloudflare WorkersとD1で動く。作りは[詳細設計](../docs/spec.md)、進み具合は[計画](../docs/plan.md)のv0.3.0にある。

Node.js 22.19以上が要る。

```bash
npm ci
npm run ci       # 書式・Lint・ビルド・型・テスト
npm run format   # 書式を直す
npm run dev      # 手元で動かす
```

設定は `cloudflare.config.ts` に書く。型（`.cloudflare/types`）はビルドのたびにここから作られる。

## 公開する

`server/` の変更が `develop` に入ると、GitHub Actionsが検査してから公開する。手元からは `npm run deploy` で同じことができる。どちらも、D1の表をそろえてからコードを出す。

### はじめて公開する

1回だけ、自分のCloudflareのアカウントで行う。`<サブドメイン>` は Workers & Pages に出る自分の workers.dev の名前。

1. Zero Trustに、Access for SaaS（OIDC）のアプリを足す。画面の進み方は[確認の手順3](../docs/connector-check.md#3-accessのアプリを作り本人だけ通す)と同じで、次だけ変える。
   - 名前は Curio、Redirect URLs は `https://curio.<サブドメイン>.workers.dev/callback`
   - 控えるのは Client ID、Client secret、Issuer の3つ
2. このフォルダに `.env.deploy` を作る（gitには入らない）。

   ```bash
   ACCESS_ISSUER=<Issuer>
   ACCESS_CLIENT_ID=<Client ID>
   ACCESS_CLIENT_SECRET=<Client secret>
   ALLOWED_EMAIL=<ログインに使う自分のメールアドレス>
   ```

   アプリが使うトークンも作って足す。あとでアプリの設定に貼るので、パスワード管理アプリなどに控える。

   ```bash
   echo "APP_TOKEN=$(openssl rand -hex 32)" >> .env.deploy
   ```

3. 公開する。D1とKVがなければ、ここで作られる。

   ```bash
   npm ci
   npx cf auth login
   npm run deploy
   rm .env.deploy
   ```

4. 次からActionsで公開できるよう、リポジトリの Settings → Secrets and variables → Actions に2つ登録する。
   - `CLOUDFLARE_API_TOKEN`: 権限を Workers Scripts・Workers KV Storage・D1 の編集だけにしたAPIトークン
   - `CLOUDFLARE_ACCOUNT_ID`: 自分のアカウントのid

シークレットを変えるときは、2と3をもう一度行う。`.env.deploy` がなければ、前に入れた値のまま公開される。
