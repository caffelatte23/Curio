import { createExecutionContext } from "cloudflare:test";
import { env } from "cloudflare:workers";
import worker from "../src/index";

/** アプリと同じ形で、入口から呼ぶ。 */
export function callApi(path: string, init: RequestInit = {}, bindings: Env = env) {
  const headers = { Authorization: `Bearer ${env.APP_TOKEN}`, ...init.headers };
  const request = new Request(new URL(path, "https://curio.test"), { ...init, headers });
  return worker.fetch(request as Parameters<typeof worker.fetch>[0], bindings, createExecutionContext());
}
