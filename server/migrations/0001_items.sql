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
