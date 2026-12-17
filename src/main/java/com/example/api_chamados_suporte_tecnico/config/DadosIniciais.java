package com.example.api_chamados_suporte_tecnico.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.example.api_chamados_suporte_tecnico.model.Chamado;
import com.example.api_chamados_suporte_tecnico.model.Chamado.Prioridade;
import com.example.api_chamados_suporte_tecnico.model.Chamado.Status;
import com.example.api_chamados_suporte_tecnico.repository.ChamadoRepository;

@Configuration
public class DadosIniciais {
    @Bean
    CommandLineRunner seed(ChamadoRepository chamados) {
        return args -> {
            if (chamados.count() > 0) return;
            chamados.save(new Chamado("Impressora não liga", "Usuario 1", "Financeiro", Prioridade.MEDIA, Status.ABERTO));
            chamados.save(new Chamado("Queda de internet no setor", "Usuario 2", "Operações", Prioridade.ALTA, Status.EM_ANDAMENTO));
            chamados.save(new Chamado("Sem acesso ao sistema de pagamentos", "Usuario 3", "Financeiro", Prioridade.ALTA, Status.ABERTO));
            chamados.save(new Chamado("Substituição de teclado", "Usuario 4", "RH", Prioridade.BAIXA, Status.RESOLVIDO));
            chamados.save(new Chamado("Monitor piscando", "Usuario 5", "Marketing", Prioridade.MEDIA, Status.EM_ANDAMENTO));
            chamados.save(new Chamado("Erro no servidor de arquivos", "Usuario 6", "TI", Prioridade.ALTA, Status.ABERTO));
            chamados.save(new Chamado("Configuração de e-mail corporativo", "Usuario 7", "Comercial", Prioridade.BAIXA, Status.RESOLVIDO));
            chamados.save(new Chamado("Lentidão ao abrir planilhas", "Usuario 8", "Financeiro", Prioridade.BAIXA, Status.ABERTO));
            chamados.save(new Chamado("Impressora travando papel", "Usuario 9", "RH", Prioridade.MEDIA, Status.RESOLVIDO));
            chamados.save(new Chamado("Instalação do pacote Office", "Usuario 10", "Comercial", Prioridade.BAIXA, Status.EM_ANDAMENTO));
        };
    }
}
