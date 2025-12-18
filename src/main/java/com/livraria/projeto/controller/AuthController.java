package com.livraria.projeto.controller;

import com.livraria.projeto.dto.UsuarioCreateDTO;
import com.livraria.projeto.model.Usuario;
import com.livraria.projeto.service.UsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(
    origins = "*",
    allowedHeaders = "*",
    exposedHeaders = "Authorization"
)public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // Endpoint público para registro (usado pelo front)
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody UsuarioCreateDTO dto) {
        // validações simples
        if (dto.getSenha() == null || dto.getSenha().isBlank()) {
            return ResponseEntity.badRequest().body("Senha é obrigatória.");
        }
        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            return ResponseEntity.badRequest().body("Email é obrigatório.");
        }
        // evita duplicidade
        if (usuarioService.findByEmail(dto.getEmail()).isPresent()) {
            return ResponseEntity.status(409).body("Email já cadastrado.");
        }

        Usuario novo = Usuario.builder()
                .nome(dto.getNome())
                .email(dto.getEmail())
                .telefone(dto.getTelefone())
                .senha(dto.getSenha())
                .cargo(dto.getCargo() == null ? "ALUNO" : dto.getCargo())
                .build();

        try {
            Usuario saved = usuarioService.save(novo); // save valida email e senha e habilita o usuário
            Map<String,Object> resp = new HashMap<>();
            resp.put("usuario", Map.of(
                    "id", saved.getId(),
                    "nome", saved.getNome(),
                    "email", saved.getEmail(),
                    "telefone", saved.getTelefone(),
                    "cargo", saved.getCargo()
            ));
            resp.put("message", "Usuário criado com sucesso.");
            // em modo dev retornamos token de confirmação apenas para facilitar testes
            resp.put("tokenConfirmation", saved.getTokenConfirmacao());
            return ResponseEntity.ok(resp);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao cadastrar usuário.");
        }
    }

    // Confirmação via link enviado no e-mail (permanece disponível caso queira reativar confirmação)
    @GetMapping("/confirmar")
    public ResponseEntity<?> confirmarCadastro(@RequestParam String token) {
        boolean ok = usuarioService.confirmarCadastro(token);

        if (!ok) {
            return ResponseEntity.badRequest().body("Token inválido ou expirado.");
        }

        return ResponseEntity.ok("Cadastro confirmado com sucesso! Você já pode fazer login.");
    }
}
