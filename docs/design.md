# Curio 設計

## 1. 概要と前提

Curioは、自分の案とClaudeの案を1か所に集めて選び、着手してから形になるまでを見届ける、個人用のAndroidアプリです（アイデア箱）。Claudeの案は箱タブの上に「届いた案」として並び、採用か見送りを押すだけで選びます。

採用済みの案を集める場所、着手に回す口、進み具合と止まった案を戻す状態がどのアプリにもないため、アイデア箱にしました。選ぶ操作は軽くし、スワイプ、5枚の束、朝の5枚、「次の5枚を頼む」、あとで、部分ピン、連続日数は持ちません。

対象外：複数人での利用、案の公開、課金、他のAIサービスからの案の取り込み。

## 2. 全体の流れと構成

Claudeの案はサーバーを通って「届いた案」に入り、採用すると箱に入ります。自分の案は共有かひとこと追加で、はじめから箱に入ります。

```mermaid
flowchart LR
  claude[ideaのClaude] -->|コネクタで案を書く| server[Curioサーバー]
  server <-->|同期| incoming[届いた案]
  incoming -->|採用| box[箱]
  share[Futabaなど] -->|共有で送る| box
  quick[ひとこと追加] --> box
  box -->|着手| progress[進行中]
  progress -->|止まったら戻す| box
```

構成はClaude（ideaチャンネル）・Curioサーバー・Androidアプリの3つです。正本はサーバーで、アプリはその写しと、まだ送っていない変更（outbox）を持ちます。

表は「案」1つにまとめます。届いた案の行を作るのはClaudeだけで、行ができたあとに状態やメモを変えるのはアプリだけです。自分の案の行もアプリが作ります。書く人が分かれているので、書き込みがぶつかりません。

Claudeはコネクタで過去の案の採用と見送りの結果を読み、次の案に活かします。見送った案をアプリの一覧から消してもサーバーに残すのは、Claudeが同じ案をもう一度出さないためです。

表・窓口・同期・認証の中身は[詳細設計](spec.md)にあります。

## 3. 画面と操作

下のタブは「箱・進行中」の2つです。見た目は[画面デザイン](screens/README.md)にあります。

| 画面 | すること |
| --- | --- |
| 箱 | 上に届いた案を並べ、案ごとに採用と見送りのボタンを置く。下に箱の案を並べ、出どころ・分野・大きさで絞る |
| 案の詳細 | 案を読み、メモを足し、「着手」を押す。状態を手で変える。届いた案ならここでも採用・見送りできる |
| ひとこと追加 | 題名と一言だけで箱に入れる |
| 共有で受け取る | 他のアプリから共有された文を、題名を確かめて箱に入れる |
| 進行中 | 着手から形になったまでを状態ごとに並べ、止まった案を箱へ戻す |
| 初回起動 | 箱の紹介と、サーバーにつなぐ案内 |
| 設定 | サーバーのURLとトークン、きせかえ、通知 |

共有は、文の共有（ACTION_SEND）の受け取り先に登録して受けます。Futabaに共有の口があれば、Futabaを直す必要はありません。

## 4. 案の状態

```mermaid
stateDiagram-v2
  proposed: 届いた案 proposed
  skipped: 見送り skipped
  box: 箱 box
  started: 着手 started
  designing: 設計中 designing
  building: 実装中 building
  done: 形になった done
  [*] --> proposed: Claudeの案
  [*] --> box: 共有・ひとこと追加
  proposed --> box: 採用
  proposed --> skipped: 見送り
  box --> started: 着手
  started --> designing
  designing --> building
  building --> done
  started --> box: 止まった
  designing --> box: 止まった
  building --> box: 止まった
```

採用・見送り・「着手」は本人が押します。設計中・実装中・形になったは、案の詳細で手で変えます。止まった案は箱に戻り、一度着手した印（wasStarted）だけを残して、ほかの案と同じに並びます。

Duoとは、Duo側に外からプロジェクトを作る口ができてからつなぎます。つないだあとは、着手でDuoのプロジェクトを作って duoProjectId を持たせ、同期のときにDuoの状態を読んで設計中・実装中・形になったを合わせます。Duoで止めたプロジェクトは箱に戻します。

## 5. 技術の選択

アプリとサーバーは1つのリポジトリに入れます（app/ と server/）。アプリは :app 1モジュールです。

| 部分 | 使うもの | 理由 |
| --- | --- | --- |
| 動作環境 | Android 12（minSdk 31）以上 | すりガラスのぼかしをそのまま使い、代わりの板は作らない |
| 画面 | Kotlin、Jetpack Compose（Material 3） | きせかえはComposeのテーマで持つ |
| 保存 | Room、DataStore、Android Keystore | 案とoutboxはRoom、設定はDataStore、トークンはKeystoreの鍵で暗号化する |
| 同期 | WorkManager、HttpURLConnection、kotlinx.serialization | 呼ぶAPIは2つで、薄い自前の呼び出しで足りる |
| 通知 | Notification（Android標準） | 届いた案があるときの知らせ |
| サーバー | Cloudflare Workers（TypeScript）、D1、MCPの公式SDK（状態を持たない形） | 1人で使う規模に足り、認証のライブラリもそろう |
| サーバーの認証 | workers-oauth-provider と Cloudflare Access（Access for SaaS） | コネクタが対応する認証に合わせ、ログインの確認もCloudflareの中で済ませる |
| サーバーのデプロイ | cf | cf だけで通せるかは[コネクタの確認](connector-check.md)で一緒に見る |
