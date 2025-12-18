// ========== auth.js (corrigido) ==========
// Mostra/oculta telas
document.getElementById("mostrarCadastro").addEventListener("click", () => {
    document.getElementById("tela-login").style.display = "none";
    document.getElementById("tela-cadastro").style.display = "block";
});
document.getElementById("mostrarLogin").addEventListener("click", () => {
    document.getElementById("tela-login").style.display = "block";
    document.getElementById("tela-cadastro").style.display = "none";
});

// Função auxiliar para extrair JSON de erro
async function readError(res) {
    try {
        return await res.text();
    } catch (e) {
        return String(e);
    }
}

// LOGIN ALUNO
document.getElementById("btnLoginAluno").addEventListener("click", async () => {
    const email = document.getElementById("email").value.trim();
    const senha = document.getElementById("senha").value;

    const response = await fetch("/api/usuarios/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, senha })
    });

    if (response.ok) {
        const data = await response.json(); // { token, usuario }
        localStorage.setItem("token", data.token);
        localStorage.setItem("usuario", JSON.stringify(data.usuario));
        localStorage.setItem("tipo", (data.usuario.cargo || "ALUNO").toLowerCase());
        window.location.href = "aluno.html";
    } else {
        const err = await readError(response);
        document.getElementById("loginError").innerText = "Erro: " + err;
    }
});

/*LOGIN FUNCIONÁRIO
document.getElementById("btnLoginFuncionario").addEventListener("click", async () => {
    const email = document.getElementById("email").value.trim();
    const senha = document.getElementById("senha").value;

    const response = await fetch("/api/usuarios/login", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({ email, senha })
    });

    if (response.ok) {
        const data = await response.json();

        // Salva token e usuário
        localStorage.setItem("token", data.token);
        localStorage.setItem("usuario", JSON.stringify(data.usuario));
        localStorage.setItem("tipo", (data.usuario.cargo || "FUNCIONARIO").toLowerCase());
        localStorage.setItem(
            "tipo",
            (data.usuario.cargo || "FUNCIONARIO").toLowerCase()
        );

        window.location.href = "funcionario.html";
    } else {
        const err = await readError(response);
        document.getElementById("loginError").innerText = "Erro: " + err;
    }
});*/

// CADASTRO DE ALUNO -> usa novo endpoint /api/auth/register
document.getElementById("btnCadastrarAluno").addEventListener("click", async () => {
    const nome = document.getElementById("cadNome").value.trim();
    const email = document.getElementById("cadEmail").value.trim();
    const telefone = document.getElementById("cadTelefone").value.trim();
    const senha = document.getElementById("cadSenha").value;

    document.getElementById("cadError").innerText = "";
    document.getElementById("cadSuccess").innerText = "";

    // validação simples no front
    if (!nome || !email || !senha) {
        document.getElementById("cadError").innerText = "Preencha nome, email e senha.";
        return;
    }
    // validação de email simples
    if (!/^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(email)) {
        document.getElementById("cadError").innerText = "Email inválido.";
        return;
    }
    // validação de senha mínima (mesma regra do backend)
    if (!/(?=^.{8,}$)(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9]).*$/.test(senha)) {
        document.getElementById("cadError").innerText = "Senha fraca. Mínimo 8, 1 maiúsc., 1 minúsc. e 1 especial.";
        return;
    }

    const cargo = document.getElementById("tipoCadastro").value;

    const response = await fetch("/api/auth/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ nome, email, telefone, senha, cargo })
    });


    if (response.ok) {
        const data = await response.json().catch(() => null);
        document.getElementById("cadSuccess").innerText = "Cadastro realizado. " + (data && data.message ? data.message : "");
        // se dev mode, server pode retornar tokenConfirmation para facilitar testes
        /*if (data && data.tokenConfirmation) {
            document.getElementById("cadSuccess").innerText += " Token: " + data.tokenConfirmation;
        }*/
        // volta ao login
        setTimeout(() => {
            document.getElementById("tela-cadastro").style.display = "none";
            document.getElementById("tela-login").style.display = "block";
        }, 1800);
    } else {
        const err = await readError(response);
        document.getElementById("cadError").innerText = "Erro: " + err;
    }
    // UX: atualiza título conforme tipo selecionado
    document.getElementById("tipoCadastro").addEventListener("change", function () {
        const tipo = this.value;
        document.getElementById("tituloCadastro").innerText =
            tipo === "FUNCIONARIO" ? "Cadastrar Funcionário" : "Cadastrar Aluno";
    });

});
