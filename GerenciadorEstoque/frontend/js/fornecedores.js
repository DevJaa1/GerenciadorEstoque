const API_FORNECEDORES = "http://localhost:8080/fornecedores";
let fornecedoresLista = [];
let fornecedorEditandoId = null;

document.addEventListener("DOMContentLoaded", () => {
    const buscaInput = document.getElementById("buscaFornecedor");
    if (buscaInput) {
        buscaInput.addEventListener("input", renderizarFornecedores);
    }
    carregarFornecedores();
});

async function carregarFornecedores() {
    const tbody = document.getElementById("tabelaFornecedores");
    try {
        const resp = await authFetch(`${API_FORNECEDORES}?size=100`);
        if (!resp.ok) throw new Error("Erro ao listar fornecedores");
        const data = await resp.json();
        fornecedoresLista = data.content ? data.content : data;
        renderizarFornecedores();
    } catch (e) {
        console.error(e);
        if (tbody) {
            tbody.innerHTML = `<tr><td colspan="5" style="text-align:center;color:var(--danger);">Erro ao carregar fornecedores.</td></tr>`;
        }
    }
}

function renderizarFornecedores() {
    const tbody = document.getElementById("tabelaFornecedores");
    const termo = (document.getElementById("buscaFornecedor")?.value || "").toLowerCase().trim();
    if (!tbody) return;

    const filtrados = fornecedoresLista.filter(f =>
        f.nome.toLowerCase().includes(termo) ||
        (f.numeroTelefone && f.numeroTelefone.toLowerCase().includes(termo)) ||
        (f.enderecoFornecedor && f.enderecoFornecedor.toLowerCase().includes(termo))
    );

    if (filtrados.length === 0) {
        tbody.innerHTML = `<tr><td colspan="5" style="text-align:center;">Nenhum fornecedor encontrado.</td></tr>`;
        return;
    }

    tbody.innerHTML = "";
    filtrados.forEach(f => {
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>#${f.id}</td>
            <td><strong>${f.nome}</strong></td>
            <td>${f.numeroTelefone || ""}</td>
            <td>${f.enderecoFornecedor || ""}</td>
            <td>
                <button class="btn-icon" title="Editar" onclick="editarFornecedor(${f.id})"><i class="fas fa-edit"></i></button>
                <button class="btn-icon btn-excluir" title="Excluir" style="color: var(--danger);" onclick="excluirFornecedor(${f.id})"><i class="fas fa-trash"></i></button>
            </td>
        `;
        tbody.appendChild(tr);
    });
}

function abrirModalFornecedor() {
    fornecedorEditandoId = null;
    document.getElementById("modalFornecedorTitulo").textContent = "Novo Fornecedor";
    document.getElementById("nomeFornecedor").value = "";
    document.getElementById("telefoneFornecedor").value = "";
    document.getElementById("enderecoFornecedor").value = "";
    document.getElementById("modalFornecedor").style.display = "flex";
}

function editarFornecedor(id) {
    const forn = fornecedoresLista.find(f => f.id === id);
    if (!forn) return;
    fornecedorEditandoId = id;
    document.getElementById("modalFornecedorTitulo").textContent = `Editar Fornecedor #${id}`;
    document.getElementById("nomeFornecedor").value = forn.nome || "";
    document.getElementById("telefoneFornecedor").value = forn.numeroTelefone || "";
    document.getElementById("enderecoFornecedor").value = forn.enderecoFornecedor || "";
    document.getElementById("modalFornecedor").style.display = "flex";
}

function fecharModalFornecedor() {
    fornecedorEditandoId = null;
    document.getElementById("modalFornecedor").style.display = "none";
}

async function salvarFornecedor(event) {
    event.preventDefault();
    const payload = {
        nome: document.getElementById("nomeFornecedor").value.trim(),
        numeroTelefone: document.getElementById("telefoneFornecedor").value.trim(),
        enderecoFornecedor: document.getElementById("enderecoFornecedor").value.trim()
    };

    const isEdicao = fornecedorEditandoId !== null;
    const url = isEdicao ? `${API_FORNECEDORES}/${fornecedorEditandoId}` : API_FORNECEDORES;

    try {
        const resp = await authFetch(url, {
            method: isEdicao ? "PUT" : "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        if (resp.ok) {
            alert(isEdicao ? "Fornecedor atualizado!" : "Fornecedor cadastrado com sucesso!");
            fecharModalFornecedor();
            carregarFornecedores();
        } else {
            const err = await resp.json().catch(() => ({}));
            alert(err.message || "Erro ao salvar fornecedor.");
        }
    } catch (e) {
        console.error(e);
        alert("Falha de conexão ao salvar fornecedor.");
    }
}

async function excluirFornecedor(id) {
    if (!confirm(`Deseja excluir o fornecedor #${id}?`)) return;
    try {
        const resp = await authFetch(`${API_FORNECEDORES}/${id}`, { method: "DELETE" });
        if (resp.ok) {
            alert("Fornecedor excluído!");
            carregarFornecedores();
        } else {
            const err = await resp.json().catch(() => ({}));
            alert(err.message || "Não foi possível excluir o fornecedor.");
        }
    } catch (e) {
        console.error(e);
        alert("Erro de conexão ao excluir.");
    }
}
