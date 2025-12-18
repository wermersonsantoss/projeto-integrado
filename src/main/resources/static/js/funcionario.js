// ========== funcionario.js (corrigido) ==========
if (localStorage.getItem("tipo") !== "funcionario") {
    alert("Apenas funcionários podem acessar esta área.");
    window.location.href = "index.html";
}

function authHeaders() {
    const token = localStorage.getItem("token");
    return token ? { "Authorization": "Bearer " + token, "Content-Type": "application/json" } : { "Content-Type": "application/json" };
}

window.onload = () => { carregarUsuarios(); carregarUsuariosDelete();};

async function carregarUsuarios() {
    const tabela = document.getElementById("tabelaUsuarios");
    // rota protegida: GET /api/usuarios (apenas funcionário)
    const res = await fetch("/api/usuarios", { headers: authHeaders() });
    if (!res.ok) {
        alert("Erro ao carregar usuários: " + (await res.text()));
        return;
    }
    const usuarios = await res.json();
    tabela.innerHTML = "";
    usuarios.forEach(u => {
        tabela.innerHTML += `
            <tr>
                <td>${u.id}</td>
                <td>${u.nome}</td>
                <td>${u.email}</td>
                <td>${u.telefone}</td>
                <td>
                    <button onclick="editarUsuario(${u.id})">Editar</button>
                    <button onclick="deletarUsuario(${u.id})">Excluir</button>
                </td>
            </tr>
        `;
    });
}

async function cadUsuario() {
    const nome = document.getElementById("u_nome").value;
    const email = document.getElementById("u_email").value;
    const telefone = document.getElementById("u_tel").value;
    const senha = document.getElementById("u_senha").value;

    const resp = await fetch("/api/usuarios", {
        method: "POST",
        headers: authHeaders(),
        body: JSON.stringify({ nome, email, telefone, senha, cargo: "FUNCIONARIO" })
    });

    if (resp.ok) {
        document.getElementById("resCad").innerText = "Funcionário cadastrado!";
        carregarUsuarios();
    } else {
        document.getElementById("resCad").innerText = "Erro: " + await resp.text();
    }
}

async function deletarUsuario() {
    let id = document.getElementById("u_delete_id").value;
    if (!confirm("Deseja excluir este usuário?")) return;
    const resp = await fetch(`/api/usuarios/${id}`, { method: "DELETE" });
    if (resp.ok) {
        alert("Usuário removido.");
        carregarUsuariosDelete();
    } else {
        alert("Erro ao deletar: " + await resp.text());
    }
}

async function editarUsuario(id) {
    const novoNome = prompt("Novo nome:");
    const novoTelefone = prompt("Novo telefone:");

    const resp = await fetch(`/api/usuarios/${id}`, {
        method: "PUT",
        headers: authHeaders(),
        body: JSON.stringify({ nome: novoNome, telefone: novoTelefone })
    });
    if (resp.ok) {
        alert("Atualizado!");
        carregarUsuarios();
    } else {
        alert("Erro ao atualizar: " + await resp.text());
    }
}


function mostrar(id) {
    document.querySelectorAll(".card").forEach(c => c.style.display = "none");
    document.getElementById(id).style.display = "block";

    if (id === "atualizar") {
        carregarUsuarios();
    }
}

async function listarUsuarios() {
    try {
        const response = await fetch("/api/usuarios/all");

        if (!response.ok) {
            throw new Error("Erro ao buscar usuários");
        }

        const usuarios = await response.json();
        const lista = document.getElementById("selectUsuarios");

        lista.innerHTML = "";

        usuarios.forEach(u => {
            const div = document.createElement("div");
            div.innerHTML = `
                <strong>${u.nome}</strong><br>
                Email: ${u.email}<br>
                Cargo: ${u.cargo}<br><hr>
            `;
            lista.appendChild(div);
        });

    } catch (e) {
        document.getElementById("listaUsuarios").innerText =
            "Erro ao carregar usuários.";
    }
}


