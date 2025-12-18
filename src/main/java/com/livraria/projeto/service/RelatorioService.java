package com.livraria.projeto.service;

import com.livraria.projeto.model.Relatorio;
import com.livraria.projeto.repository.RelatorioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class RelatorioService {
    private final RelatorioRepository repo;

    public RelatorioService(RelatorioRepository repo) { this.repo = repo; }

    public List<Relatorio> findAll(){ return repo.findAll(); }
    public Relatorio save(Relatorio r){ return repo.save(r); }
    
    public Relatorio gerarRelatorioBasico(int totalAlugueis, String descricao){
        Relatorio r = Relatorio.builder()
                .descricao(descricao)
                .geradoEm(LocalDate.now())
                .build();
        return repo.save(r);
    }
    
}
