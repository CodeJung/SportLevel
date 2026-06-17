package br.com.gerenciamento.model;

import javax.persistence.*;

import java.math.BigDecimal;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

@Entity
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String local;
    private BigDecimal preco; // Adicione Getters e Setters

    
    
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date data;

    private String descricao;

    private String imagem; // Nome do arquivo de imagem do evento

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getLocal() { return local; }
    public void setLocal(String local) { this.local = local; }
    public Date getData() { return data; }
    public void setData(Date data) { this.data = data; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public BigDecimal getPreco() {return preco;}
    public void setPreco(BigDecimal preco) { this.preco = preco;}
    public String getImagem() { return imagem; }
    public void setImagem(String imagem) { this.imagem = imagem; }
}