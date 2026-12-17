package com.example.api_chamados_suporte_tecnico.dto;

import com.example.api_chamados_suporte_tecnico.model.Chamado;
import com.example.api_chamados_suporte_tecnico.model.Chamado.Prioridade;
import com.example.api_chamados_suporte_tecnico.model.Chamado.Status;

public record ChamadoSaidaDTO(Long id, String titulo, String solicitante, String setor, Prioridade prioridade, Status status) {
    public static ChamadoSaidaDTO de(Chamado chamado) {
        return new ChamadoSaidaDTO(chamado.getId(), chamado.getTitulo(),
                chamado.getSolicitante(), chamado.getSetor(),
                chamado.getPrioridade(), chamado.getStatus());
    }
}
