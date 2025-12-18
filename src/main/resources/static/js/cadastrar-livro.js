async function salvarLivro() {
    const token = localStorage.getItem("token");
    if (!token) {
        alert("Usuário não autenticado");
        return;
    }

    const formData = new FormData();
    formData.append("titulo", document.getElementById("titulo").value.trim());
    formData.append("autor", document.getElementById("autor").value.trim());
    formData.append("isbn", document.getElementById("isbn").value.trim());
    formData.append("anoPublicacao", document.getElementById("anoPublicacao").value);
    formData.append("arquivoPdf", document.getElementById("arquivoPdf").files[0]);

    try {
        const response = await fetch("http://localhost:8080/api/livros", {
            method: "POST",
            headers: {
                "Authorization": `Bearer ${token}`
            },
            body: formData
        });

        if (!response.ok) {
            if (response.status === 403) {
                throw new Error("Apenas funcionários podem cadastrar livros.");
            }
            throw new Error("Erro ao salvar livro.");
        }

        document.getElementById("msg").innerText =
            "Livro cadastrado com sucesso!";
            alert("Livro cadastrado com sucesso!")

        limparFormulario();
        window.location.href = "aluno.html";

    } catch (err) {
        document.getElementById("msg").innerText = err.message;
    }
}
 function voltar() {
    window.location.href = "aluno.html";
}

function limparFormulario() {
    document.getElementById("titulo").value = "";
    document.getElementById("autor").value = "";
    document.getElementById("isbn").value = "";
    document.getElementById("anoPublicacao").value = "";
    document.getElementById("arquivoPdf").value = "";
}
