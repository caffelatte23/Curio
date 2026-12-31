import { exports } from "cloudflare:workers";
import { expect, it } from "vitest";

it("決めていないパスには404を返す", async () => {
  const response = await exports.default?.fetch("https://curio.test/");
  expect(response?.status).toBe(404);
});
