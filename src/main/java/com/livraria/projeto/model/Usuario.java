package com.livraria.projeto.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuario")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    @Column(unique = true, nullable = false)
    private String email;

    private String telefone;

    private String senha; // senha hashed

    // Ex: "ALUNO" ou "FUNCIONARIO" 
    private String cargo;

    // se true usuário já confirmou o e-mail
    private Boolean enabled = false;
    private String tokenConfirmacao;
    private LocalDateTime criadoEm;
}
