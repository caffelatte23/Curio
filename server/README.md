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
