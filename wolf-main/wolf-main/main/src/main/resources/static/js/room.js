const roomId = Api.qs("roomId");
let me = null;
let room = null;

async function init() {
    me = await Api.requireLogin();
    if (!roomId) {
        Api.toast("缺少 roomId", true);
        return;
    }
    await loadRoom();
}

async function loadRoom() {
    room = await Api.request(`/api/games/rooms/${roomId}`);
    document.getElementById("roomTitle").textContent = room.roomName;
    document.getElementById("roomMeta").textContent = `房间码 ${room.roomCode} · ${Api.statusLabel(room.roomStatus)} · ${room.currentPlayers}/${room.maxPlayers} 人 · ${room.templateName || ""}`;
    document.getElementById("memberList").innerHTML = room.members.map(user => `
        <div class="card">
            <strong>${Api.escapeHtml(user.nickname || user.username)}</strong>
            <div class="meta">
                <span>${Api.escapeHtml(user.username)}</span>
                <span>${Api.roleLabel(user.roleType)}</span>
                ${user.userId === room.judgeId ? `<span class="tag good">法官</span>` : ""}
            </div>
        </div>
    `).join("");
    const canJudge = me.roleType === "JUDGE" || me.roleType === "ADMIN";
    document.getElementById("assignBtn").classList.toggle("hidden", !canJudge || room.roomStatus === "PLAYING" || room.roomStatus === "FINISHED");
    const gameLink = document.getElementById("gameLink");
    if (room.recordId) {
        gameLink.href = `/game.html?roomId=${room.roomId}&recordId=${room.recordId}`;
        gameLink.classList.remove("hidden");
        document.getElementById("reviewLink").href = `/review.html?recordId=${room.recordId}`;
        document.getElementById("reviewLink").classList.remove("hidden");
        await loadRole();
    }
}

async function loadRole() {
    try {
        const role = await Api.request(`/api/games/rooms/${roomId}/role`);
        document.getElementById("myRole").innerHTML = `
            <strong>${Api.escapeHtml(role.roleName)}</strong>
            <div class="meta">
                <span>${Api.escapeHtml(role.campName)}</span>
                <span>${role.alive ? "存活" : "出局"}</span>
            </div>
            <p>${Api.escapeHtml(role.roleDescription || "")}</p>`;
    } catch (error) {
        document.getElementById("myRole").textContent = error.message;
    }
}

document.getElementById("assignBtn").addEventListener("click", async () => {
    try {
        const record = await Api.request(`/api/games/rooms/${roomId}/assign-roles`, { method: "POST" });
        Api.toast("角色已分配");
        location.href = `/game.html?roomId=${roomId}&recordId=${record.recordId}`;
    } catch (error) {
        Api.toast(error.message, true);
    }
});

document.getElementById("refreshBtn").addEventListener("click", () => loadRoom().catch(error => Api.toast(error.message, true)));
init().catch(error => Api.toast(error.message, true));
