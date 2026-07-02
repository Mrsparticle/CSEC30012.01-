const roomId = Api.qs("roomId");
let recordId = Api.qs("recordId");
let me = null;
let room = null;
let review = null;

async function init() {
    me = await Api.requireLogin();
    if (!roomId) {
        Api.toast("缺少 roomId", true);
        return;
    }
    room = await Api.request(`/api/games/rooms/${roomId}`);
    recordId = recordId || room.recordId;
    if (!recordId) {
        location.href = `/room.html?roomId=${roomId}`;
        return;
    }
    document.getElementById("roomLink").href = `/room.html?roomId=${roomId}`;
    document.getElementById("reviewLink").href = `/review.html?recordId=${recordId}`;
    const canJudge = me.roleType === "JUDGE" || me.roleType === "ADMIN";
    ["nightPanel", "votePanel", "finishPanel"].forEach(id => document.getElementById(id).classList.toggle("hidden", !canJudge));
    await loadReview();
}

async function loadReview() {
    review = await Api.request(`/api/games/records/${recordId}`);
    document.getElementById("gameTitle").textContent = room.roomName;
    document.getElementById("gameMeta").textContent = `房间码 ${room.roomCode} · ${Api.statusLabel(room.roomStatus)} · 记录 ${recordId}`;
    renderRoles();
    renderMemberSelects();
    renderVotes();
    renderEvents();
}

function renderRoles() {
    const roles = review.roles || [];
    const memberMap = new Map((room.members || []).map(user => [user.userId, user]));
    document.getElementById("roleList").innerHTML = roles.length ? roles.map(role => {
        const user = memberMap.get(role.userId) || {};
        return `
            <div class="card">
                <strong>${Api.escapeHtml(user.nickname || user.username || `用户${role.userId}`)}</strong>
                <div class="meta">
                    <span>${Api.escapeHtml(role.roleName)}</span>
                    <span>${Api.escapeHtml(role.campName)}</span>
                    <span class="tag ${role.alive ? "good" : "bad"}">${role.alive ? "存活" : "出局"}</span>
                </div>
            </div>`;
    }).join("") : `<p class="muted">普通玩家在对局结束前仅能看到自己的角色。</p>`;
}

function renderMemberSelects() {
    const options = [`<option value="">无</option>`].concat((room.members || []).map(user => `<option value="${user.userId}">${Api.escapeHtml(user.nickname || user.username)}</option>`)).join("");
    document.getElementById("actorSelect").innerHTML = options;
    document.getElementById("targetSelect").innerHTML = options;
}

function renderVotes() {
    const members = room.members || [];
    const targetOptions = [`<option value="">弃票</option>`].concat(members.map(user => `<option value="${user.userId}">${Api.escapeHtml(user.nickname || user.username)}</option>`)).join("");
    document.getElementById("voteRows").innerHTML = members.map(user => `
        <div class="vote-row">
            <label>投票人
                <input value="${Api.escapeHtml(user.nickname || user.username)}" disabled>
            </label>
            <label>投给
                <select data-voter="${user.userId}">${targetOptions}</select>
            </label>
        </div>
    `).join("");
}

function renderEvents() {
    const events = review.events || [];
    document.getElementById("eventList").innerHTML = events.length ? events.map(event => `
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

document.getElementById("eventForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
        await Api.request(`/api/games/rooms/${roomId}/events`, {
            method: "POST",
            body: {
                recordId: Number(recordId),
                roundNo: Number(form.get("roundNo")),
                phase: "NIGHT",
                eventType: form.get("eventType"),
                actorId: form.get("actorId") ? Number(form.get("actorId")) : null,
                targetId: form.get("targetId") ? Number(form.get("targetId")) : null,
                resultText: form.get("resultText"),
                markTargetDead: form.get("markTargetDead") === "on"
            }
        });
        Api.toast("夜间行动已记录");
        await loadReview();
    } catch (error) {
        Api.toast(error.message, true);
    }
});

document.getElementById("voteForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const votes = {};
    document.querySelectorAll("#voteRows select[data-voter]").forEach(select => {
        if (select.value) {
            votes[select.dataset.voter] = Number(select.value);
        }
    });
    try {
        const result = await Api.request(`/api/games/rooms/${roomId}/votes`, {
            method: "POST",
            body: {
                recordId: Number(recordId),
                roundNo: Number(form.get("roundNo")),
                votes
            }
        });
        const el = document.getElementById("voteResult");
        el.classList.remove("hidden");
        el.textContent = result.tie ? "平票，无人出局" : `出局玩家：${result.eliminatedUserId || "无"}${result.winnerCamp ? `，${result.winnerCamp}获胜` : ""}`;
        await loadReview();
    } catch (error) {
        Api.toast(error.message, true);
    }
});

document.getElementById("finishForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
        const record = await Api.request(`/api/games/rooms/${roomId}/finish`, {
            method: "POST",
            body: {
                recordId: Number(recordId),
                winnerCamp: form.get("winnerCamp")
            }
        });
        const el = document.getElementById("finishResult");
        el.classList.remove("hidden");
        el.textContent = `${record.winnerCamp} 获胜`;
        await loadReview();
    } catch (error) {
        Api.toast(error.message, true);
    }
});

init().catch(error => Api.toast(error.message, true));
