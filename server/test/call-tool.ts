import { env } from "cloudflare:workers";
import { serveMcp } from "../src/mcp";

interface ToolResult {
  isError?: boolean;
  content: { type: string; text: string }[];
  structuredContent?: unknown;
}

/** Claudeと同じ形で /mcp を呼ぶ。応答はイベントの形で1つ返る。 */
export async function rpc<T>(method: string, params: object = {}): Promise<T> {
  const response = await serveMcp(
    new Request("https://curio.test/mcp", {
      method: "POST",
      headers: { Accept: "application/json, text/event-stream", "Content-Type": "application/json" },
      body: JSON.stringify({ jsonrpc: "2.0", id: 1, method, params }),
    }),
    env,
  );
  const data = /^data: (.*)$/m.exec(await response.text())?.[1] ?? "{}";
  return JSON.parse(data).result;
}

export function callTool(name: string, args: object) {
  return rpc<ToolResult>("tools/call", { name, arguments: args });
}
