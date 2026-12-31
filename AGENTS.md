# エージェント向けの決まり

- 作るものは[計画](docs/plan.md)の番号に沿って進める。計画にない機能は足さない。
- コミットの件名とPRのタイトルは Conventional Commits の形にし、終わりに計画の番号を付ける。例：`feat(app): 箱の一覧を足す (v0.1-C1-1)`
- コミットとPRに `Co-Authored-By`、`Claude-Session`、セッションのURLを入れない。
- PRは計画のタスク（Issue）1つにつき1本にする。ブランチ名も同じ種類で始め、番号を入れる。例：`feat/v0.1-c1-1-box-list`
- PRの前に `python3 scripts/check.py` と `./gradlew ci` を通す。サーバーを変えたら、`server/` で `npm run ci` も通す。CIと同じ検査なので、手元で通してからpushする。
- 検査を無効にしたり、テストを飛ばしたりして通さない。
- リポジトリは公開。鍵・トークン・個人の情報は、コードにも文書にもコミットにも入れない。
- 決まりを足すときは、機械で調べられるなら文章ではなくコードにする。書式はktlint、AndroidとComposeはLint、文書と構成は `scripts/check.py`。

## 人のレビューが要る変更

- MCPツールとAPIの形
- 認証と権限
- 計画で `review` が付いたタスク

## データ

- 案の状態の名前と遷移は[設計](docs/design.md#4-案の状態)に従う。図と `ItemState` が食い違うとテストが落ちる。
- 案の書き込みは `ItemRepository` を通す。
- Roomの表を変えたら、版を上げ、移行とそのテストを足す。

## 文書

- 1つのことは1か所にだけ書く。どこに書くかは[docs/README.md](docs/README.md)で決める。
- 決めたことが変わったら、実装と同じPRで文書を直す。
