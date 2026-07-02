const Api = (() => {
    async function request(path, options = {}) {
        const headers = options.headers || {};
        const init = {
            credentials: "include",
            ...options,
            headers
        };
        if (init.body && !(init.body instanceof FormData)) {
            init.headers = { "Content-Type": "application/json", ...headers };
            init.body = JSON.stringify(init.body);
        }
        const response = await fetch(path, init);
        const text = await response.text();
        let payload = null;
        try {
            payload = text ? JSON.parse(text) : null;
        } catch (error) {
            throw new Error(text || "请求失败");
        }
        if (!response.ok || !payload || payload.code !== 0) {
            const message = payload && payload.message ? payload.message : "请求失败";
            if (response.status === 401 || (payload && payload.code === 401)) {
                clearSession();
                if (!location.pathname.endsWith("/index.html") && location.pathname !== "/") {
                    location.href = "/index.html";
                }
            }
            throw new Error(message);
        }
        return payload.data;
    }

    function saveSession(user) {
        localStorage.setItem("werewolfUser", JSON.stringify(user));
    }

    function sessionUser() {
        try {
            return JSON.parse(localStorage.getItem("werewolfUser") || "null");
        } catch (error) {
            return null;
        }
    }

    function clearSession() {
        localStorage.removeItem("werewolfUser");
    }

    async function requireLogin(roles) {
        const me = await request("/api/users/me");
        saveSession(me);
        if (roles && roles.length && !roles.includes(me.roleType)) {
            toast("无权限访问该页面", true);
            setTimeout(() => location.href = "/lobby.html", 400);
            throw new Error("forbidden");
        }
        renderNav(me);
        return me;
    }

    function renderNav(user) {
        const mount = document.querySelector("[data-nav]");
        if (!mount) {
            return;
        }
        const items = [
            ["大厅", "/lobby.html", true],
            ["模板", "/template.html", user.roleType === "JUDGE" || user.roleType === "ADMIN"],
            ["战绩", "/stats.html", true],
            ["后台", "/admin.html", user.roleType === "ADMIN"]
        ].filter(item => item[2]);
        mount.innerHTML = `
            <div class="inner">
                <a class="brand" href="/lobby.html">狼人杀对局信息系统</a>
                <div class="nav">
                    ${items.map(item => `<a class="${location.pathname === item[1] ? "active" : ""}" href="${item[1]}">${item[0]}</a>`).join("")}
                    <span class="tag">${escapeHtml(user.nickname || user.username)} · ${roleLabel(user.roleType)}</span>
                    <button class="secondary small" data-logout>退出</button>
                </div>
            </div>`;
        mount.querySelector("[data-logout]").addEventListener("click", async () => {
            try {
                await request("/api/users/logout", { method: "POST" });
            } catch (error) {
                // Session may already be gone.
            }
            clearSession();
            location.href = "/index.html";
        });
    }

    function toast(message, error = false) {
        const old = document.querySelector(".toast");
        if (old) {
            old.remove();
        }
        const el = document.createElement("div");
        el.className = `toast${error ? " error" : ""}`;
        el.textContent = message;
        document.body.appendChild(el);
        setTimeout(() => el.remove(), 2600);
    }

    function qs(name) {
        return new URLSearchParams(location.search).get(name);
    }

    function escapeHtml(value) {
        return String(value ?? "")
            .replaceAll("&", "&amp;")
            .replaceAll("<", "&lt;")
            .replaceAll(">", "&gt;")
            .replaceAll('"', "&quot;")
            .replaceAll("'", "&#39;");
    }

    function roleLabel(role) {
        return ({ PLAYER: "玩家", JUDGE: "法官", ADMIN: "管理员" })[role] || role;
    }

    function statusLabel(status) {
        return ({
            WAITING: "等待中",
            FULL: "已满员",
            PLAYING: "进行中",
            FINISHED: "已结束",
            CANCELLED: "已取消",
            ENABLED: "启用",
            DISABLED: "禁用"
        })[status] || status || "-";
    }

    function formatDate(value) {
        if (!value) {
            return "-";
        }
        return String(value).replace("T", " ").slice(0, 19);
    }

    function percent(value) {
        const n = Number(value || 0);
        return `${(n * 100).toFixed(1)}%`;
    }

    return {
        request,
        saveSession,
        sessionUser,
        clearSession,
        requireLogin,
        renderNav,
        toast,
        qs,
        escapeHtml,
        roleLabel,
        statusLabel,
        formatDate,
        percent
    };
})();
