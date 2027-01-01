import { env } from "cloudflare:workers";
import { expect, it } from "vitest";
import { callApi } from "./call-api";

it.each([
  ["なし", ""],
  ["違うトークン", "Bearer wrong"],
  ["途中まで同じトークン", `Bearer ${env.APP_TOKEN.slice(0, -1)}`],
  ["空のトークン", "Bearer "],
  ["違う方式", `Basic ${env.APP_TOKEN}`],
])("%sなら401", async (_, Authorization) => {
  const response = await callApi("/api/sync", { headers: { Authorization } });

  expect(response.status).toBe(401);
  expect(response.headers.get("WWW-Authenticate")).toBe("Bearer");
});

it("トークンの設定が空なら、何を送っても401", async () => {
  const response = await callApi("/api/sync", { headers: { Authorization: "Bearer " } }, { ...env, APP_TOKEN: "" });

  expect(response.status).toBe(401);
});

it("トークンが合えば通り、知らないパスは404", async () => {
  expect((await callApi("/api/unknown")).status).toBe(404);
});
