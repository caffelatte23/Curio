#!/usr/bin/env python3
"""ビルドなしで分かる決まりごとを調べる。標準ライブラリだけで動く。"""

import os
import re
import subprocess
import sys
from pathlib import Path
from urllib.parse import unquote

ROOT = Path(__file__).resolve().parent.parent
THEME = "app/src/main/kotlin/io/github/caffelatte23/curio/ui/theme/"
LINK = re.compile(r"\[[^\]]*\]\(([^)\s]+)\)")
FENCE = re.compile(r"^```.*?^```", re.M | re.S)
# 公開リポジトリに入れてはいけないもの
PRIVATE_FILE = re.compile(r"\.(keystore|jks|p12|pem|key)$|(^|/)(\.env|\.dev\.vars|local\.properties)")
PRIVATE_TEXT = {
    "秘密鍵": re.compile(r"-----BEGIN [A-Z ]*PRIVATE KEY"),
    "トークン": re.compile(r"\b(gh[opsur]_\w{30,}|github_pat_\w{30,}|sk-ant-[\w-]{20,}|AKIA[A-Z0-9]{16})"),
    "シークレットの値": re.compile(r"\b(APP_TOKEN|COOKIE_ENCRYPTION_KEY|ACCESS_CLIENT_SECRET)\s*[=:]\s*[\"']?\w{16,}"),
    "非公開の文書へのリンク": re.compile(r"claude\.ai/(code/)?artifact/\w+"),
}
COMMIT = re.compile(r"(feat|fix|docs|style|refactor|perf|test|build|ci|chore|revert)(\([\w./-]+\))?!?: \S.*")
TRAILER = re.compile(r"^(?:Co-Authored-By:.*(?:claude|anthropic)|Claude-Session:).*$", re.M | re.I)
BRANCH = re.compile(r"(feat|fix|docs|style|refactor|perf|test|build|ci|chore|revert)/[a-z0-9][a-z0-9.-]*")
TASK = re.compile(r"v\d+\.\d+-[a-z]\d+-\d+(?!\d)", re.I)
# これより短い行は、言い回しがたまたま同じになりうるので重複とみなさない
MIN_DUPLICATE = 25


def tracked_files():
    out = subprocess.run(
        ["git", "ls-files", "-z", "--cached", "--others", "--exclude-standard"],
        cwd=ROOT, check=True, capture_output=True, text=True,
    ).stdout
    return sorted(f for f in out.split("\0") if f and (ROOT / f).is_file())


def anchors(text):
    """GitHubが見出しに付けるアンカー。"""
    seen = {}
    for heading in re.findall(r"^#{1,6} (.+)$", FENCE.sub("", text), re.M):
        slug = re.sub(r"[^\w\- ]", "", heading.strip().lower()).replace(" ", "-")
        n = seen.get(slug, 0)
        seen[slug] = n + 1
        yield f"{slug}-{n}" if n else slug


def check_private(files):
    """公開してはいけないファイルと値を入れない。値は表示しない。"""
    for path in files:
        if PRIVATE_FILE.search(path):
            yield f"{path}: 公開してはいけないファイル"
            continue
        text = (ROOT / path).read_text(errors="ignore")
        for name, pattern in PRIVATE_TEXT.items():
            for match in pattern.finditer(text):
                yield f"{path}:{text.count(chr(10), 0, match.start()) + 1}: {name}がある"


def check_links(texts):
    for path, text in texts.items():
        for link in LINK.findall(FENCE.sub("", text)):
            if re.match(r"[a-z]+:", link):
                continue
            target, _, anchor = unquote(link).partition("#")
            file = (ROOT / path).parent / target if target else ROOT / path
            if not file.exists():
                yield f"{path}: リンク先がない: {link}"
            elif anchor and anchor not in anchors(file.read_text()):
                yield f"{path}: 見出しがない: {link}"


def check_index(files, texts):
    """docs/ のファイルは、同じフォルダのREADME.mdから必ずたどれる。"""
    for path in files:
        if not path.startswith("docs/") or path.endswith("/README.md"):
            continue
        index = str(Path(path).parent / "README.md")
        if Path(path).name not in LINK.findall(texts.get(index, "")):
            yield f"{path}: {index} に載っていない"


