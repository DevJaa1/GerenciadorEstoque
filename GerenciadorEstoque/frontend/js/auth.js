/* ========================================================
   StockSys - Autenticação JWT, Sessão e Menu Global
   ======================================================== */

(function verificarSessaoInicial() {
    const token = localStorage.getItem("token");
    if (!token) {
        window.location.replace("../html/login.html");
    }
})();

function limparSessao() {
    localStorage.removeItem("token");
    localStorage.removeItem("usuarioLogado");
}

function obterHeadersAutenticados(headersOriginais = {}) {
    const token = localStorage.getItem("token");
    const headers = new Headers(headersOriginais);
    if (token) {
        headers.set("Authorization", `Bearer ${token}`);
    }
    return headers;
}

async function authFetch(url, options = {}) {
    const config = {
        ...options,
        headers: obterHeadersAutenticados(options.headers)
    };

    const resposta = await fetch(url, config);

    if (resposta.status === 401) {
        limparSessao();
        alert("Sua sessão expirou ou você não está autenticado. Faça login novamente.");
        window.location.replace("../html/login.html");
        throw new Error("Não autorizado (401)");
    }

    return resposta;
}

document.addEventListener("DOMContentLoaded", () => {
    try {
        const usuarioRaw = localStorage.getItem("usuarioLogado");
        if (usuarioRaw) {
            const usuario = JSON.parse(usuarioRaw);
            if (usuario && usuario.nome) {
                document.querySelectorAll(".user-name").forEach(el => {
                    el.textContent = usuario.nome;
                });
            }
        }
    } catch (e) {
        console.warn("Não foi possível ler os dados do usuário logado:", e);
    }

    document.querySelectorAll(".logout").forEach(link => {
        link.addEventListener("click", () => {
            limparSessao();
        });
    });

    const menuToggle = document.getElementById("menuToggleBtn");
    const closeMenu = document.getElementById("closeMenuBtn");
    const sidebar = document.getElementById("sidebar");

    if (menuToggle && sidebar) {
        menuToggle.addEventListener("click", () => sidebar.classList.add("open"));
    }
    if (closeMenu && sidebar) {
        closeMenu.addEventListener("click", () => sidebar.classList.remove("open"));
    }
});

window.authFetch = authFetch;
window.limparSessao = limparSessao;
