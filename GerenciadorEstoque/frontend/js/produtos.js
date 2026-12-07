let todosProdutos = [];
let filtroAtivo = 'todos';
let produtoEditandoId = null;
const API_URL = "http://localhost:8080/produtos";

document.addEventListener('DOMContentLoaded', () => {
    const tabelaProdutos = document.getElementById('tabelaProdutos');
    const buscaInput = document.getElementById('buscaProduto');
    const filtroTodos = document.getElementById('filtroTodos');
    const filtroBaixa = document.getElementById('filtroBaixa');
    const filtroEsgotados = document.getElementById('filtroEsgotados');

    async function carregarProdutos() {
        try {
            const resposta = await authFetch(API_URL);
            if (!resposta.ok) {
                throw new Error("Erro ao buscar produtos.");
            }
            todosProdutos = await resposta.json();
            renderizarTabela();
        } catch (erro) {
            console.error("Erro de conexão com o servidor:", erro);
            if (tabelaProdutos) {
                tabelaProdutos.innerHTML = `<tr><td colspan="7" style="text-align: center; color: var(--danger);">Não foi possível carregar os produtos do servidor.</td></tr>`;
            }
        }
    }

    function renderizarTabela() {
        if (!tabelaProdutos) return;
        tabelaProdutos.innerHTML = '';

        const termoBusca = buscaInput ? buscaInput.value.toLowerCase().trim() : '';

        const produtosFiltrados = todosProdutos.filter(p => {
            const matchBusca = p.nomeProduto.toLowerCase().includes(termoBusca) ||
                               (p.descricao && p.descricao.toLowerCase().includes(termoBusca));

            const qtd = p.quantidadeItens || 0;
            if (filtroAtivo === 'baixa') {
                return matchBusca && qtd > 0 && qtd < 10;
            } else if (filtroAtivo === 'esgotados') {
                return matchBusca && qtd === 0;
            }
            return matchBusca;
        });

        if (produtosFiltrados.length === 0) {
            tabelaProdutos.innerHTML = `<tr><td colspan="7" style="text-align: center;">Nenhum produto cadastrado ou encontrado.</td></tr>`;
            return;
        }

        produtosFiltrados.forEach(p => {
            const qtd = p.quantidadeItens || 0;
            let statusClass = 'ok';
            let statusText = 'Adequado';

            if (qtd === 0) {
                statusClass = 'critical';
                statusText = 'Esgotado';
            } else if (qtd < 10) {
                statusClass = 'low';
                statusText = 'Estoque Baixo';
            }

            const precoFormatted = new Intl.NumberFormat('pt-BR', {
                style: 'currency',
                currency: 'BRL'
            }).format(p.precoVenda || 0);

            const catName = p.categoria ? p.categoria.nomeCategoria : 'Sem Categoria';
            const fornecedorName = p.fornecedor ? (p.fornecedor.nome || p.fornecedor.nomeFornecedor || 'Desconhecido') : 'Sem Fornecedor';

            let iconClass = 'fa-box';
            const nomeLower = p.nomeProduto.toLowerCase();
            if (nomeLower.includes('laptop') || nomeLower.includes('notebook') || nomeLower.includes('computador')) {
                iconClass = 'fa-laptop';
            } else if (nomeLower.includes('mouse')) {
                iconClass = 'fa-mouse';
            } else if (nomeLower.includes('teclado')) {
                iconClass = 'fa-keyboard';
            } else if (nomeLower.includes('camisa') || nomeLower.includes('roupa')) {
                iconClass = 'fa-shirt';
            } else if (nomeLower.includes('tenis') || nomeLower.includes('sapato')) {
                iconClass = 'fa-shoe-prints';
            }

            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>#${p.id}</td>
                <td>
                    <div class="product-cell">
                        <div class="product-img"><i class="fas ${iconClass}"></i></div>
                        <div class="product-info">
                            <span class="name">${p.nomeProduto}</span>
                            <span class="brand">${fornecedorName}</span>
                        </div>
                    </div>
                </td>
                <td>${catName}</td>
                <td>${qtd} un.</td>
                <td>${precoFormatted}</td>
                <td><span class="status-badge ${statusClass}">${statusText}</span></td>
                <td>
                    <button class="btn-icon btn-editar" data-id="${p.id}" title="Editar"><i class="fas fa-edit"></i></button>
                    <button class="btn-icon btn-excluir" data-id="${p.id}" title="Excluir" style="color: var(--danger);"><i class="fas fa-trash"></i></button>
                </td>
            `;
            tabelaProdutos.appendChild(tr);
        });

        configurarBotoesAcoes();
    }

    function configurarBotoesAcoes() {
        document.querySelectorAll('.btn-editar').forEach(btn => {
            btn.addEventListener('click', () => {
                const id = parseInt(btn.getAttribute('data-id'));
                const prod = todosProdutos.find(item => item.id === id);
                if (prod) {
                    abrirModalEdicao(prod);
                }
            });
        });

        document.querySelectorAll('.btn-excluir').forEach(btn => {
            btn.addEventListener('click', async () => {
                const id = btn.getAttribute('data-id');
                if (confirm(`Deseja realmente desativar o produto #${id}?`)) {
                    try {
                        const resposta = await authFetch(`${API_URL}/${id}`, {
                            method: 'DELETE'
                        });

                        if (resposta.ok) {
                            alert("Produto removido com sucesso!");
                            carregarProdutos();
                        } else {
                            alert("Não foi possível excluir o produto.");
                        }
                    } catch (erro) {
                        console.error("Erro ao deletar:", erro);
                        alert("Erro de conexão ao tentar excluir.");
                    }
                }
            });
        });
    }

    function alterarFiltroAtivo(novoFiltro, btnClicado) {
        filtroAtivo = novoFiltro;
        [filtroTodos, filtroBaixa, filtroEsgotados].forEach(b => {
            if (b) b.classList.remove('active');
        });
        if (btnClicado) btnClicado.classList.add('active');
        renderizarTabela();
    }

    if (filtroTodos) filtroTodos.addEventListener('click', (e) => alterarFiltroAtivo('todos', e.target));
    if (filtroBaixa) filtroBaixa.addEventListener('click', (e) => alterarFiltroAtivo('baixa', e.target));
    if (filtroEsgotados) filtroEsgotados.addEventListener('click', (e) => alterarFiltroAtivo('esgotados', e.target));
    if (buscaInput) buscaInput.addEventListener('input', renderizarTabela);

    window.carregarProdutos = carregarProdutos;
    carregarProdutos();
});

