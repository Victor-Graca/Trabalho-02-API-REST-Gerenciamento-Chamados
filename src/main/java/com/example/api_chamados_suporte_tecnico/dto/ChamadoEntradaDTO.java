package com.example.api_chamados_suporte_tecnico.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.example.api_chamados_suporte_tecnico.model.Chamado.Prioridade;
import com.example.api_chamados_suporte_tecnico.model.Chamado.Status;

public record ChamadoEntradaDTO(
    @NotBlank(message = "Título é obrigatório") String titulo,
    @NotBlank(message = "Solicitante é obrigatório") String solicitante,
    @NotBlank(message = "Setor é obrigatório") String setor,
    @NotNull(message = "Prioridade é obrigatória") Prioridade prioridade,
    Status status
) { }
