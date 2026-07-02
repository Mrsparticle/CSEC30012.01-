const loginTab = document.getElementById("loginTab");
const registerTab = document.getElementById("registerTab");
const loginForm = document.getElementById("loginForm");
const registerForm = document.getElementById("registerForm");

function show(mode) {
    const login = mode === "login";
    loginTab.classList.toggle("active", login);
    registerTab.classList.toggle("active", !login);
    loginForm.classList.toggle("hidden", !login);
    registerForm.classList.toggle("hidden", login);
}

loginTab.addEventListener("click", () => show("login"));
registerTab.addEventListener("click", () => show("register"));

loginForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const form = new FormData(loginForm);
    try {
        const user = await Api.request("/api/users/login", {
            method: "POST",
            body: {
                username: form.get("username"),
                password: form.get("password")
            }
        });
        Api.saveSession(user);
        location.href = "/lobby.html";
    } catch (error) {
        Api.toast(error.message, true);
    }
});

registerForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const form = new FormData(registerForm);
    try {
        await Api.request("/api/users/register", {
            method: "POST",
            body: {
                username: form.get("username"),
                nickname: form.get("nickname"),
                password: form.get("password"),
                roleType: form.get("roleType")
            }
        });
        const user = await Api.request("/api/users/login", {
            method: "POST",
            body: {
                username: form.get("username"),
                password: form.get("password")
            }
        });
        Api.saveSession(user);
        location.href = "/lobby.html";
    } catch (error) {
        Api.toast(error.message, true);
    }
});

if (Api.sessionUser()) {
    Api.request("/api/users/me").then((me) => {
        Api.saveSession(me);
        location.href = "/lobby.html";
    }).catch(() => Api.clearSession());
}
