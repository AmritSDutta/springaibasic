# springaibasic

Spring Boot + Spring AI demo application (`spring-ai-demo`) illustrating OpenAI chat, memory advisors, embeddings, ChromaDB vector search, RAG, tool calling, moderation/guardrails, prompt chaining, and an MCP client scaffold.

Each REST controller under `/ai/*` focuses on one pattern so you can inspect and run examples independently.

## Quick facts

- **Java**: 27 (Gradle toolchain)
- **Build**: Gradle wrapper `9.1.0`
- **Framework**: Spring Boot `4.2.1` · Spring AI `2.1.1`
- **Vector DB**: ChromaDB (`http://localhost:8000`, collection `WineReviews`)
- **Extras**: Actuator + Prometheus metrics, springdoc OpenAPI UI, Eclipse Californium CoAP client config

## Quick start

1. Ensure **Java 27** is available (Gradle uses the configured toolchain).
2. Set `OPENAI_API_KEY` in your shell environment.
3. Start ChromaDB with a `WineReviews` collection if you plan to call vector-store or RAG endpoints.
4. Build and run:

   ```bash
   ./gradlew bootRun
   ```

   On Windows PowerShell:

   ```powershell
   .\gradlew.bat bootRun
   ```

5. Verify:
   - Health: `http://localhost:8080/actuator/health`
   - Swagger UI: `http://localhost:8080/swagger-ui.html` (redirects to `http://localhost:8080/swagger-ui/index.html`)
   - OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Endpoints at a glance

| Endpoint | Pattern |
|---|---|
| `GET /ai/chat` | Chat with 5-message window memory |
| `GET /ai/wine_explore` | Tool calling (`WineQuery`) + structured output |
| `GET /ai/rag` | RAG via `QuestionAnswerAdvisor` |
| `GET /ai/advisor` | Custom RAG prompt template + `SafeGuardAdvisor` |
| `GET /ai/chroma` | Direct Chroma similarity search |
| `GET /ai/chroma/meta` | Similarity search with `title` metadata filter |
| `GET /ai/embedding` | OpenAI embedding generation |
| `GET /ai/guardrail` | Pre/post moderation returning plain text |
| `GET /ai/moderation` | Pre/post moderation returning HTTP `200`/`403` |
| `GET /ai/chain` | 3-step sequential prompt chain |
| `GET /ai/mcp/wine_explore` | Async MCP tool-callback scaffold (wiring commented out) |

## Documentation

Full guides live in [`docs/`](docs/index.mdx) (a docs7 site):

- [Overview](docs/index.mdx) — scope, stack, and project layout
- [Installation](docs/installation.mdx) — prerequisites, build, run, test, and verify
- [Configuration](docs/configuration.mdx) — `application.properties`, environment variables, and ChromaDB settings
- [Endpoints](docs/endpoints.mdx) — query parameters, defaults, sample `curl` calls, and caveats
- [Architecture](docs/architecture.mdx) — request flows, advisor/memory behavior, and unused scaffolds

To preview the docs site locally: `npx docs7 dev docs --port 3333` (requires Node.js 20.19+).

For AI coding agents working in this repo, see [AGENTS.md](AGENTS.md).
