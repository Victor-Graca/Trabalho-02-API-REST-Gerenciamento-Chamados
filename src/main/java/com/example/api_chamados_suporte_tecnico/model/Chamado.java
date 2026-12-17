package com.example.api_chamados_suporte_tecnico.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "chamados")
public class Chamado {
    public enum Prioridade {
        BAIXA,
        MEDIA,
        ALTA
    }

    public enum Status {
        ABERTO,
        EM_ANDAMENTO,
        RESOLVIDO
    }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 100)
    private String solicitante;

    @Column(nullable = false, length = 80)
    private String setor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Prioridade prioridade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    public Chamado() { }
    
    public Chamado(String titulo, String solicitante, String setor, Prioridade prioridade, Status status) {
        this.titulo = titulo;
        this.solicitante = solicitante;
        this.setor = setor;
        this.prioridade = prioridade;
        this.status = status;
    }

    public Long getId() { return id; }

    public String getTitulo() { return titulo; }

    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getSolicitante() { return solicitante; }

    public void setSolicitante(String solicitante) { this.solicitante = solicitante; }

    public String getSetor() { return setor; }

    public void setSetor(String setor) { this.setor = setor; }

    public Prioridade getPrioridade() { return prioridade; }

    public void setPrioridade(Prioridade prioridade) { this.prioridade = prioridade; }

    public Status getStatus() { return status; }

    public void setStatus(Status status) { this.status = status; }
}
