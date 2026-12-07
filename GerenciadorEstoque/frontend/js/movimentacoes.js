const API_MOV = "http://localhost:8080/movimentacoes";
const API_PROD = "http://localhost:8080/produtos";
let movimentacoesLista = [];
let filtroTipo = "TODOS";

document.addEventListener("DOMContentLoaded", () => {
    const busca = document.getElementById("buscaMovimentacao");
    const btnTodas = document.getElementById("filtroTodas");
    const btnEntradas = document.getElementById("filtroEntradas");
    const btnSaidas = document.getElementById("filtroSaidas");

    if (busca) busca.addEventListener("input", renderizarMovimentacoes);

    function setFiltro(tipo, btn) {
        filtroTipo = tipo;
        [btnTodas, btnEntradas, btnSaidas].forEach(b => b && b.classList.remove("active"));
        if (btn) btn.classList.add("active");
        renderizarMovimentacoes();
    }

    if (btnTodas) btnTodas.addEventListener("click", () => setFiltro("TODOS", btnTodas));
    if (btnEntradas) btnEntradas.addEventListener("click", () => setFiltro("ENTRADA", btnEntradas));
    if (btnSaidas) btnSaidas.addEventListener("click", () => setFiltro("SAIDA", btnSaidas));

    carregarMovimentacoes();
});

async function carregarMovimentacoes() {
    const tbody = document.getElementById("tabelaMovimentacoes");
    try {
        const resp = await authFetch(API_MOV);
        if (!resp.ok) throw new Error("Erro ao listar movimentações");
        movimentacoesLista = await resp.json();
        renderizarMovimentacoes();
    } catch (e) {
        console.error(e);
        if (tbody) {
            tbody.innerHTML = `<tr><td colspan="6" style="text-align:center;color:var(--danger);">Erro ao carregar movimentações.</td></tr>`;
        }
    }
}

function renderizarMovimentacoes() {
    const tbody = document.getElementById("tabelaMovimentacoes");
    const termo = (document.getElementById("buscaMovimentacao")?.value || "").toLowerCase().trim();
    if (!tbody) return;

    const filtradas = movimentacoesLista.filter(m => {
        const prodNome = (m.produto?.nomeProduto || "").toLowerCase();
        const motivo = (m.motivo || "").toLowerCase();
        const matchTexto = prodNome.includes(termo) || motivo.includes(termo);
        const matchTipo = filtroTipo === "TODOS" || m.tipo === filtroTipo;
        return matchTexto && matchTipo;
    });

    if (filtradas.length === 0) {
        tbody.innerHTML = `<tr><td colspan="6" style="text-align:center;">Nenhuma movimentação encontrada.</td></tr>`;
        return;
    }

    tbody.innerHTML = "";
    filtradas.forEach(m => {
        const isEntrada = m.tipo === "ENTRADA";
        const badgeClass = isEntrada ? "ok" : "critical";
        const prefix = isEntrada ? "+" : "-";
        const dataFmt = m.dataHora
            ? new Date(m.dataHora).toLocaleString("pt-BR")
            : "-";

        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>#${m.id}</td>
            <td><strong>${m.produto?.nomeProduto || "Produto"}</strong></td>
            <td><span class="status-badge ${badgeClass}">${m.tipo}</span></td>
            <td><strong>${prefix}${m.quantidade}</strong> un.</td>
            <td>${m.motivo || "-"}</td>
            <td>${dataFmt}</td>
        `;
        tbody.appendChild(tr);
    });
}

async function abrirModalMovimentacao(tipoInicial = "ENTRADA") {
    document.getElementById("movTipoSelect").value = tipoInicial;
    document.getElementById("modalMovTitulo").textContent =
        tipoInicial === "ENTRADA" ? "Registrar Entrada" : "Registrar Saída";
    document.getElementById("movQuantidade").value = "";
    document.getElementById("movMotivo").value = "";
    document.getElementById("modalMovimentacao").style.display = "flex";

    const select = document.getElementById("movProdutoSelect");
    try {
        const resp = await authFetch(API_PROD);
        const produtos = await resp.json();
        select.innerHTML = '<option value="">Selecione um produto...</option>';
        produtos.forEach(p => {
            const opt = document.createElement("option");
            opt.value = p.id;
            opt.textContent = `${p.nomeProduto} (Estoque: ${p.quantidadeItens || 0} un.)`;
            select.appendChild(opt);
        });
    } catch (e) {
        console.error(e);
        select.innerHTML = '<option value="">Erro ao carregar produtos</option>';
    }
}

function fecharModalMovimentacao() {
    document.getElementById("modalMovimentacao").style.display = "none";
}

async function registrarMovimentacao(event) {
    event.preventDefault();
    const tipo = document.getElementById("movTipoSelect").value;
    const idPrd = document.getElementById("movProdutoSelect").value;
    const quantidade = parseInt(document.getElementById("movQuantidade").value) || 0;
    const description = document.getElementById("movMotivo").value.trim();

    if (!idPrd || quantidade <= 0) {
        alert("Selecione um produto e informe uma quantidade válida.");
        return;
    }

    const url = `${API_MOV}?idPrd=${idPrd}&tipo=${tipo}&quantidade=${quantidade}&description=${encodeURIComponent(description)}`;
    try {
        const resp = await authFetch(url, { method: "POST" });
        if (resp.ok) {
            alert("Movimentação registrada com sucesso!");
            fecharModalMovimentacao();
            carregarMovimentacoes();
        } else {
            const err = await resp.json().catch(() => ({}));
            alert(err.message || "Erro ao registrar movimentação.");
        }
    } catch (e) {
        console.error(e);
        alert("Falha de conexão ao registrar movimentação.");
    }
}
