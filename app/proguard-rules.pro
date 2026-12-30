# 開いていた画面は、クラスの名前で保存して復元する。更新で名前が変わると復元で落ちるので、変えない
-keep class * implements androidx.navigation3.runtime.NavKey { *; }
