package com.livraria.projeto.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioUpdateDTO {
    private String nome;
    private String email;
    private String telefone;
    private String senha; //  pra permitir a troca de senha
    private String cargo;
}