# Livraria.projeto

Projeto Spring Boot (Maven) - sistema de gerenciamento para aluguel de livros (livraria).
Feito para desenvolvimento local usando H2 (in-memory).

## Como usar

1. Importar projeto no VS Code / STS4 como um projeto Maven.
2. Construir: `mvn clean package`
3. Rodar: `mvn spring-boot:run` ou executar a classe `LivrariaProjetoApplication`.
4. H2 Console: http://localhost:8080/h2-console
   - JDBC URL: jdbc:h2:mem:livraria
   - User: sa
   - Password: (vazio)

## Endpoints principais (REST)

- /api/livros
- /api/usuarios
- /api/alugueis
- /api/relatorios

Cada endpoint suporta operações CRUD básicas.

## Observações
- O projeto já inclui Lombok (use a extensão do Lombok no VS Code / adicione annotation processing).
- Pacote base: com.livraria.projeto

# Projeto Integrado
https://github.com/wermersonsantoss/projeto-integrado
