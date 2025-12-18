package com.livraria.projeto.dto;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.livraria.projeto.model.Usuario;

import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioDTO {
    private Long id;
    private String nome;
    private String email;
    private String telefone;
    private String cargo; 
    private String senha;


    public UsuarioDTO(Usuario usuario){
        this.cargo = usuario.getCargo();
        this.nome = usuario.getNome();
        this.id = usuario.getId();
        this.email = usuario.getEmail();
        this.senha = usuario.getSenha();
        this.telefone = usuario.getTelefone();
    }
}