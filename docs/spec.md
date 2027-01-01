# Curio 詳細設計

[設計](design.md)と[画面デザイン](screens/README.md)を基に、サーバーとアプリの中身を決めます。部品は、Workers 1つ・D1の表1つ・MCPツール2つ・アプリ用API 2つ・Roomの表2つです。

## 1. 構成と窓口

CurioサーバーはCloudflare Workers 1つで、窓口は3つです。Claudeのコネクタは /mcp を、Androidアプリは /api を使い、OAuthの出入り口はライブラリが受け持ちます。

```mermaid
flowchart LR
  claude[Claudeのコネクタ] --> mcp["/mcp"]
  claude -->|つなぐとき| oauth[OAuthの出入り口]
  app[Androidアプリ] --> api["/api"]
  subgraph worker[Curioサーバー]
    oauth
    mcp
    api
  end
  oauth -->|本人かを確かめる| access[Cloudflare Access]
  mcp --> d1[(D1 items)]
  api --> d1
```

| パス | 使う人 | 認証 | 中身 |
| --- | --- | --- | --- |
| /mcp | Claudeのコネクタ | OAuth（Cloudflare Accessでログイン、許可したメールアドレスだけ） | MCPツール add_ideas・list_items |
| /authorize・/callback・/token・/register | Claudeのコネクタ | なし（OAuthの手続きそのもの） | workers-oauth-provider が受け持つ |
| /api/sync・/api/changes | Androidアプリ | Bearer トークン | 同期 |

| 名前 | 種類 | 中身 |
| --- | --- | --- |
| DB | D1 | 案の表 items |
| OAUTH_KV | KV | OAuthの付与とトークン（ライブラリが使う） |
| ACCESS_CLIENT_ID・ACCESS_CLIENT_SECRET | シークレット | Access for SaaS（OIDC）のアプリ |
| ACCESS_ISSUER | シークレット | 同じアプリの発行元（Issuer）。認可・トークン・公開鍵のURLは、この下に決まった名前で並ぶ |
| ALLOWED_EMAIL | シークレット | 通すメールアドレス（本人のもの1つ）。リポジトリが公開なので、変数にしない |
| APP_TOKEN | シークレット | アプリが送るトークン |

## 2. D1 のテーブル

表は items 1つです。番号を振るための別表は作らず、書き込むたびに items の中の最大の seq に1を足します。D1は書き込みを1か所で順番に処理するので、番号が重なりません。

```sql
CREATE TABLE items (
  id             TEXT PRIMARY KEY,          -- ULID（作った側が振る）
  source         TEXT NOT NULL CHECK (source IN ('claude','share','manual')),
  title          TEXT NOT NULL,
  title_key      TEXT NOT NULL,             -- 重なり確認用に正規化した題名
  line           TEXT NOT NULL DEFAULT '',  -- 概要
  note           TEXT NOT NULL DEFAULT '',  -- 自分のメモ
  field          TEXT,                      -- 分野（なくてもよい）
  size           TEXT CHECK (size IN ('weekend','two_weekends','month')),
  details        TEXT,                      -- JSON {"learn":[...],"steps":[...]}（Claudeの案だけ）
  state          TEXT NOT NULL CHECK (state IN
                   ('proposed','skipped','box','started','designing','building','done')),
  was_started    INTEGER NOT NULL DEFAULT 0,
  duo_project_id TEXT,
  created_at     TEXT NOT NULL,             -- UTCのISO 8601
  updated_at     TEXT NOT NULL,
  seq            INTEGER NOT NULL
);
CREATE UNIQUE INDEX items_seq ON items(seq);
CREATE INDEX items_title_key ON items(title_key);
CREATE INDEX items_state ON items(state, updated_at);
```

- **id：** ULIDにします。時刻の順に並び、電波のないときにアプリで作っても重なりません。Claudeの案はサーバーが、自分の案はアプリが振ります。
- **title_key：** 題名の前後の空白を除き、空白を1つにまとめ、全角と半角をそろえ（NFKC）、小文字にしたものです。add_ideas の重なり確認に使います。
- **消さない：** 見送った案も skipped として残します。

