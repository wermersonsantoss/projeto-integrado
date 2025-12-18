package com.livraria.projeto.service;

import com.livraria.projeto.dto.UsuarioDTO;
import com.livraria.projeto.model.Usuario;
import com.livraria.projeto.repository.UsuarioRepository;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import java.util.Hashtable;
import java.util.regex.Pattern;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private static final Pattern EMAIL_REGEX = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public Usuario save(Usuario u) {
        // validação básica
        if (u.getEmail() == null || u.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email é obrigatório.");
        }
        String email = u.getEmail().trim();
        if (!EMAIL_REGEX.matcher(email).matches()) {
            throw new IllegalArgumentException("Email com formato inválido.");
        }

        // Verifica se domínio do email tem registro MX (domínio 'existe')
        String domain = email.substring(email.indexOf("@") + 1);
        if (!domainHasMxRecord(domain)) {
            throw new IllegalArgumentException("Domínio do email não resolvível (domínio inválido).");
        }

        // valida senha forte (seja chamada existente)
        validarSenhaForte(u.getSenha());

        // codifica senha
        u.setSenha(encoder.encode(u.getSenha()));

        // gera token (podemos mantê-lo, mas NÃO exigiremos confirmação)
        String token = UUID.randomUUID().toString();
        u.setTokenConfirmacao(token);

        // IMPORTANTE: suspender confirmação por enquanto (ENABLE direto)
        u.setEnabled(true); // agora o usuário já poderá logar
        u.setCriadoEm(LocalDateTime.now());

        Usuario saved = repository.save(u);

        // imprime token para dev (se quiser reativar confirmação depois)
        System.out.println("[DEV] token confirmação = " + token);

        return saved;
    }

    /**
     * Verifica presença de registro MX no DNS para o domínio.
     * Retorna true se houver pelo menos um registro MX.
     */
    private boolean domainHasMxRecord(String domain) {
        try {
            Hashtable<String, String> env = new Hashtable<>();
            env.put("java.naming.factory.initial", "com.sun.jndi.dns.DnsContextFactory");
            DirContext ctx = new InitialDirContext(env);
            Attributes attrs = ctx.getAttributes(domain, new String[] { "MX" });
            // attrs.get("MX") pode ser null
            if (attrs.get("MX") == null) {
                // fallback: se não houver MX, muitos domínios usam A record — aceitar A como
                // existência
                Attributes aAttrs = ctx.getAttributes(domain, new String[] { "A" });
                return aAttrs.get("A") != null;
            }
            return attrs.get("MX").getAll() != null;
        } catch (Exception e) {
            // se ocorrer erro de lookup, considere domínio inválido
            System.out.println("[MX CHECK] falha lookup MX para domínio " + domain + " -> " + e.getMessage());
            return false;
        }
    }

    @Autowired
    private UsuarioRepository repository;

    @Autowired
    private PasswordEncoder encoder;

    // BUSCAS
    public Optional<Usuario> findByEmail(String email) {
        return repository.findByEmail(email);
    }

    public Usuario findByToken(String token) {
        return repository.findByTokenConfirmacao(token);
    }

    public Usuario findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public List<Usuario> findAll() {
        return repository.findAll();
    }

    // SENHA FORTE
    public boolean senhaForte(String senha) {
        if (senha == null)
            return false;
        if (senha.length() < 8)
            return false;
        if (!senha.matches(".*[A-Z].*"))
            return false;
        if (!senha.matches(".*[a-z].*"))
            return false;
        if (!senha.matches(".*[@#$%¨&*].*"))
            return false;
        return true;
    }

    public void validarSenhaForte(String senha) {
        if (!senhaForte(senha)) {
            throw new IllegalArgumentException(
                    "Senha fraca: mínimo 8 caracteres, 1 maiúscula, 1 minúscula e 1 especial.");
        }
    }

    // CONFIRMAR CADASTRO (SEM OPTIONAL)
    public boolean confirmarCadastro(String token) {
        Usuario u = repository.findByTokenConfirmacao(token);

        if (u == null)
            return false;

        u.setEnabled(true);
        u.setTokenConfirmacao(null);
        repository.save(u);

        return true;
    }

    // Senha
    public boolean checkPassword(Usuario user, String senhaDigitada) {
        return encoder.matches(senhaDigitada, user.getSenha());
    }

    public Usuario updateOwn(Long id, Usuario dados) {
        Usuario u = repository.findById(id).orElse(null);
        if (u == null)
            return null;

        u.setNome(dados.getNome());
        u.setEmail(dados.getEmail());
        u.setTelefone(dados.getTelefone());

        if (dados.getSenha() != null && !dados.getSenha().isBlank()) {
            validarSenhaForte(dados.getSenha());
            u.setSenha(encoder.encode(dados.getSenha()));
        }

        return repository.save(u);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Transactional
    public UsuarioDTO atualizar(Long id, UsuarioDTO dto) {

        Usuario usuario = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        usuario.setNome(dto.getNome());
        usuario.setTelefone(dto.getTelefone());

        if (dto.getSenha() != null && !dto.getSenha().isBlank()) {
            usuario.setSenha(encoder.encode(dto.getSenha()));
        }

        Usuario salvo = repository.save(usuario);
        return new UsuarioDTO(salvo);
    }

}
