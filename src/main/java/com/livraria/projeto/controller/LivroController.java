package com.livraria.projeto.controller;

import com.livraria.projeto.model.Livro;
import com.livraria.projeto.model.Usuario;
import com.livraria.projeto.service.LivroService;
import com.livraria.projeto.service.UsuarioService;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/livros")
public class LivroController {

    private final LivroService service;
    private final UsuarioService usuarioService;

    public LivroController(LivroService service, UsuarioService usuarioService) {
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
    public List<Livro> all(){
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Livro> get(@PathVariable Long id){
        Livro l = service.findById(id);
        return l != null ? ResponseEntity.ok(l) : ResponseEntity.notFound().build();
    }

    // CADASTRAR - APENAS FUNCIONARIO
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<Livro> create(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam("titulo") String titulo,
            @RequestParam("autor") String autor,
            @RequestParam("isbn") String isbn,
            @RequestParam("anoPublicacao") Integer anoPublicacao,
            @RequestParam("arquivoPdf") MultipartFile arquivoPdf
    ) throws IOException {

        Livro livro = Livro.builder()
                .titulo(titulo)
                .autor(autor)
                .isbn(isbn)
                .anoPublicacao(anoPublicacao)
                .arquivoPdf(arquivoPdf.getBytes())
                .pdfNome(arquivoPdf.getOriginalFilename())
                .build();

        return ResponseEntity.ok(service.save(livro));
    }


    // ATUALIZAR - APENAS FUNCIONARIO
    @PutMapping("/{id}")
    public ResponseEntity<Livro> update(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long id,
            @RequestBody Livro livro){

        Usuario caller = getUserFromHeader(authHeader);
        if (!isFuncionario(caller)) return ResponseEntity.status(403).build();

        Livro existing = service.findById(id);
        if (existing == null) return ResponseEntity.notFound().build();

        livro.setId(id);
        return ResponseEntity.ok(service.save(livro));
    }

    // DELETAR - APENAS FUNCIONARIO
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long id){

        Usuario caller = getUserFromHeader(authHeader);
        if (!isFuncionario(caller)) return ResponseEntity.status(403).build();

        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/buscar/titulo")
    public ResponseEntity<List<Livro>> buscarPorTitulo(@RequestParam String titulo){
        return ResponseEntity.ok(service.buscarPorTitulo(titulo));
    }

    @GetMapping("/buscar/autor")
    public ResponseEntity<List<Livro>> buscarPorAutor(@RequestParam String autor){
        return ResponseEntity.ok(service.buscarPorAutor(autor));
    }

    @GetMapping("/{id}/ler")
    public ResponseEntity<?> ler(@PathVariable Long id){
        Livro l = service.findById(id);
        if (l == null) return ResponseEntity.notFound().build();

        if (l.getLinkArquivo() == null || l.getLinkArquivo().isBlank()) {
            return ResponseEntity.status(404).body("Link do livro não disponível.");
        }

        return ResponseEntity.status(302)
                .header("Location", l.getLinkArquivo())
                .build();
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> baixarPdf(@PathVariable Long id) {

        Livro livro = service.findById(id);
        if (livro == null || livro.getArquivoPdf() == null) {
            return ResponseEntity.notFound().build();
        }
        

        return ResponseEntity.ok()
                .header("Content-Disposition",
                        "attachment; filename=\"" + livro.getPdfNome() + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(livro.getArquivoPdf());
    }

}
