async function init() {
    await Api.requireLogin();
    await loadStats();
}

async function loadStats(params = new URLSearchParams()) {
    const data = await Api.request(`/api/statistics/personal?${params.toString()}`);
    document.getElementById("summary").innerHTML = `
        <div class="metric"><span>总场次</span><strong>${data.totalGames || 0}</strong></div>
        <div class="metric"><span>胜场</span><strong>${data.winGames || 0}</strong></div>
        <div class="metric"><span>胜率</span><strong>${Api.percent(data.winRate)}</strong></div>
    `;
    renderRoleStats(data.roleStats || []);
    renderRecords(data.records || []);
}

function renderRoleStats(items) {
    const mount = document.getElementById("roleStats");
    mount.innerHTML = items.length ? items.map(item => `
        <div class="card">
            <strong>${Api.escapeHtml(item.roleName)}</strong>
            <div class="meta">
                <span>${Api.escapeHtml(item.campName)}</span>
                <span>${item.winGames}/${item.totalGames} 胜</span>
                <span>${Api.percent(item.winRate)}</span>
            </div>
        </div>
    `).join("") : `<p class="muted">暂无角色统计</p>`;
}

function renderRecords(items) {
    const mount = document.getElementById("records");
    mount.innerHTML = items.length ? items.map(record => `
        <div class="card">
            <strong>${Api.escapeHtml(record.roomName || `对局 ${record.recordId}`)}</strong>
            <div class="meta">
                <span>${Api.statusLabel(record.recordStatus)}</span>
                <span>获胜：${Api.escapeHtml(record.winnerCamp || "未结束")}</span>
                <span>${Api.formatDate(record.startTime)}</span>
            </div>
            <div class="actions">
                <a href="/review.html?recordId=${record.recordId}">复盘</a>
            </div>
        </div>
    `).join("") : `<p class="muted">暂无历史对局</p>`;
}

document.getElementById("filterForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const params = new URLSearchParams();
    ["startDate", "endDate", "roleName", "campName"].forEach(key => {
        if (form.get(key)) {
            params.set(key, form.get(key));
        }
    });
    try {
        await loadStats(params);
    } catch (error) {
        Api.toast(error.message, true);
    }
});

document.getElementById("resetBtn").addEventListener("click", async () => {
    document.getElementById("filterForm").reset();
    await loadStats();
});

init().catch(error => Api.toast(error.message, true));
