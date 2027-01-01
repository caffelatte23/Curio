// D1の表をそろえてから、サーバーを公開する。何度動かしても同じ形になる。
import { execFileSync } from "node:child_process";
import { existsSync } from "node:fs";

const DATABASE = "curio";
/** シークレットを入れるときだけ置く。なければ、前に入れた値のまま公開する。 */
const SECRETS = ".env.deploy";

const cf = (args, stdout = "inherit") =>
  execFileSync("npx", ["cf", ...args], { stdio: ["inherit", stdout, "inherit"], encoding: "utf8" });

const databases = JSON.parse(cf(["d1", "list", "--name", DATABASE], "pipe"));
// --name は一部が同じものも返す
const database =
  databases.find(({ name }) => name === DATABASE) ?? JSON.parse(cf(["d1", "create", "--name", DATABASE], "pipe"));

// 新しいコードが、まだない列を読まないよう、表を先に変える
cf(["d1", "migrations", "apply", database.uuid]);
cf(["deploy", ...(existsSync(SECRETS) ? ["--secrets-file", SECRETS] : [])]);
