package com.livraria.projeto.service;

import com.livraria.projeto.model.Livro;
import com.livraria.projeto.repository.LivroRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LivroService {
    private final LivroRepository repo;

    public LivroService(LivroRepository repo) {
        this.repo = repo;
    }

    public List<Livro> findAll(){ return repo.findAll(); }

    public Livro findById(Long id){ return repo.findById(id).orElse(null); }

    public Livro save(Livro livro){ return repo.save(livro); }

    public void delete(Long id){ repo.deleteById(id); }

   
    public List<Livro> buscarPorTitulo(String titulo){
        return repo.findByTituloContainingIgnoreCase(titulo);
    }
    

    public List<Livro> buscarPorAutor(String autor){
        return repo.findByAutorContainingIgnoreCase(autor);
    }

}
