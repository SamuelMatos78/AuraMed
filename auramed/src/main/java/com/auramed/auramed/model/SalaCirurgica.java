package com.auramed.auramed.model;

import jakarta.persistence.*;

@Entity
@Table(name = "salas_cirurgicas", uniqueConstraints = @UniqueConstraint(name = "uk_salas_cirurgicas_codigo", columnNames = "codigo"))
public class SalaCirurgica {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String codigo;

    @Column(nullable = false)
    private Integer andar;

    @Column(nullable = false)
    private boolean ativa = true;

    protected SalaCirurgica() {}

    public SalaCirurgica(String codigo, Integer andar) {
        this.codigo = codigo;
        this.andar = andar;
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public Integer getAndar() { return andar; }
    public void setAndar(Integer andar) { this.andar = andar; }
    public boolean isAtiva() { return ativa; }
    public void setAtiva(boolean ativa) { this.ativa = ativa; }
}
