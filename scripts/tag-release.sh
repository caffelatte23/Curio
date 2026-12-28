#!/usr/bin/env bash
# アプリの版が上がっていたら、上がる直前のコミットに前の版のタグを打つ。
# 使い方: scripts/tag-release.sh <pushの前のコミット> <pushの後のコミット>
set -euo pipefail

file=app/build.gradle.kts
version() { git show "$1:$file" | sed -nE 's/^ *versionName = "([0-9]+\.[0-9]+\.[0-9]+)"$/\1/p'; }

for commit in $(git rev-list --reverse --first-parent "$1..$2" -- "$file"); do
  old=$(version "$commit^")
  new=$(version "$commit")
  if [ -z "$old" ] || [ -z "$new" ]; then
    echo "versionName を読めない: $commit" >&2
    exit 1
  fi
  [ "$old" = "$new" ] && continue
  # 打ち直しはしない。手で打ったタグがあれば、それを残す
  if [ -n "$(git ls-remote --tags origin "refs/tags/v$old")" ]; then
    echo "v$old はもうある"
    continue
  fi
  git push origin "$commit^:refs/tags/v$old"
done
