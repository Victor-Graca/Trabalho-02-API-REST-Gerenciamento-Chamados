package com.example.api_chamados_suporte_tecnico.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.api_chamados_suporte_tecnico.model.Chamado;
import com.example.api_chamados_suporte_tecnico.model.Chamado.Prioridade;
import com.example.api_chamados_suporte_tecnico.model.Chamado.Status;

public interface ChamadoRepository extends JpaRepository<Chamado, Long> {
    List<Chamado> findBySetorIgnoreCase(String setor);

    List<Chamado> findByPrioridade(Prioridade prioridade);

    List<Chamado> findByTituloContainingIgnoreCase(String titulo);

    List<Chamado> findByPrioridadeAndStatusNot(Prioridade prioridade, Status status);
    
    long countByStatus(Status status);
}