async function listarUsuariosDelete() {
    try {
        const response = await fetch("/api/usuarios/all");

        if (!response.ok) {
            throw new Error("Erro ao buscar usuários");
        }

        const usuarios = await response.json();
        const lista = document.getElementById("selectUsuariosDelete");

        lista.innerHTML = "";

        usuarios.forEach(u => {
            const div = document.createElement("div");
            div.innerHTML = `
                <strong>${u.nome}</strong><br>
                Email: ${u.email}<br>
                Cargo: ${u.cargo}<br><hr>
            `;
            lista.appendChild(div);
        });

    } catch (e) {
        document.getElementById("listaUsuarios").innerText =
            "Erro ao carregar usuários.";
    }
}

async function carregarUsuarios() {
    const res = await fetch("/api/usuarios/all");

    if (!res.ok) {
        alert("Erro ao carregar usuários");
        return;
    }

    usuariosCache = await res.json();
    const select = document.getElementById("selectUsuarios");

    select.innerHTML = `<option value="">-- Selecione --</option>`;

    usuariosCache.forEach(u => {
        const option = document.createElement("option");
        option.value = u.id;
        option.text = `${u.nome} (${u.cargo})`;
        select.appendChild(option);
    });
}

async function carregarUsuariosDelete() {
    const res = await fetch("/api/usuarios/all");

    if (!res.ok) {
        alert("Erro ao carregar usuários");
        return;
    }

    usuariosCache = await res.json();
    const select = document.getElementById("selectUsuariosDelete");

    select.innerHTML = `<option value="">-- Selecione --</option>`;

    usuariosCache.forEach(u => {
        const option = document.createElement("option");
        option.value = u.id;
        option.text = `${u.nome} (${u.cargo})`;
        select.appendChild(option);
    });
}

let usuariosCache = [];
let usuarioSelecionado = null;

function selecionarUsuario() {
    const id = document.getElementById("selectUsuarios").value;

    if (!id) {
        usuarioSelecionado = null;
        return;
    }

    usuarioSelecionado = usuariosCache.find(u => u.id == id);

    document.getElementById("u_nome").value = usuarioSelecionado.nome;
    document.getElementById("u_email").value = usuarioSelecionado.email;
    document.getElementById("u_tel").value = usuarioSelecionado.telefone;
}

function selecionarUsuarioDelete() {
    const id = document.getElementById("selectUsuariosDelete").value;

    if (!id) {
        usuarioSelecionado = null;
        return;
    }

    usuarioSelecionado = usuariosCache.find(u => u.id == id);

    document.getElementById("u_delete_id").value = usuarioSelecionado.id;
    document.getElementById("u_delete_nome").value = usuarioSelecionado.nome;
    document.getElementById("u_delete_email").value = usuarioSelecionado.email;
    document.getElementById("u_delete_tel").value = usuarioSelecionado.telefone;
    document.getElementById("u_delete_senha").value = usuarioSelecionado.senha;    
}

async function atualizarUsuario() {
    if (!usuarioSelecionado) {
        alert("Selecione um usuário");
        return;
    }

    const nome = document.getElementById("u_nome").value;
    const telefone = document.getElementById("u_tel").value;
    const senha = document.getElementById("u_senha").value;

    const body = { nome, telefone };
    if (senha) body.senha = senha;

    const res = await fetch(`/api/usuarios/${usuarioSelecionado.id}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body)
    });

    if (res.ok) {
        document.getElementById("resAtt").innerText = "Usuário atualizado!";
        carregarUsuarios();
    } else {
        document.getElementById("resAtt").innerText =
            "Erro ao atualizar usuário";
    }
}


function logout() {
    location.href = "aluno.html";
}

document.addEventListener("DOMContentLoaded", () => {
    listarUsuarios();
    listarUsuariosDelete();
});
