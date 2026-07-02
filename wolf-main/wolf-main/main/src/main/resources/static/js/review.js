const recordId = Api.qs("recordId");

async function init() {
    await Api.requireLogin();
    if (!recordId) {
        Api.toast("缺少 recordId", true);
        return;
    }
    const review = await Api.request(`/api/games/records/${recordId}`);
    const record = review.record || {};
    document.getElementById("recordMeta").textContent = `${record.roomName || ""} · ${record.roomCode || ""} · ${Api.statusLabel(record.recordStatus)} · 获胜阵营：${record.winnerCamp || "未结束"}`;
    if (record.roomId) {
        document.getElementById("backLink").href = `/room.html?roomId=${record.roomId}`;
    }
    renderRoles(review.roles || []);
    renderEvents(review.events || []);
}

function renderRoles(roles) {
    const mount = document.getElementById("roles");
    mount.innerHTML = roles.length ? roles.map(role => `
        <div class="card">
            <strong>用户 ${role.userId}</strong>
            <div class="meta">
                <span>${Api.escapeHtml(role.roleName)}</span>
                <span>${Api.escapeHtml(role.campName)}</span>
                <span class="tag ${role.alive ? "good" : "bad"}">${role.alive ? "存活" : "出局"}</span>
            </div>
            <p>${Api.escapeHtml(role.roleDescription || "")}</p>
        </div>
    `).join("") : `<p class="muted">对局结束前仅展示与你相关的信息。</p>`;
}

function renderEvents(events) {
    const mount = document.getElementById("events");
    mount.innerHTML = events.length ? events.map(event => `
        <div class="timeline-item">
            <strong>第 ${event.roundNo} 轮 · ${Api.escapeHtml(event.phase)} · ${Api.escapeHtml(event.eventType)}</strong>
            <div class="meta">
                <span>行动者 ${event.actorId || "-"}</span>
                <span>目标 ${event.targetId || "-"}</span>
                <span>${Api.formatDate(event.createdAt)}</span>
            </div>
            <div>${Api.escapeHtml(event.resultText || event.eventPayload || "")}</div>
        </div>
    `).join("") : `<p class="muted">暂无事件</p>`;
}

init().catch(error => Api.toast(error.message, true));
