# Java → AI

Java 程序员转型 AI 的实战系列：
## 已完成

| # | 项目       | 代码                                                       |
|---|----------|----------------------------------------------------------|
| 1 | AI 对话聊天窗 | [`projects/01-ai-chat`](projects/01-ai-chat)             |
| 2 | AI 文案生成器 | [`projects/02-ai-copywriter`](projects/02-ai-copywriter) |

## #1 本地启动

### 1. 配置 API Key

```bash
export AI_API_KEY=sk-your-key
```

默认对接 DeepSeek（OpenAI 兼容协议）。切换厂商只需改 `projects/01-ai-chat/backend/src/main/resources/application.yml` 里的 `ai.base-url` 与 `ai.model`：

| 厂商 | base-url | model 示例 |
|------|----------|------------|
| DeepSeek | `https://api.deepseek.com/v1` | `deepseek-chat` |
| 通义（兼容模式） | `https://dashscope.aliyuncs.com/compatible-mode/v1` | `qwen-plus` |
| OpenAI | `https://api.openai.com/v1` | `gpt-4o-mini` |

也可参考 [`projects/01-ai-chat/.env.example`](projects/01-ai-chat/.env.example)。

### 2. 启动

```bash
cd projects/01-ai-chat/backend
mvn spring-boot:run
```

端口 `8888`。打开 http://localhost:8888/（页面在 `backend/src/main/resources/static/`，勿单独起前端）。

自检：http://localhost:8888/api/health

## #2 本地启动

```bash
export AI_API_KEY=sk-your-key
cd projects/02-ai-copywriter/backend
mvn spring-boot:run
```

端口 `8889`。打开 http://localhost:8889/

支持朋友圈、小红书、公众号三个平台及专业、轻松、种草、故事四种文案风格。模型厂商配置方式与 #1 相同。
