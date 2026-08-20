# #1 AI 对话聊天窗

Spring Boot + LangChain4j 流式对话

## 启动

```bash
export AI_API_KEY=sk-xxx
cd backend
mvn spring-boot:run
```

浏览器打开：**http://localhost:8888/**

自检：`http://localhost:8888/api/health` 应返回 `{"status":"ok"}`。

切换厂商：改 `backend/src/main/resources/application.yml` 的 `ai.base-url` / `ai.model`。

前端文件在 `backend/src/main/resources/static/`，不要单独起前端服务。
