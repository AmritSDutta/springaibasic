# AGENTS.md

Guidance for AI coding agents working in `spring-ai-demo` (`springaibasic`).
Keep detailed user-facing docs in `docs/` — link there rather than duplicating tables or guides here.

## Rules
- Git Restrictions: Never run `git commit`, `git push`, `git stash`, `git reset --hard`, `git checkout .`, `git clean -f`, or any state-mutating/discarding command. Only `git status` (and read-only `git diff`/`git log` when needed) is permitted; staging, committing, and pushing are for the human engineer.
- No Subagents: Never spawn subagents (`invoke_subagent`, `manage_subagents`); execute all research, edits, and verification in the primary context.
- Token Efficiency & Edits: Use tokens minimally , stay concise, direct, and technical—no preamble, pleasantries, or repeated instructions. Make surgical edits without re-emitting unchanged code.
- Docs Sync: Keep code changes and docs (`docs/`, `README.md`, `AGENTS.md`) in sync.

## Snapshot

- Project: `spring-ai-demo` (`spring.ai.example:0.0.2-SNAPSHOT`), single-module Gradle build
- Stack: Java `27` (toolchain), Gradle wrapper `9.1.0`, Spring Boot `4.2.1`, Spring AI BOM `2.1.1` (uses `https://repo.spring.io/snapshot`)
- Base package: `spring.ai.example.spring_ai_demo`
- Entry point: `src/main/java/spring/ai/example/spring_ai_demo/SpringAiDemoApplication.java`
- Config: `src/main/resources/application.properties`
- Tests: `src/test/java/spring/ai/example/spring_ai_demo/SpringAiDemoApplicationTests.java` (single `contextLoads()` test)
- Docs: `docs/` (`docs7` site configured by `docs/docs.json`)

## Commands

Run from repo root (use `.\gradlew.bat` on Windows PowerShell, `./gradlew` on Unix):

- Build: `./gradlew build`
- Compile without tests: `./gradlew classes testClasses`
- Run app: `./gradlew bootRun` (requires `OPENAI_API_KEY` env var; ChromaDB at `http://localhost:8000` for vector/RAG routes)
- Run tests: `./gradlew test` (`SpringAiDemoApplicationTests` mocks `ChromaVectorStore` via `@MockitoBean` and sets `spring.ai.openai.api-key=test-key`, so no live ChromaDB or API key is required)
- Preview docs: `npx docs7 dev docs --port 3333` (Node.js 20.19+)

## Source of Truth (`docs/`)

Read only what you need; do not duplicate full docs elsewhere:

- `docs/index.mdx` — overview, stack versions, directory tree
- `docs/installation.mdx` — build, run, test, verification URLs
- `docs/configuration.mdx` — `application.properties`, env vars, ChromaDB, commented MCP keys
- `docs/endpoints.mdx` — all 11 `GET /ai/*` endpoints, defaults, behaviors, caveats
- `docs/architecture.mdx` — Mermaid request flows, advisor/memory design, unused scaffolds

## Architecture & Conventions

- One controller per pattern under `src/main/java/spring/ai/example/spring_ai_demo/controller/`. Most controllers are package-private; `ChromaDbController`, `EmbeddingController`, and `OrchestratorController` are `public`.
- Isolated in-memory chat history: every chat controller constructs its own `MessageWindowChatMemory.builder().maxMessages(5).build()` and attaches `MessageChatMemoryAdvisor`. Conversation memory is not shared across controllers and does not persist across restarts.
- Per-request RAG advisor: `ChatRagController`, `ChatAdvisorController`, `ChatWithGuardrailController`, and `ChatWithModerationController` attach `QuestionAnswerAdvisor.builder(vectorStore).build()` per request.
- ChromaDB schema: `spring.ai.vectorstore.chroma.initialize-schema=true` — creates the `WineReviews` collection automatically on startup if missing.
- Hardcoded model/endpoint values outside properties:
  - OpenAI moderation model `"omni-moderation-latest"` in `ChatWithGuardrailController` and `ChatWithModerationController`.
  - CoAP URI `"coap://localhost/example"` in `coap/CoapClientConfig.java`.

## Known Quirks (Do Not Copy Blindly or Miss When Debugging)

- `ChatWithGuardrailController.classifyModeration` uses `.findAny().orElse(false)` (only inspects one result) and does not catch exceptions; `ChatWithModerationController` uses `.anyMatch(...)` and fails closed (exception → `true` → HTTP `403`).
- `ChromaDbController.queryWithMeta` concatenates `meta_query` directly into `filterExpression("title == '" + meta_query + "'")` (unsafe for untrusted input / single quotes).
- `EmbeddingController.embed` calls `embedForResponse(List.of(message, message))` (duplicates input) and logs to `System.out`.
- `OrchestratorController` accepts `conversationId` without passing `ChatMemory.CONVERSATION_ID`, injects unused `VectorStore`, and has Step 1 prompt mention "advisors" with no `QuestionAnswerAdvisor` attached.
- `ChatMcpController` accepts `conversationId` without passing `ChatMemory.CONVERSATION_ID`, injects unused `VectorStore`, and has `ToolCallbackProvider` wiring commented out (along with `spring.ai.mcp.client.*` in `application.properties`). Its system prompt contains a typo (`"tolls"`).
- `ChatAdvisorController` blocks the word `"wine"` via `SafeGuardAdvisor`, and leaves `.tools(new WineTool(this.vectorStore))` commented out.
- `spring-ai-pdf-document-reader` is declared in `build.gradle` and `CoapClientConfig` registers a `CoapClient` bean, but neither is wired into any controller.

## Rules for Changes

- Never read, commit, or log `.env*` files, API keys, or secrets.
- Keep edits scoped to the task; match existing Spring Boot / Spring AI style rather than introducing speculative abstractions.
- When changing versions, dependencies, config keys, or endpoints, update the corresponding `docs/*.mdx` file (and `README.md` only if quick-start facts or the endpoint matrix changed).
- When editing `docs/`:
  - Keep every `.mdx` page listed in `docs/docs.json` under `navigation.groups[].pages` (no orphans, omit `.mdx` extension).
  - Include YAML `title` and `description` frontmatter plus an `# H1`.
  - Use `<Tree>` instead of ASCII directory trees.
  - Keep Mermaid diagrams strict-mode safe (quoted labels, no `<br/>`, no blank lines, no `%%` comments).
