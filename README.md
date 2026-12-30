# Curio

自分の案とClaudeの案を1か所に集め、着手から形になるまでを見届ける、個人用のAndroidアプリ。

- [docs/](docs/README.md)：設計・計画・画面デザイン
- `app/`：Androidアプリ
- `server/`：サーバー。[計画](docs/plan.md)のv0.3.0で作る

## 動かす

JDK 21とAndroid SDK（`ANDROID_HOME`）が要る。

```bash
python3 scripts/check.py   # ビルドのいらない検査
./gradlew ci               # 書式・Lint・テスト・APK
./gradlew ktlintFormat     # 書式を直す
```

日本語のテスト名を使うので、Linuxのロケールは UTF-8（例：`LC_ALL=C.UTF-8`）にする。

CIはこの2つの検査と同じもの。

端末には、不要なコードを削った軽いAPKを入れる。`develop` のCIの成果物 `curio` にあり、手元では `./gradlew :app:assembleRelease` で `app/build/outputs/apk/release/` にできる。PRのCIは、時間を縮めるためデバッグ版（`curio-debug`）だけを作る。

CIのAPKを上書きで入れ続けるには、署名の鍵をそろえる。鍵を1つ作って `app/debug.keystore` に置き（gitの対象外）、同じものをリポジトリのシークレット `DEBUG_KEYSTORE_BASE64` に入れる。入れないうちは実行ごとに鍵が変わり、入れ直すと端末のデータが消える。

```bash
keytool -genkeypair -keystore app/debug.keystore -storepass android -keypass android \
  -alias androiddebugkey -keyalg RSA -validity 10950 -dname "CN=Curio Debug"
base64 -w0 app/debug.keystore   # macOSは base64 -i app/debug.keystore
```
