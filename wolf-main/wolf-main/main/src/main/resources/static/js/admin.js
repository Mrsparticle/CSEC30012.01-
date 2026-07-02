async function init() {
    await Api.requireLogin(["ADMIN"]);
    await loadAll();
}

async function loadAll() {
    await Promise.all([loadGlobalStats(), loadUsers()]);
}

async function loadGlobalStats() {
    const data = await Api.request("/api/statistics/global");
    document.getElementById("globalSummary").innerHTML = `
        <div class="metric"><span>总完结场次</span><strong>${data.totalGames || 0}</strong></div>
        <div class="metric"><span>活跃用户</span><strong>${data.activeUsers || 0}</strong></div>
        <div class="metric"><span>角色样本</span><strong>${(data.roleStats || []).length}</strong></div>
    `;
    document.getElementById("campStats").innerHTML = (data.campStats || []).length ? data.campStats.map(item => `
        <div class="card">
            <strong>${Api.escapeHtml(item.campName)}</strong>
            <div class="meta"><span>${item.winGames} 胜</span><span>${Api.percent(item.winRate)}</span></div>
        </div>
    `).join("") : `<p class="muted">暂无阵营统计</p>`;
    document.getElementById("roleStats").innerHTML = (data.roleStats || []).length ? data.roleStats.map(item => `
        <div class="card">
            <strong>${Api.escapeHtml(item.roleName)}</strong>
            <div class="meta">
                <span>${Api.escapeHtml(item.campName)}</span>
                <span>${item.winGames}/${item.totalGames}</span>
                <span>${Api.percent(item.winRate)}</span>
            </div>
        </div>
    `).join("") : `<p class="muted">暂无角色统计</p>`;
}

async function loadUsers(params = new URLSearchParams()) {
    const users = await Api.request(`/api/users/list?${params.toString()}`);
    document.getElementById("userRows").innerHTML = users.map(user => `
        <tr>
            <td>${user.userId}</td>
            <td>${Api.escapeHtml(user.username)}</td>
            <td>${Api.escapeHtml(user.nickname)}</td>
            <td>
                <select data-role="${user.userId}">
                    ${["PLAYER", "JUDGE", "ADMIN"].map(role => `<option value="${role}" ${role === user.roleType ? "selected" : ""}>${Api.roleLabel(role)}</option>`).join("")}
                </select>
            </td>
            <td><span class="tag ${user.accountStatus === "ENABLED" ? "good" : "bad"}">${Api.statusLabel(user.accountStatus)}</span></td>
            <td>
                <div class="actions">
                    <button class="secondary small" type="button" data-status="${user.userId}" data-next="${user.accountStatus === "ENABLED" ? "DISABLED" : "ENABLED"}">${user.accountStatus === "ENABLED" ? "禁用" : "启用"}</button>
                    <button class="secondary small" type="button" data-password="${user.userId}">重置密码</button>
                </div>
            </td>
        </tr>
    `).join("");
    bindUserActions();
}

function bindUserActions() {
    document.querySelectorAll("[data-role]").forEach(select => {
        select.addEventListener("change", async () => {
            try {
                await Api.request(`/api/users/${select.dataset.role}/role`, {
                    method: "PUT",
                    body: { roleType: select.value }
                });
                Api.toast("角色已更新");
            } catch (error) {
                Api.toast(error.message, true);
            }
        });
    });
    document.querySelectorAll("[data-status]").forEach(button => {
        button.addEventListener("click", async () => {
            try {
                await Api.request(`/api/users/${button.dataset.status}/status`, {
                    method: "PUT",
                    body: { accountStatus: button.dataset.next }
                });
                Api.toast("状态已更新");
                await loadUsers(currentFilter());
            } catch (error) {
                Api.toast(error.message, true);
            }
        });
    });
    document.querySelectorAll("[data-password]").forEach(button => {
        button.addEventListener("click", async () => {
            const password = prompt("输入新密码（至少 6 位）");
            if (!password) {
                return;
            }
            try {
                await Api.request(`/api/users/${button.dataset.password}/password`, {
                    method: "PUT",
                    body: { password }
                });
                Api.toast("密码已重置");
            } catch (error) {
                Api.toast(error.message, true);
            }
        });
    });
}

function currentFilter() {
    const form = new FormData(document.getElementById("userFilter"));
    const params = new URLSearchParams();
    ["keyword", "roleType", "accountStatus"].forEach(key => {
        if (form.get(key)) {
            params.set(key, form.get(key));
        }
    });
    return params;
}

document.getElementById("userFilter").addEventListener("submit", async (event) => {
    event.preventDefault();
    try {
        await loadUsers(currentFilter());
    } catch (error) {
        Api.toast(error.message, true);
    }
});

document.getElementById("refreshBtn").addEventListener("click", () => loadAll().catch(error => Api.toast(error.message, true)));
init().catch(error => Api.toast(error.message, true));
