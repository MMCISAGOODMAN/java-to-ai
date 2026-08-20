/*
 * app.js
 *
 * Created on 2026-08-20
 *
 * Copyright (C) 2026 Volkswagen AG, All rights reserved.
 */

(() => {
    const API_BASE = window.AI_COPYWRITER_API_BASE || ((location.port === "8889" || location.port === "")
            ? ""
            : "http://localhost:8889");
    const GENERATE_URL = `${API_BASE}/api/copywriting/generate`;

    const form = document.getElementById("copyForm");
    const topic = document.getElementById("topic");
    const topicCount = document.getElementById("topicCount");
    const audience = document.getElementById("audience");
    const requirements = document.getElementById("requirements");
    const generateBtn = document.getElementById("generateBtn");
    const regenerateBtn = document.getElementById("regenerateBtn");
    const clearBtn = document.getElementById("clearBtn");
    const formError = document.getElementById("formError");
    const emptyState = document.getElementById("emptyState");
    const skeletons = document.getElementById("skeletons");
    const resultCards = document.getElementById("resultCards");
    const toast = document.getElementById("toast");

    let platform = "MOMENTS";
    let tone = "PROFESSIONAL";
    let busy = false;

    function bindOptionGroup(containerId, onSelect) {
        const container = document.getElementById(containerId);
        container.addEventListener("click", (event) => {
            const button = event.target.closest("button[data-value]");
            if (!button || busy) {
                return;
            }
            container.querySelectorAll("button").forEach((item) => item.classList.remove("active"));
            button.classList.add("active");
            onSelect(button.dataset.value);
        });
    }

    bindOptionGroup("platformGroup", (value) => {
        platform = value;
    });
    bindOptionGroup("toneGroup", (value) => {
        tone = value;
    });

    topic.addEventListener("input", () => {
        topicCount.textContent = topic.value.length;
        hideError();
    });

    function setBusy(value) {
        busy = value;
        generateBtn.disabled = value;
        generateBtn.classList.toggle("loading", value);
        generateBtn.querySelector(".button-label").textContent = value ? "正在构思..." : "生成 3 条文案";
        regenerateBtn.disabled = value;
        skeletons.hidden = !value;
        if (value) {
            emptyState.hidden = true;
            resultCards.innerHTML = "";
            regenerateBtn.hidden = true;
        }
    }

    function showError(message) {
        formError.textContent = message;
        formError.hidden = false;
    }

    function hideError() {
        formError.hidden = true;
        formError.textContent = "";
    }

    function requestPayload() {
        return {
            topic: topic.value.trim(),
            platform,
            tone,
            audience: audience.value.trim(),
            requirements: requirements.value.trim(),
        };
    }

    async function generate() {
        if (busy) {
            return;
        }
        const payload = requestPayload();
        if (!payload.topic) {
            showError("先写一个主题，再让 AI 开始构思。");
            topic.focus();
            return;
        }

        hideError();
        setBusy(true);
        try {
            const response = await fetch(GENERATE_URL, {
                method: "POST", headers: {
                    "Content-Type": "application/json", "Accept": "application/json",
                }, body: JSON.stringify(payload),
            });

            const data = await response.json().catch(() => ({}));
            if (!response.ok) {
                throw new Error(data.message || `请求失败（HTTP ${response.status}）`);
            }
            renderCandidates(data);
        } catch (error) {
            emptyState.hidden = false;
            showError(error.message || "生成失败，请稍后再试。");
        } finally {
            setBusy(false);
        }
    }

    function renderCandidates(data) {
        emptyState.hidden = true;
        resultCards.innerHTML = "";
        const candidates = Array.isArray(data.candidates) ? data.candidates : [];

        candidates.forEach((candidate, index) => {
            const card = document.createElement("article");
            card.className = "result-card";

            const top = document.createElement("div");
            top.className = "card-top";

            const number = document.createElement("span");
            number.className = "card-index";
            number.textContent = `OPTION ${String(index + 1).padStart(2, "0")}`;

            const copyButton = document.createElement("button");
            copyButton.type = "button";
            copyButton.className = "copy-btn";
            copyButton.textContent = "复制全文";
            copyButton.addEventListener("click", () => copyCandidate(candidate));

            top.append(number, copyButton);

            const title = document.createElement("h3");
            title.textContent = candidate.title;

            const content = document.createElement("p");
            content.className = "card-content";
            content.textContent = candidate.content;

            card.append(top, title, content);

            const hashtags = Array.isArray(candidate.hashtags) ? candidate.hashtags : [];
            if (hashtags.length > 0) {
                const hashtagBox = document.createElement("div");
                hashtagBox.className = "hashtags";
                hashtags.forEach((tag) => {
                    const item = document.createElement("span");
                    item.className = "hashtag";
                    item.textContent = tag.startsWith("#") ? tag : `#${tag}`;
                    hashtagBox.appendChild(item);
                });
                card.appendChild(hashtagBox);
            }

            const meta = document.createElement("div");
            meta.className = "card-meta";
            meta.textContent = `${data.platform} · ${data.tone} · ${countCharacters(candidate)} 字`;
            card.appendChild(meta);
            resultCards.appendChild(card);
        });

        regenerateBtn.hidden = candidates.length === 0;
    }

    function countCharacters(candidate) {
        const tags = Array.isArray(candidate.hashtags) ? candidate.hashtags.join("") : "";
        return `${candidate.title || ""}${candidate.content || ""}${tags}`.replace(/\s/g, "").length;
    }

    async function copyCandidate(candidate) {
        const hashtags = Array.isArray(candidate.hashtags) && candidate.hashtags.length ? `\n\n${candidate.hashtags.map(
                (tag) => tag.startsWith("#") ? tag : `#${tag}`).join(" ")}` : "";
        const text = `${candidate.title}\n\n${candidate.content}${hashtags}`;

        try {
            await navigator.clipboard.writeText(text);
            showToast("已复制到剪贴板");
        } catch {
            const textarea = document.createElement("textarea");
            textarea.value = text;
            document.body.appendChild(textarea);
            textarea.select();
            document.execCommand("copy");
            textarea.remove();
            showToast("已复制到剪贴板");
        }
    }

    let toastTimer;

    function showToast(message) {
        toast.textContent = message;
        toast.classList.add("show");
        clearTimeout(toastTimer);
        toastTimer = setTimeout(() => toast.classList.remove("show"), 1600);
    }

    function clearAll() {
        if (busy) {
            return;
        }
        form.reset();
        topicCount.textContent = "0";
        platform = "MOMENTS";
        tone = "PROFESSIONAL";
        document.querySelectorAll("#platformGroup .option").forEach((item, index) => {
            item.classList.toggle("active", index === 0);
        });
        document.querySelectorAll("#toneGroup .tone").forEach((item, index) => {
            item.classList.toggle("active", index === 0);
        });
        resultCards.innerHTML = "";
        regenerateBtn.hidden = true;
        emptyState.hidden = false;
        hideError();
        topic.focus();
    }

    form.addEventListener("submit", (event) => {
        event.preventDefault();
        generate();
    });
    regenerateBtn.addEventListener("click", generate);
    clearBtn.addEventListener("click", clearAll);
    topic.focus();
})();
