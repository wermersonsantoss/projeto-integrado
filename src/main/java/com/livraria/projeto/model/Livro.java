package com.livraria.projeto.model;

import jakarta.persistence.*;
import lombok.*;
@Entity
@Table(name = "livros")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Livro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String autor;
    @Column(name = "pdfNome")
    private String pdfNome;

    @Column(unique = true, nullable = true)
    private String isbn;
   
    private String linkArquivo;
    private Integer anoPublicacao;
    
    @Lob
    @Column(name = "arquivo_pdf", columnDefinition = "LONGBLOB")
    private byte[] arquivoPdf;

    
}
