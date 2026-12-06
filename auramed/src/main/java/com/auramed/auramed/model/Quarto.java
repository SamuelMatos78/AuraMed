package com.auramed.auramed.model;

import jakarta.persistence.*;

@Entity
@Table(name = "quartos", uniqueConstraints = @UniqueConstraint(name = "uk_quartos_numero", columnNames = "numero"))
public class Quarto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 20)
    private String numero;
    @Column(nullable = false)
    private Integer andar;
    @Column(name = "capacidade_maxima", nullable = false)
    private Integer capacidadeMaxima;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SituacaoQuarto situacao = SituacaoQuarto.DISPONIVEL;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoQuarto tipo = TipoQuarto.ENFERMARIA;

    protected Quarto() {}
    public Quarto(String numero, Integer andar, Integer capacidadeMaxima) {
        this(numero, andar, capacidadeMaxima, TipoQuarto.ENFERMARIA);
    }
    public Quarto(String numero, Integer andar, Integer capacidadeMaxima, TipoQuarto tipo) {
        this.numero = numero; this.andar = andar; this.capacidadeMaxima = capacidadeMaxima;
        this.tipo = tipo != null ? tipo : TipoQuarto.ENFERMARIA;
    }
    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Integer getAndar() { return andar; }
    public void setAndar(Integer andar) { this.andar = andar; }
    public Integer getCapacidadeMaxima() { return capacidadeMaxima; }
    public void setCapacidadeMaxima(Integer capacidadeMaxima) { this.capacidadeMaxima = capacidadeMaxima; }
    public SituacaoQuarto getSituacao() { return situacao; }
    public void setSituacao(SituacaoQuarto situacao) { this.situacao = situacao; }
    public TipoQuarto getTipo() { return tipo != null ? tipo : TipoQuarto.ENFERMARIA; }
    public void setTipo(TipoQuarto tipo) { this.tipo = tipo != null ? tipo : TipoQuarto.ENFERMARIA; }
}