## 3. MCP ツール

Claudeに渡すツールは2つです。説明文には「新しい案を出す前に list_items を呼び、同じ案を避け、採用と見送りの傾向を見る」と書いておきます。

### add_ideas

届いた案を入れます。1回に1〜10件です。

```json
{
  "ideas": [
    {
      "title": "APIの変更差分ウォッチャー",     // 60字まで
      "line": "使っているAPIの仕様の変化を毎朝まとめる", // 200字まで
      "field": "バックエンド",                  // なくてもよい
      "size": "weekend",                       // weekend / two_weekends / month、なくてもよい
      "learn": ["OpenAPIの差分の取り方"],       // 3つまで、なくてもよい
      "steps": ["見張るAPIを1つ決める"]          // 3つまで、なくてもよい
    }
  ]
}
```

返す値は、入った案と弾いた案です。弾く理由は、題名が前に入れた案（見送った案も含む）と重なる（duplicate）か、長さや値が決まりに合わない（invalid）かです。弾いた案があっても、残りは入ります。件数が合わなければ、1件も入れずに誤りを返します。

```json
{ "added": [{ "id": "01JG…", "title": "APIの変更差分ウォッチャー" }],
  "rejected": [{ "title": "…", "reason": "duplicate" }] }
```

### list_items

案の一覧を、変えた日時の新しい順に返します。読むだけのツールです。

```json
// 入力（どれもなくてもよい）
{ "states": ["box", "skipped"], "limit": 200 }   // limit は既定200、最大500
// 出力
{ "items": [{ "id": "01JG…", "title": "…", "line": "…", "field": "…", "size": "weekend",
              "source": "claude", "state": "skipped", "wasStarted": false,
              "updatedAt": "2026-12-25T00:00:00Z" }] }
```

メモ（note）は自分だけのものなので、Claudeには返しません。

## 4. アプリ用API

どちらも Authorization: Bearer に APP_TOKEN を付けて呼びます。

### GET /api/sync?after={seq}&limit=500

seq が after より大きい行を、seq の小さい順に返します。

```json
{ "items": [ /* items の行（camelCase、titleKey は除く） */ ],
  "lastSeq": 1234, "hasMore": false }
```

### POST /api/changes

アプリでの変更を、1回に100件までまとめて送ります。

```json
{ "changes": [
  { "op": "create", "item": { "id": "01JG…", "source": "share", "title": "…", "line": "…",
      "note": "", "field": null, "size": null, "state": "box", "wasStarted": false,
      "createdAt": "…", "updatedAt": "…" } },
  { "op": "update", "id": "01JG…", "set": { "state": "box" }, "updatedAt": "…" }
] }
```

- **create：** 同じ id がすでにあれば何もしません。送り直しても1件のままです。source が claude の行は、アプリからは作れません。
- **update：** 変えられるのは state・note・title・line・field・size・wasStarted です。行の updated_at より新しいときだけ書き、古ければ stale を返します。
- **状態の移り方：** サーバーは値が決まりの中にあるかだけを見ます。どの状態からどこへ移れるかは、アプリが持ちます。

```json
{ "results": [{ "id": "01JG…", "result": "applied" }] }   // applied / stale / not_found / duplicate
```

結果は送った順に並びます。アプリが受け取る番号は GET /api/sync だけで進めるので、ここでは返しません。

トークンが合わなければ401、形が合わなければ400、100件を超えれば413を返します。400と413のときは、1件も書きません。

## 5. Room のテーブル

アプリのRoomには、items の写しと、まだ送っていない変更（outbox）の2つを置きます。設定はDataStoreに、トークンはAndroid Keystoreの鍵で暗号化して置きます。

```kotlin
@Entity(tableName = "item")
data class ItemEntity(
    @PrimaryKey val id: String,
    val source: ItemSource, val title: String, val line: String, val note: String,
    val field: String?, val size: ItemSize?, val details: String?,
    val state: ItemState, val wasStarted: Boolean, val duoProjectId: String?,
    val createdAt: Instant, val updatedAt: Instant,
    val seq: Long?,            // まだサーバーに届いていない行は null
)

@Entity(tableName = "outbox")
data class OutboxEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val itemId: String,
    val payload: String,                     // 送るJSONそのもの
)
```

