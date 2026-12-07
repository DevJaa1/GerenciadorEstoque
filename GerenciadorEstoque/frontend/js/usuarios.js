const API_USUARIOS = "http://localhost:8080/usuarios";
let usuariosLista = [];
let usuarioEditandoId = null;

document.addEventListener("DOMContentLoaded", () => {
    const busca = document.getElementById("buscaUsuario");
    if (busca) {
        busca.addEventListener("input", renderizarUsuarios);
    }
    carregarUsuarios();
});

async function carregarUsuarios() {
    const tbody = document.getElementById("tabelaUsuarios");
    try {
        const resp = await authFetch(API_USUARIOS);
        if (!resp.ok) throw new Error("Erro ao listar usuários");
        usuariosLista = await resp.json();
        renderizarUsuarios();
    } catch (e) {
        console.error(e);
        if (tbody) {
            tbody.innerHTML = `<tr><td colspan="7" style="text-align:center;color:var(--danger);">Erro ao carregar usuários.</td></tr>`;
        }
    }
}

function renderizarUsuarios() {
    const tbody = document.getElementById("tabelaUsuarios");
    const termo = (document.getElementById("buscaUsuario")?.value || "").toLowerCase().trim();
    if (!tbody) return;

    const filtrados = usuariosLista.filter(u =>
        (u.nome || "").toLowerCase().includes(termo) ||
        (u.email || "").toLowerCase().includes(termo) ||
        (u.login || "").toLowerCase().includes(termo)
    );

    if (filtrados.length === 0) {
        tbody.innerHTML = `<tr><td colspan="7" style="text-align:center;">Nenhum usuário encontrado.</td></tr>`;
        return;
    }

    tbody.innerHTML = "";
    filtrados.forEach(u => {
        const statusClass = u.contaAtiva ? "ok" : "critical";
        const statusText = u.contaAtiva ? "Ativa" : "Desativada";

        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>#${u.id}</td>
            <td><strong>${u.nome}</strong></td>
            <td>${u.usuario}</td>
            <td>${u.login}</td>
            <td>${u.email || "-"}</td>
            <td><span class="status-badge ${statusClass}">${statusText}</span></td>
            <td>
                <button class="btn-icon" title="Editar" onclick="editarUsuario(${u.id})"><i class="fas fa-edit"></i></button>
            </td>
        `;
        tbody.appendChild(tr);
    });
}

function abrirModalUsuario() {
    usuarioEditandoId = null;
    document.getElementById("modalUsuarioTitulo").textContent = "Novo Usuário";
    document.getElementById("usuNome").value = "";
    document.getElementById("usuUsuario").value = "";
    document.getElementById("usuLogin").value = "";
    document.getElementById("usuEmail").value = "";
    document.getElementById("usuSenha").value = "";
    document.getElementById("usuSenha").required = true;
    document.getElementById("grupoSenhaUsuario").style.display = "block";
    document.getElementById("usuAtiva").checked = true;
    document.getElementById("modalUsuario").style.display = "flex";
}

function editarUsuario(id) {
    const u = usuariosLista.find(item => item.id === id);
    if (!u) return;
    usuarioEditandoId = id;
    document.getElementById("modalUsuarioTitulo").textContent = `Editar Usuário #${id}`;
    document.getElementById("usuNome").value = u.nome || "";
    document.getElementById("usuUsuario").value = u.usuario || "";
    document.getElementById("usuLogin").value = u.login || "";
    document.getElementById("usuEmail").value = u.email || "";
    document.getElementById("usuSenha").required = false;
    document.getElementById("grupoSenhaUsuario").style.display = "none";
    document.getElementById("usuAtiva").checked = Boolean(u.contaAtiva);
    document.getElementById("modalUsuario").style.display = "flex";
}

function fecharModalUsuario() {
    usuarioEditandoId = null;
    document.getElementById("modalUsuario").style.display = "none";
}

async function salvarUsuario(event) {
    event.preventDefault();
    const isEdicao = usuarioEditandoId !== null;

    const payload = isEdicao
        ? {
            nome: document.getElementById("usuNome").value.trim(),
            usuario: document.getElementById("usuUsuario").value.trim(),
            login: document.getElementById("usuLogin").value.trim(),
            email: document.getElementById("usuEmail").value.trim(),
            contaAtiva: document.getElementById("usuAtiva").checked
        }
        : {
            nome: document.getElementById("usuNome").value.trim(),
            usuario: document.getElementById("usuUsuario").value.trim(),
            login: document.getElementById("usuLogin").value.trim(),
            email: document.getElementById("usuEmail").value.trim(),
            senhausuario: document.getElementById("usuSenha").value,
            contaAtiva: document.getElementById("usuAtiva").checked
        };

    const url = isEdicao ? `${API_USUARIOS}/${usuarioEditandoId}` : API_USUARIOS;
    try {
        const resp = await authFetch(url, {
            method: isEdicao ? "PUT" : "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        if (resp.ok) {
            alert(isEdicao ? "Usuário atualizado!" : "Usuário cadastrado com sucesso!");
            fecharModalUsuario();
            carregarUsuarios();
        } else {
            const txt = await resp.text();
            alert("Erro ao salvar usuário: " + txt);
        }
    } catch (e) {
        console.error(e);
        alert("Falha de conexão ao salvar usuário.");
    }
}