def check_duplicates(texts):
    """同じ文や表の行を、2つの文書に書かない。"""
    seen = {}
    for path, text in texts.items():
        for line in FENCE.sub("", text).splitlines():
            for part in re.split(r"(?<=。)", line):
                key = re.sub(r"[\s*`|]|^[-\d.]+ ", "", part)
                if len(key) < MIN_DUPLICATE:
                    continue
                first = seen.setdefault(key, path)
                if first != path:
                    yield f"{path}: {first} と同じ内容: {part.strip()[:60]}"


def check_plan(text):
    """タスクの番号は重ならず、担当のタグ（ai か human）を1つだけ持つ。"""
    seen = set()
    for task, rest in re.findall(r"^- (v\d+\.\d+-[A-Z]\d+-\d+) (.+)$", text, re.M):
        if task in seen:
            yield f"docs/plan.md: 番号が重なっている: {task}"
        seen.add(task)
        if len(re.findall(r"`(?:ai|human)`", rest)) != 1:
            yield f"docs/plan.md: 担当のタグが1つではない: {task}"


def check_styles(files):
    """色と大きさの直書きはテーマのパッケージだけに置く。"""
    for path in files:
        if not path.startswith("app/src/main/") or not path.endswith(".kt") or path.startswith(THEME):
            continue
        for n, line in enumerate((ROOT / path).read_text().splitlines(), 1):
            if re.search(r"\bColor(\(|\.(?!Unspecified|Transparent)[A-Z])", line):
                yield f"{path}:{n}: 色はテーマに置く: {line.strip()}"
            if re.search(r"\d\.(dp|sp|em)\b", line):
                yield f"{path}:{n}: 大きさはテーマに置く: {line.strip()}"


def check_commits(revisions):
    """コミットの件名とPRのタイトル（環境変数 PR_TITLE）は Conventional Commits の形にする。"""
    subjects = subprocess.run(
        ["git", "log", "--no-merges", "--format=%s", *revisions],
        cwd=ROOT, check=True, capture_output=True, text=True,
    ).stdout.splitlines()
    for subject in [*subjects, *filter(None, [os.environ.get("PR_TITLE")])]:
        if not COMMIT.fullmatch(subject):
            yield f"Conventional Commits の形ではない: {subject}"


def check_trailers(revisions):
    """コミットに、作ったエージェントやセッションの情報を残さない。マージのときにGitHubが作るコミットは除く。"""
    # git log の側で絞ると、-1 が「絞った中の最新」になり、過去のコミットまでさかのぼってしまう
    log = subprocess.run(
        ["git", "log", "--no-merges", "-z", "--format=%cn%n%B", *revisions],
        cwd=ROOT, check=True, capture_output=True, text=True,
    ).stdout
    for commit in log.split("\0"):
        committer, _, body = commit.partition("\n")
        if committer != "GitHub":
            for line in TRAILER.findall(body):
                yield f"コミットに入れない行がある: {line}"


def check_pull_request(branch, title):
    """ブランチ名はコミットと同じ種類で始める。feat のPRは、計画のタスク1つだけを扱う。"""
    if not BRANCH.fullmatch(branch):
        yield f"ブランチ名が「種類/内容」の形ではない: {branch}"
    if title.startswith("feat"):
        tasks = [t.lower() for t in TASK.findall(title)]
        if len(tasks) != 1:
            yield f"feat のPRのタイトルには、計画のタスク番号を1つだけ付ける: {title}"
        elif not branch.startswith(f"feat/{tasks[0]}-"):
            yield f"ブランチ名とPRのタイトルで、タスクの番号が違う: {branch} / {title}"


def main():
    # 引数は git log に渡す範囲。省くと最新のコミットだけを見る
    revisions = sys.argv[1:] or ["-1"]
    files = tracked_files()
    texts = {f: (ROOT / f).read_text() for f in files if f.endswith(".md")}
    errors = [
        *check_private(files),
        *check_links(texts),
        *check_index(files, texts),
        *check_duplicates(texts),
        *check_plan(texts["docs/plan.md"]),
        *check_styles(files),
        *check_commits(revisions),
        *check_trailers(revisions),
        *(check_pull_request(branch, os.environ.get("PR_TITLE", "")) if (branch := os.environ.get("PR_BRANCH")) else []),
    ]
    print("\n".join(errors) or "check.py: 問題なし")
    return bool(errors)


if __name__ == "__main__":
    sys.exit(main())
