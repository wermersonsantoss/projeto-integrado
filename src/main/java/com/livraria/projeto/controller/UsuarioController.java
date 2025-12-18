package com.livraria.projeto.controller;

import com.livraria.projeto.dto.*;
import com.livraria.projeto.model.Usuario;
import com.livraria.projeto.service.UsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*", allowedHeaders = "*", exposedHeaders = "Authorization")
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    // ================== HELPERS ==================

    private Usuario getUserFromHeader(String authHeader) {
        if (authHeader == null || authHeader.isBlank())
            return null;
        if (!authHeader.startsWith("Bearer "))
            return null;

        String token = authHeader.substring(7);

        try {
            return service.findByToken(token);
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isFuncionario(Usuario u) {
        return u.getCargo().equalsIgnoreCase("FUNCIONARIO");
    }

    // ================== ENDPOINTS ==================

    @GetMapping
    public ResponseEntity<?> all(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        Usuario caller = getUserFromHeader(authHeader);
        if (!isFuncionario(caller))
            return ResponseEntity.status(403).body("Apenas funcionários podem listar usuários.");

        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/all")
    public List<Usuario> listar() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long id) {

        Usuario caller = getUserFromHeader(authHeader);
        if (!isFuncionario(caller))
            return ResponseEntity.status(403).build();

        Usuario u = service.findById(id);
        return u != null ? ResponseEntity.ok(u) : ResponseEntity.notFound().build();
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO login) {

        Optional<Usuario> opt = service.findByEmail(login.getEmail());
        if (opt.isEmpty())
            return ResponseEntity.status(401).body("Credenciais inválidas.");

        Usuario user = opt.get();

        if (!service.checkPassword(user, login.getSenha()))
            return ResponseEntity.status(401).body("Credenciais inválidas.");

        String token = String.valueOf(user.getTokenConfirmacao());

        UsuarioDTO dto = UsuarioDTO.builder()
                .id(user.getId())
                .nome(user.getNome())
                .email(user.getEmail())
                .telefone(user.getTelefone())
                .cargo(user.getCargo())
                .build();

        return ResponseEntity.ok(new LoginResponseDTO(token, dto));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        Usuario u = getUserFromHeader(authHeader);
        if (u == null)
            return ResponseEntity.status(401).body("Token inválido ou ausente.");

        UsuarioDTO dto = UsuarioDTO.builder()
                .id(u.getId())
                .nome(u.getNome())
                .email(u.getEmail())
                .telefone(u.getTelefone())
                .cargo(u.getCargo())
                .build();

        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioDTO> atualizar(
            @PathVariable Long id,
            @RequestBody UsuarioDTO dto) {

        UsuarioDTO atualizado = service.atualizar(id, dto);
        return ResponseEntity.ok(atualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletar(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok("Usuário deletado com sucesso");
    }

}