async function abrirModal() {
    produtoEditandoId = null;
    const modal = document.getElementById('modalProduto');
    const titulo = document.getElementById('modalProdutoTitulo');
    const form = document.getElementById('formProduto');
    const qtdInput = document.getElementById('quantidadeItens');

    if (form) form.reset();
    if (titulo) titulo.textContent = 'Cadastrar Novo Produto';
    if (qtdInput) qtdInput.disabled = false;
    document.getElementById('ativo').checked = true;

    if (modal) {
        modal.style.display = 'flex';
        await Promise.all([carregarCategorias(), carregarFornecedores()]);
    }
}

async function abrirModalEdicao(produto) {
    produtoEditandoId = produto.id;
    const modal = document.getElementById('modalProduto');
    const titulo = document.getElementById('modalProdutoTitulo');
    const qtdInput = document.getElementById('quantidadeItens');

    if (titulo) titulo.textContent = `Editar Produto #${produto.id}`;
    if (modal) modal.style.display = 'flex';

    await Promise.all([carregarCategorias(), carregarFornecedores()]);

    if (produto.categoria && produto.categoria.id) {
        document.getElementById('categoriaSelect').value = produto.categoria.id;
    }
    if (produto.fornecedor && produto.fornecedor.id) {
        document.getElementById('fornecedorSelect').value = produto.fornecedor.id;
    }
    document.getElementById('nomeProduto').value = produto.nomeProduto || '';
    document.getElementById('descricao').value = produto.descricao || '';
    document.getElementById('precoCusto').value = produto.precoCusto ?? '';
    document.getElementById('precoVenda').value = produto.precoVenda ?? '';
    if (qtdInput) {
        qtdInput.value = produto.quantidadeItens ?? 0;
        qtdInput.disabled = true;
    }
    document.getElementById('ativo').checked = produto.ativo !== false;
}