列挙は2章のSQLと同じ値で、日時はミリ秒を必ず3桁にしたUTCのISO 8601で保存します。桁をそろえるのは、文字列の順と時刻の順を同じにするためです。

| 画面 | 読むもの |
| --- | --- |
| 箱（届いた案） | state が proposed の行、届いた順 |
| 箱（箱の案） | state が box の行。分野・大きさ・出どころで絞る。wasStarted なら「一度着手」を付ける |
| 進行中 | started・designing・building を状態ごとに。updatedAt から10日うごいていない行には知らせを出す |
| 進行中（形になった） | state が done の行、新しい順 |
| 案の詳細・届いた案の詳細 | id で1行 |
| ひとこと追加・共有で受け取る | 新しい行を作る（source は manual・share、state は box） |
| 設定 | DataStore（サーバーのURL、通知、きせかえ、最後の同期）とトークン |

操作したときは、item の書き換えと outbox への追加を1つのトランザクションで行います。箱の「取り消す」は、直前の操作の前の値を画面が覚えておき、元に戻す変更をもう1つ outbox に足します。送る前でも後でも同じやり方で済みます。

## 6. 同期

同期は、先に送り、そのあとで受け取ります。まだ送っていない変更がある行は、受け取った値で上書きしません。

1. **動かすとき：** アプリを開いたとき、手元で変えたあと（数秒まとめる）、ネットがあるときに15分ごと。WorkManager の一意な作業にして、重ねて動かしません。
2. **送る：** outbox を古い順に100件ずつ POST /api/changes に送り、結果が返ったものから消します。not_found はサーバーが案を失ったときなので、今の中身で create を積み直します（Claudeの案は作れないので消すだけ）。通信に失敗したら残して次に回します。
3. **受け取る：** GET /api/sync を、lastSeq から hasMore が false になるまで呼びます。
4. **反映する：** 受け取った行を item に書きます。outbox にまだ残っている行は飛ばし、lastSeq はその行の手前までしか進めません。進めると、その行のサーバーでの変更を受け取れなくなります。
5. **知らせる：** 新しく届いた proposed が1件以上あり、アプリを開いていないときは、件数と1件目の題名で通知します。

サーバーにつながずに始めた場合は、案は Room と outbox にだけ貯まります。outbox ができる前に入れた案も、移行のときに outbox に入れます。あとでつなぐと、その時点で全部送ります。1人で使うので、ぶつかるのは2台の端末で同じ案を同時に変えたときだけで、そのときは後から変えた方が残ります。

## 7. 認証

### コネクタ（OAuth）

1. claude.ai が /mcp を呼ぶと、401と認証の案内を返します。
2. claude.ai が /register で自分を登録し、/authorize へ進みます。
3. Worker が承認画面を出します。つなぐ相手の名前と戻り先を見せ、「つなぐ」を押したら Cloudflare Access のログイン画面へ送ります。Accessのポリシーが、本人のメールアドレスだけを通します。
4. /callback で Access の id_token を受け取り、署名・期限・発行元（iss）・宛先（aud）・送ったときの nonce を確かめます。email が ALLOWED_EMAIL と同じときだけ承認を終えます。違えば403です。
5. claude.ai がトークンを受け取り、以後は /mcp をトークン付きで呼びます。ALLOWED_EMAIL を変えると、前に渡したトークンは使えなくなります。

つながるかどうかは、[コネクタの確認](connector-check.md)の手順で、実装の前に確かめます。

### アプリ（トークン）

トークンはWorkerのシークレット APP_TOKEN 1つだけで、D1にトークンの表は作りません。`openssl rand -hex 32` で作り、Workerのシークレットに入れ、同じ値をアプリの設定に貼ります。Workerは届いた値と時間が一定の比べ方で照らし合わせます。トークンを変えるときは、シークレットを入れ替えて、アプリに貼り直します。
