import { z } from "zod";

export const State = z.enum(["proposed", "skipped", "box", "started", "designing", "building", "done"]);
export const Size = z.enum(["weekend", "two_weekends", "month"]);

/**
 * 次の番号を求める式。書き込みと同じ文の中に入れ、番号が重ならないようにする。
 * 1つの文で2行以上を書くと、どの行も同じ番号になって弾かれる。
 */
export const NEXT_SEQ = "(SELECT COALESCE(MAX(seq), 0) + 1 FROM items)";

/** 重なりを見るための題名。全角と半角、大文字と小文字、空白の違いをなくす。 */
export function titleKey(title: string): string {
  return title.normalize("NFKC").toLowerCase().trim().replace(/\s+/g, " ");
}
