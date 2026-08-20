# #2 AI 文案生成器

基于 Spring Boot + LangChain4j 的多平台文案生成工具。输入主题后，可生成朋友圈、小红书或公众号候选文案，支持专业、轻松、种草、故事四种风格和一键复制。

## 启动

```bash
export AI_API_KEY=sk-your-key
cd backend
mvn spring-boot:run
```

浏览器打开：**http://localhost:8889/**

自检：`http://localhost:8889/api/health` 应返回 `{"status":"ok"}`。

默认使用 DeepSeek。切换厂商时，修改 `backend/src/main/resources/application.yml` 中的 `ai.base-url` 和 `ai.model`：

| 厂商       | base-url                                            | model 示例        |
|----------|-----------------------------------------------------|-----------------|
| DeepSeek | `https://api.deepseek.com/v1`                       | `deepseek-chat` |
| 通义兼容     | `https://dashscope.aliyuncs.com/compatible-mode/v1` | `qwen-plus`     |
| OpenAI   | `https://api.openai.com/v1`                         | `gpt-4o-mini`   |

前端由 Spring Boot 托管，文件位于 `backend/src/main/resources/static/`，无需单独启动。
