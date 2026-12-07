const API_CATEGORIAS = "http://localhost:8080/categorias";
let categoriasLista = [];
let categoriaEditandoId = null;

document.addEventListener("DOMContentLoaded", () => {
    const buscaInput = document.getElementById("buscaCategoria");
    if (buscaInput) {
        buscaInput.addEventListener("input", renderizarCategorias);
    }
    carregarCategorias();
});

async function carregarCategorias() {
    const tbody = document.getElementById("tabelaCategorias");
    try {
        const resp = await authFetch(`${API_CATEGORIAS}?size=100`);
        if (!resp.ok) throw new Error("Erro ao listar categorias");
        const data = await resp.json();
        categoriasLista = data.content ? data.content : data;
        renderizarCategorias();
    } catch (e) {
        console.error(e);
        if (tbody) {
            tbody.innerHTML = `<tr><td colspan="4" style="text-align:center;color:var(--danger);">Erro ao carregar categorias.</td></tr>`;
        }
    }
}

function renderizarCategorias() {
    const tbody = document.getElementById("tabelaCategorias");
    const termo = (document.getElementById("buscaCategoria")?.value || "").toLowerCase().trim();
    if (!tbody) return;

    const filtradas = categoriasLista.filter(c =>
        c.nomeCategoria.toLowerCase().includes(termo) ||
        (c.descricao && c.descricao.toLowerCase().includes(termo))
    );

    if (filtradas.length === 0) {
        tbody.innerHTML = `<tr><td colspan="4" style="text-align:center;">Nenhuma categoria encontrada.</td></tr>`;
        return;
    }

    tbody.innerHTML = "";
    filtradas.forEach(c => {
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>#${c.id}</td>
            <td><strong>${c.nomeCategoria}</strong></td>
            <td>${c.descricao || ""}</td>
            <td>
                <button class="btn-icon" title="Editar" onclick="editarCategoria(${c.id})"><i class="fas fa-edit"></i></button>
                <button class="btn-icon btn-excluir" title="Excluir" style="color: var(--danger);" onclick="excluirCategoria(${c.id})"><i class="fas fa-trash"></i></button>
            </td>
        `;
        tbody.appendChild(tr);
    });
}

function abrirModalCategoria() {
    categoriaEditandoId = null;
    document.getElementById("modalCategoriaTitulo").textContent = "Nova Categoria";
    document.getElementById("nomeCategoria").value = "";
    document.getElementById("descricaoCategoria").value = "";
    document.getElementById("modalCategoria").style.display = "flex";
}

function editarCategoria(id) {
    const cat = categoriasLista.find(c => c.id === id);
    if (!cat) return;
    categoriaEditandoId = id;
    document.getElementById("modalCategoriaTitulo").textContent = `Editar Categoria #${id}`;
    document.getElementById("nomeCategoria").value = cat.nomeCategoria || "";
    document.getElementById("descricaoCategoria").value = cat.descricao || "";
    document.getElementById("modalCategoria").style.display = "flex";
}

function fecharModalCategoria() {
    categoriaEditandoId = null;
    document.getElementById("modalCategoria").style.display = "none";
}

async function salvarCategoria(event) {
    event.preventDefault();
    const payload = {
        nomeCategoria: document.getElementById("nomeCategoria").value.trim(),
        descricao: document.getElementById("descricaoCategoria").value.trim()
    };

    const isEdicao = categoriaEditandoId !== null;
    const url = isEdicao ? `${API_CATEGORIAS}/${categoriaEditandoId}` : API_CATEGORIAS;

    try {
        const resp = await authFetch(url, {
            method: isEdicao ? "PUT" : "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        if (resp.ok) {
            alert(isEdicao ? "Categoria atualizada!" : "Categoria criada com sucesso!");
            fecharModalCategoria();
            carregarCategorias();
        } else {
            const err = await resp.json().catch(() => ({}));
            alert(err.message || "Erro ao salvar categoria.");
        }
    } catch (e) {
        console.error(e);
        alert("Falha de conexão ao salvar categoria.");
    }
}

async function excluirCategoria(id) {
    if (!confirm(`Deseja excluir a categoria #${id}?`)) return;
    try {
        const resp = await authFetch(`${API_CATEGORIAS}/${id}`, { method: "DELETE" });
        if (resp.ok) {
            alert("Categoria excluída!");
            carregarCategorias();
        } else {
            const err = await resp.json().catch(() => ({}));
            alert(err.message || "Não foi possível excluir (verifique se há produtos vinculados).");
        }
    } catch (e) {
        console.error(e);
        alert("Erro de conexão ao excluir.");
    }
}