function fecharModal() {
    const modal = document.getElementById('modalProduto');
    const form = document.getElementById('formProduto');
    const qtdInput = document.getElementById('quantidadeItens');
    produtoEditandoId = null;
    if (qtdInput) qtdInput.disabled = false;
    if (modal) modal.style.display = 'none';
    if (form) form.reset();
}

async function carregarCategorias() {
    const select = document.getElementById('categoriaSelect');
    if (!select) return;

    try {
        const response = await authFetch('http://localhost:8080/categorias?size=100');
        if (!response.ok) throw new Error(`Status HTTP: ${response.status}`);

        const responseData = await response.json();
        const categorias = responseData.content ? responseData.content : responseData;

        if (!Array.isArray(categorias) || categorias.length === 0) {
            select.innerHTML = '<option value="">Nenhuma categoria cadastrada</option>';
            return;
        }

        select.innerHTML = '<option value="">Selecione uma categoria...</option>';
        categorias.forEach(cat => {
            const option = document.createElement('option');
            option.value = cat.id;
            option.textContent = cat.nomeCategoria;
            select.appendChild(option);
        });
    } catch (error) {
        console.error('Erro ao buscar categorias:', error);
        select.innerHTML = '<option value="">Erro ao carregar categorias</option>';
    }
}

async function carregarFornecedores() {
    const select = document.getElementById('fornecedorSelect');
    if (!select) return;

    try {
        const response = await authFetch('http://localhost:8080/fornecedores?size=100');
        if (!response.ok) throw new Error(`Status HTTP: ${response.status}`);

        const responseData = await response.json();
        const fornecedores = responseData.content ? responseData.content : responseData;

        if (!Array.isArray(fornecedores) || fornecedores.length === 0) {
            select.innerHTML = '<option value="">Nenhum fornecedor cadastrado</option>';
            return;
        }

        select.innerHTML = '<option value="">Selecione um fornecedor...</option>';
        fornecedores.forEach(forn => {
            const option = document.createElement('option');
            option.value = forn.id;
            option.textContent = forn.nome;
            select.appendChild(option);
        });
    } catch (error) {
        console.error('Erro ao buscar fornecedores:', error);
        select.innerHTML = '<option value="">Erro ao carregar fornecedores</option>';
    }
}

async function cadastrarProduto(event) {
    event.preventDefault();

    const categoriaId = document.getElementById('categoriaSelect').value;
    const fornecedorId = document.getElementById('fornecedorSelect').value;

    if (!categoriaId) {
        alert('Por favor, selecione uma categoria.');
        return;
    }
    if (!fornecedorId) {
        alert('Por favor, selecione um fornecedor.');
        return;
    }

    const produtoData = {
        nomeProduto: document.getElementById('nomeProduto').value.trim(),
        descricao: document.getElementById('descricao').value.trim(),
        quantidadeItens: parseInt(document.getElementById('quantidadeItens').value) || 0,
        precoCusto: parseFloat(document.getElementById('precoCusto').value) || 0.0,
        precoVenda: parseFloat(document.getElementById('precoVenda').value) || 0.0,
        ativo: document.getElementById('ativo').checked,
        fornecedor: {
            id: parseInt(fornecedorId)
        }
    };

    const isEdicao = produtoEditandoId !== null;
    const url = isEdicao
        ? `${API_URL}/${produtoEditandoId}?idCat=${categoriaId}`
        : `${API_URL}/categorias/${categoriaId}/produtos`;

    try {
        const response = await authFetch(url, {
            method: isEdicao ? 'PUT' : 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(produtoData)
        });

        if (response.ok) {
            alert(isEdicao ? 'Produto atualizado com sucesso!' : 'Produto cadastrado com sucesso!');
            fecharModal();
            if (window.carregarProdutos) {
                window.carregarProdutos();
            }
        } else {
            const erroJson = await response.json().catch(() => ({}));
            alert(erroJson.message || 'Erro ao salvar produto. Verifique se os dados estão corretos.');
        }
    } catch (error) {
        console.error('Erro de rede/conexão:', error);
        alert('Não foi possível conectar ao servidor.');
    }
}
