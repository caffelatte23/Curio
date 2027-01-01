import { createMcpHandler, McpServer } from "@modelcontextprotocol/server";
import { registerAddIdeas } from "./add-ideas";
import { registerListItems } from "./list-items";

/** Claudeのコネクタの窓口。誰が呼んだかは、ここに来る前に確かめてある。 */
export function serveMcp(request: Request, env: Pick<Env, "DB">): Promise<Response> {
  const handler = createMcpHandler(() => {
    const server = new McpServer({ name: "Curio", version: "0.3.0" });
    registerAddIdeas(server, env.DB);
    registerListItems(server, env.DB);
    return server;
  });
  return handler.fetch(request);
}
