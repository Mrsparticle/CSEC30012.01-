let currentUser = null;
let templates = [];

async function init() {
    currentUser = await Api.requireLogin();
    document.getElementById("judgePanel").classList.toggle("hidden", !(currentUser.roleType === "JUDGE" || currentUser.roleType === "ADMIN"));
    await loadTemplates();
    await loadRooms();
}

async function loadTemplates() {
    templates = await Api.request("/api/games/templates");
    const select = document.getElementById("templateSelect");
    select.innerHTML = templates.map(t => `<option value="${t.templateId}" data-count="${t.playerCount}">${Api.escapeHtml(t.templateName)}（${t.playerCount}人）</option>`).join("");
    const syncPlayers = () => {
        const selected = select.options[select.selectedIndex];
        document.getElementById("maxPlayersInput").value = selected ? selected.dataset.count : "";
    };
    select.addEventListener("change", syncPlayers);
    syncPlayers();
}

async function loadRooms() {
    const [waiting, mine] = await Promise.all([
        Api.request("/api/games/rooms"),
        Api.request("/api/games/rooms/my")
    ]);
    renderRooms(document.getElementById("waitingRooms"), waiting);
    renderRooms(document.getElementById("myRooms"), mine);
}

function renderRooms(mount, rooms) {
    if (!rooms.length) {
        mount.innerHTML = `<p class="muted">暂无房间</p>`;
        return;
    }
    mount.innerHTML = rooms.map(room => `
        <article class="card room-card">
            <div>
                <strong>${Api.escapeHtml(room.roomName)}</strong>
                <span class="tag">${Api.statusLabel(room.roomStatus)}</span>
            </div>
            <div class="meta">
                <span>房间码 ${Api.escapeHtml(room.roomCode)}</span>
                <span>${room.currentPlayers}/${room.maxPlayers} 人</span>
                <span>${Api.escapeHtml(room.templateName || "")}</span>
            </div>
            <div class="actions">
                <a href="/room.html?roomId=${room.roomId}">进入等待室</a>
                ${room.recordId ? `<a href="/game.html?roomId=${room.roomId}&recordId=${room.recordId}">进入控制台</a>` : ""}
            </div>
        </article>
    `).join("");
}

document.getElementById("createRoomForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
        const room = await Api.request("/api/games/rooms", {
            method: "POST",
            body: {
                roomName: form.get("roomName"),
                templateId: Number(form.get("templateId")),
                maxPlayers: Number(form.get("maxPlayers"))
            }
        });
        location.href = `/room.html?roomId=${room.roomId}`;
    } catch (error) {
        Api.toast(error.message, true);
    }
});

document.getElementById("joinRoomForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
        const room = await Api.request(`/api/games/rooms/${encodeURIComponent(form.get("roomCode"))}/join`, { method: "POST" });
        location.href = `/room.html?roomId=${room.roomId}`;
    } catch (error) {
        Api.toast(error.message, true);
    }
});

document.getElementById("refreshBtn").addEventListener("click", () => loadRooms().catch(error => Api.toast(error.message, true)));
init().catch(error => Api.toast(error.message, true));
