package com.livraria.projeto.controller;

import com.livraria.projeto.model.Relatorio;
import com.livraria.projeto.model.Usuario;
import com.livraria.projeto.service.RelatorioService;
import com.livraria.projeto.service.UsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    private final RelatorioService service;
    private final UsuarioService usuarioService;

    public RelatorioController(RelatorioService service, UsuarioService usuarioService) {
        this.service = service;
        this.usuarioService = usuarioService;
    }

    // ================== HELPERS ==================

    private Usuario getUserFromHeader(String authHeader){
        if (authHeader == null) return null;

        try {
            String token = authHeader.startsWith("Bearer ")
                    ? authHeader.substring(7)
                    : authHeader;

            Long id = Long.parseLong(token);
            return usuarioService.findById(id);
        } catch (Exception e){
            return null;
        }
    }

    private boolean isFuncionario(Usuario u){
        return u != null
                && u.getCargo() != null
                && u.getCargo().equalsIgnoreCase("FUNCIONARIO");
    }

    // ================== ENDPOINTS ==================

    @GetMapping
    public ResponseEntity<?> all(
            @RequestHeader(value = "Authorization", required = false) String authHeader){

        Usuario caller = getUserFromHeader(authHeader);
        if (!isFuncionario(caller))
            return ResponseEntity.status(403).body("Apenas funcionários podem ver relatórios.");

        return ResponseEntity.ok(service.findAll());
    }

    @PostMapping("/gerar")
    public ResponseEntity<?> gerar(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody Map<String,Object> payload){

        Usuario caller = getUserFromHeader(authHeader);
        if (!isFuncionario(caller))
            return ResponseEntity.status(403).body("Apenas funcionários podem gerar relatórios.");

        int total = payload.get("totalAlugueis") == null ? 0 : (int) payload.get("totalAlugueis");
        String desc = (String) payload.getOrDefault("descricao","Relatório gerado manualmente");

        Relatorio r = service.gerarRelatorioBasico(total, desc);
        return ResponseEntity.ok(r);
    }
}
