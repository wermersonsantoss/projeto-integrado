// ========== aluno.js (corrigido) ==========
const tipo = localStorage.getItem("tipo");

window.addEventListener('load', () => {
    carregarLivros();
});

function authHeaders() {
    const token = localStorage.getItem("token");
    return token ? { "Authorization": "Bearer " + token, "Content-Type": "application/json" } : { "Content-Type": "application/json" };
}

async function carregarLivros() {
    const lista = document.getElementById("listaLivros");
    lista.innerHTML = "<p>Carregando...</p>";

    const response = await fetch("/api/livros");
    if (!response.ok) {
        document.getElementById("err").innerText = "Erro ao carregar livros.";
        return;
    }

    const livros = await response.json();
    lista.innerHTML = "";

    livros.forEach(livro => {
        const card = document.createElement("div");
        card.classList.add("livro-card");

        const linkPdf = livro.arquivoPdf
            ? `<a href="/api/livros/${livro.id}/pdf" target="_blank">📄 Baixar PDF</a>`
            : `<span style="color: gray;">PDF indisponível</span>`;

        card.innerHTML = `
            <h3>${livro.titulo}</h3>
            <p>Autor: ${livro.autor}</p>
            <p>ISBN: ${livro.isbn}</p>
            <p>Ano: ${livro.anoPublicacao || ""}</p>

            <div class="pdf-link">
                ${linkPdf}
            </div>
        `;

        lista.appendChild(card);
    });
}

document.getElementById("btnBuscaTitulo").addEventListener("click", buscarPorTitulo);
document.getElementById("btnBuscaAutor").addEventListener("click", buscarPorAutor);

async function buscarPorTitulo() {
    const titulo = document.getElementById("buscaTitulo").value;
    const res = await fetch("/api/livros/buscar/titulo?titulo=" + encodeURIComponent(titulo));
    const arr = await res.json();
    displayLivros(arr);
}
async function buscarPorAutor() {
    const autor = document.getElementById("buscaAutor").value;
    const res = await fetch("/api/livros/buscar/autor?autor=" + encodeURIComponent(autor));
    const arr = await res.json();
    displayLivros(arr);
}
function displayLivros(lista) {
    const area = document.getElementById("listaLivros");
    area.innerHTML = "";
    if (!lista || lista.length === 0) { area.innerHTML = "<p>Nenhum resultado.</p>"; return; }
    lista.forEach(livro => {
        const card = document.createElement("div");
        card.className = "livro-card";
         const linkPdf = livro.arquivoPdf
            ? `<a href="/api/livros/${livro.id}/pdf" target="_blank">📄 Baixar PDF</a>`
            : `<span style="color: gray;">PDF indisponível</span>`;
        card.innerHTML = `<h3>${livro.titulo}</h3><p>${livro.autor}</p><p>${livro.anoPublicacao||''}</p><p>${livro.arquivoPdf ? "Disponível ✔" : "Indisponível ❌"}</p><p>            <div class="pdf-link">
                ${linkPdf}
            </div></p>`;
        area.appendChild(card);
    });
}

function irParaAluno() {
        window.location.href = "cadastrar-livro.html";
    }

function logout(){
    localStorage.clear();
    location.href = "index.html";
}

function renderizarLivros(livros) {
    const lista = document.getElementById("listaLivros");
    lista.innerHTML = "";

    livros.forEach(livro => {
        const div = document.createElement("div");
        div.className = "livro";

        div.innerHTML = `
            <h3>${livro.titulo}</h3>
            <p><strong>Autor:</strong> ${livro.autor}</p>
            <p><strong>Ano:</strong> ${livro.anoPublicacao}</p>

            <a href="http://localhost:8080/api/livros/${livro.id}/pdf"
               target="_blank"
               class="btn-download">
               📥 Baixar PDF
            </a>
        `;

        lista.appendChild(div);
    });
}

async function controlarAcessoFuncionario() {
    const token = localStorage.getItem("token");

    if (!token) return;

    try {
        const response = await fetch("/api/usuarios/me", {headers: authHeaders()});

        if (!response.ok) return;

        const usuario = await response.json();

        //Só funcionário vê o botão
        if (usuario.cargo === "FUNCIONARIO") {
            document.getElementById("btnCadastrarLivro").style.display = "block";
            document.getElementById("btnGerenciarUsuario").style.display = "block";
        }
    } catch (e) {
        console.error("Erro ao validar acesso:", e);
    }
}

async function carregarPerfil() {
    const token = localStorage.getItem("token");
    if (!token) return;

    try {
        const response = await fetch("/api/usuarios/me", {
            headers: {
                "Authorization": `Bearer ${token}`
            }
        });

        if (!response.ok) return;

        const usuario = await response.json();

        document.getElementById("perfilInfo").innerText =
            `Perfil: ${usuario.nome} (${usuario.cargo})`;

    } catch (e) {
        console.error("Erro ao carregar perfil:", e);
    }
}
function irParaFuncionario(){
    location.href = "funcionario.html";
}


document.addEventListener("DOMContentLoaded", () => {
    controlarAcessoFuncionario();
    carregarLivros();
    carregarPerfil();
});

