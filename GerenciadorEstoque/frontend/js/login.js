const formulario = document.querySelector("#formLogin");

formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();

    const usuario = {
        email: document.querySelector("#email").value,
        senhausuario: document.querySelector("#senha").value
    };

    try {
        const resposta = await fetch("http://localhost:8080/usuarios/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(usuario)
        });

        if (resposta.ok) {
            const dadosLogin = await resposta.json();
            const usuarioLogado = dadosLogin.usuario || dadosLogin;
            const token = dadosLogin.token || dadosLogin.accessToken || dadosLogin.jwt || "sessao-ativa";

            localStorage.setItem("token", token);
            localStorage.setItem("usuarioLogado", JSON.stringify(usuarioLogado));

            alert(`Bem-vindo(a), ${usuarioLogado.nome || "Usuário"}!`);
            window.location.href = "dashboard.html";
        } else {
            const erroText = await resposta.text();
            console.error("Erro do servidor:", erroText);
            alert("E-mail ou senha inválidos.");
        }
    } catch (erro) {
        console.error("Erro na requisição:", erro);
        alert("Não foi possível conectar ao servidor. Verifique se a API está rodando.");
    }
});