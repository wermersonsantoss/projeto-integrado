package com.livraria.projeto.repository;

import com.livraria.projeto.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<com.livraria.projeto.model.Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    // Optional<Usuario> findByTokenConfirmacao(String token);
    Usuario findByTokenConfirmacao(String token);

}
