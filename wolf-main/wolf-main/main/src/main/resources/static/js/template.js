const sample = [
    { roleName: "狼人", campName: "狼人阵营", count: 2, description: "夜晚共同击杀一名玩家" },
    { roleName: "预言家", campName: "好人阵营", count: 1, description: "夜晚查验一名玩家阵营" },
    { roleName: "村民", campName: "好人阵营", count: 3, description: "通过发言和投票找出狼人" }
];

async function init() {
    await Api.requireLogin(["JUDGE", "ADMIN"]);
    fillSample();
    await loadTemplates();
}

async function loadTemplates() {
    const templates = await Api.request("/api/games/templates");
    const mount = document.getElementById("templateList");
    mount.innerHTML = templates.length ? templates.map(t => `
        <div class="card">
            <strong>${Api.escapeHtml(t.templateName)}</strong>
            <div class="meta">
                <span>${t.playerCount} 人</span>
                <span>${t.isPublic ? "公开" : "私有"}</span>
            </div>
            <div class="actions">
                <button class="secondary small" type="button" data-edit="${t.templateId}">编辑</button>
            </div>
        </div>
    `).join("") : `<p class="muted">暂无模板</p>`;
    mount.querySelectorAll("[data-edit]").forEach(button => {
        button.addEventListener("click", () => {
            const item = templates.find(t => String(t.templateId) === button.dataset.edit);
            editTemplate(item);
        });
    });
}

function editTemplate(template) {
    const form = document.getElementById("templateForm");
    form.templateId.value = template.templateId;
    form.templateName.value = template.templateName;
    form.playerCount.value = template.playerCount;
    form.isPublic.checked = Boolean(template.isPublic);
    try {
        form.roleConfigJson.value = JSON.stringify(JSON.parse(template.roleConfigJson), null, 2);
    } catch (error) {
        form.roleConfigJson.value = template.roleConfigJson;
    }
    document.getElementById("formTitle").textContent = "编辑模板";
}

function fillSample() {
    const form = document.getElementById("templateForm");
    form.templateId.value = "";
    form.templateName.value = "6人自定义局";
    form.playerCount.value = "6";
    form.isPublic.checked = true;
    form.roleConfigJson.value = JSON.stringify(sample, null, 2);
    document.getElementById("formTitle").textContent = "新建模板";
}

document.getElementById("templateForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const form = event.currentTarget;
    let json = form.roleConfigJson.value;
    try {
        json = JSON.stringify(JSON.parse(json));
    } catch (error) {
        Api.toast("角色配置不是合法 JSON", true);
        return;
    }
    const body = {
        templateName: form.templateName.value,
        playerCount: Number(form.playerCount.value),
        roleConfigJson: json,
        isPublic: form.isPublic.checked
    };
    const id = form.templateId.value;
    try {
        await Api.request(id ? `/api/games/templates/${id}` : "/api/games/templates", {
            method: id ? "PUT" : "POST",
            body
        });
        Api.toast("模板已保存");
        fillSample();
        await loadTemplates();
    } catch (error) {
        Api.toast(error.message, true);
    }
});

document.getElementById("newBtn").addEventListener("click", fillSample);
document.getElementById("sampleBtn").addEventListener("click", fillSample);
init().catch(error => Api.toast(error.message, true));
