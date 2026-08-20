(() => {
  // Same-origin when page is served by Spring (port 8888).
  // If opened via Live Server / other port, fall back to backend.
  const API_BASE = window.AI_CHAT_API_BASE
    || ((location.port === "8888" || location.port === "") ? "" : "http://localhost:8888");
  const STREAM_URL = `${API_BASE}/api/chat/stream`;

  const messagesEl = document.getElementById("messages");
  const form = document.getElementById("chatForm");
  const input = document.getElementById("input");
  const sendBtn = document.getElementById("sendBtn");
  const stopBtn = document.getElementById("stopBtn");
  const clearBtn = document.getElementById("clearBtn");
  const themeBtn = document.getElementById("themeBtn");
  const themeLabel = document.getElementById("themeLabel");

  /** @type {{role: string, content: string}[]} */
  let messages = [];
  /** @type {AbortController | null} */
  let abortController = null;

  const THEME_KEY = "ai-chat-theme";

  function initTheme() {
    const saved = localStorage.getItem(THEME_KEY);
    const theme = saved === "dark" || saved === "light" ? saved : "light";
    applyTheme(theme);
  }

  function applyTheme(theme) {
    document.documentElement.setAttribute("data-theme", theme);
    localStorage.setItem(THEME_KEY, theme);
    themeLabel.textContent = theme === "light" ? "暗色" : "亮色";
  }

  function toggleTheme() {
    const current = document.documentElement.getAttribute("data-theme") || "light";
    applyTheme(current === "light" ? "dark" : "light");
  }

  function renderEmpty() {
    messagesEl.innerHTML = "";
    const empty = document.createElement("div");
    empty.className = "empty";
    empty.textContent = "打个招呼吧。回复会以流式打字机效果出现。";
    messagesEl.appendChild(empty);
  }

  function clearEmpty() {
    const empty = messagesEl.querySelector(".empty");
    if (empty) empty.remove();
  }

  function appendBubble(role, content, { streaming = false, error = false } = {}) {
    clearEmpty();
    const bubble = document.createElement("div");
    bubble.className = `bubble ${error ? "error" : role}${streaming ? " streaming" : ""}`;
    bubble.textContent = content;
    messagesEl.appendChild(bubble);
    messagesEl.scrollTop = messagesEl.scrollHeight;
    return bubble;
  }

  function setStreaming(busy) {
    sendBtn.disabled = busy;
    stopBtn.hidden = !busy;
    input.disabled = busy;
  }

  function autoResize() {
    input.style.height = "auto";
    input.style.height = `${Math.min(input.scrollHeight, 160)}px`;
  }

  /** SSE: strip only one optional space after "data:" (keep token leading spaces). */
  function sseDataPayload(line) {
    let piece = line.slice(5);
    if (piece.startsWith(" ")) {
      piece = piece.slice(1);
    }
    return piece;
  }

  /** Unwrap JSON payload from backend: {"c":" token"} or "token". */
  function unwrapSseData(data) {
    if (data == null) return "";
    try {
      const parsed = JSON.parse(data);
      if (typeof parsed === "string") return parsed;
      if (parsed && typeof parsed.c === "string") return parsed.c;
    } catch {
      // fall through for plain text / error messages
    }
    return data;
  }

  /**
   * Parse SSE text buffer; returns { events, rest }
   * @param {string} buffer
   */
  function consumeSse(buffer) {
    const events = [];
    let rest = buffer;
    while (true) {
      const idx = rest.search(/\r?\n\r?\n/);
      if (idx === -1) break;
      const raw = rest.slice(0, idx);
      rest = rest.slice(idx).replace(/^\r?\n\r?\n/, "");
      const event = { event: "message", data: "", hasData: false };
      for (const line of raw.split(/\r?\n/)) {
        if (line.startsWith("event:")) {
          event.event = line.slice(6).trim();
        } else if (line.startsWith("data:")) {
          const piece = sseDataPayload(line);
          event.data = event.hasData ? `${event.data}\n${piece}` : piece;
          event.hasData = true;
        }
      }
      // Keep whitespace-only tokens (e.g. English " ")
      if (event.hasData || event.event !== "message") {
        events.push(event);
      }
    }
    return { events, rest };
  }

  function appendStreamChunk(assistantBubble, chunk) {
    if (chunk == null || chunk === "") return;
    // use textContent += so UI updates each token (streaming)
    assistantBubble.textContent += chunk;
    messagesEl.scrollTop = messagesEl.scrollHeight;
  }

  async function streamChat(userText) {
    messages.push({ role: "user", content: userText });
    appendBubble("user", userText);

    const assistantBubble = appendBubble("assistant", "", { streaming: true });
    let assistantText = "";

    abortController = new AbortController();
    setStreaming(true);

    try {
      const response = await fetch(STREAM_URL, {
        method: "POST",
        headers: { "Content-Type": "application/json", Accept: "text/event-stream" },
        body: JSON.stringify({ messages }),
        signal: abortController.signal,
      });

      if (!response.ok) {
        const errText = await response.text();
        throw new Error(errText || `HTTP ${response.status}`);
      }

      const reader = response.body.getReader();
      const decoder = new TextDecoder();
      let buffer = "";

      while (true) {
        const { done, value } = await reader.read();
        if (done) break;
        buffer += decoder.decode(value, { stream: true });
        const { events, rest } = consumeSse(buffer);
        buffer = rest;

        for (const ev of events) {
          if (ev.event === "error") {
            throw new Error(unwrapSseData(ev.data) || "stream error");
          }
          if (ev.event === "done" || ev.data === "[DONE]") {
            continue;
          }
          if (ev.event === "message" && ev.hasData) {
            const piece = unwrapSseData(ev.data);
            assistantText += piece;
            appendStreamChunk(assistantBubble, piece);
          }
        }
      }

      // Flush trailing buffer without final blank line
      if (buffer.length > 0) {
        const { events } = consumeSse(buffer + "\n\n");
        for (const ev of events) {
          if (ev.event === "message" && ev.hasData && ev.data !== "[DONE]") {
            const piece = unwrapSseData(ev.data);
            assistantText += piece;
            appendStreamChunk(assistantBubble, piece);
          }
        }
      }

      assistantBubble.classList.remove("streaming");
      if (!assistantText) {
        assistantText = "（模型没有返回内容）";
        assistantBubble.textContent = assistantText;
      }
      messages.push({ role: "assistant", content: assistantText });
    } catch (err) {
      assistantBubble.classList.remove("streaming");
      if (err.name === "AbortError") {
        if (assistantText) {
          messages.push({ role: "assistant", content: assistantText });
          assistantBubble.textContent = `${assistantText}\n\n（已停止）`;
        } else {
          assistantBubble.remove();
          appendBubble("assistant", "已停止生成。", { error: true });
        }
      } else {
        if (assistantText) {
          messages.push({ role: "assistant", content: assistantText });
        } else {
          assistantBubble.remove();
        }
        appendBubble("assistant", `出错了：${err.message || err}`, { error: true });
      }
    } finally {
      abortController = null;
      setStreaming(false);
      input.focus();
    }
  }

  form.addEventListener("submit", (e) => {
    e.preventDefault();
    const text = input.value.trim();
    if (!text || abortController) return;
    input.value = "";
    autoResize();
    streamChat(text);
  });

  input.addEventListener("keydown", (e) => {
    if (e.key === "Enter" && !e.shiftKey) {
      e.preventDefault();
      form.requestSubmit();
    }
  });

  input.addEventListener("input", autoResize);

  stopBtn.addEventListener("click", () => {
    if (abortController) abortController.abort();
  });

  clearBtn.addEventListener("click", () => {
    if (abortController) abortController.abort();
    messages = [];
    renderEmpty();
  });

  themeBtn.addEventListener("click", toggleTheme);

  initTheme();
  renderEmpty();
  input.focus();
})();
