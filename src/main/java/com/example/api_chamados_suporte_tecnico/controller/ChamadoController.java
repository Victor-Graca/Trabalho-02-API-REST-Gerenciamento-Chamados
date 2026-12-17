package com.example.api_chamados_suporte_tecnico.controller;

import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import com.example.api_chamados_suporte_tecnico.dto.ChamadoEntradaDTO;
import com.example.api_chamados_suporte_tecnico.dto.ChamadoSaidaDTO;
import com.example.api_chamados_suporte_tecnico.dto.ResumoDTO;
import com.example.api_chamados_suporte_tecnico.model.Chamado;
import com.example.api_chamados_suporte_tecnico.model.Chamado.Prioridade;
import com.example.api_chamados_suporte_tecnico.model.Chamado.Status;
import com.example.api_chamados_suporte_tecnico.repository.ChamadoRepository;

@RestController
@RequestMapping("/chamados")
public class ChamadoController {
    private final ChamadoRepository repository;
    public ChamadoController(ChamadoRepository repository) {
        this.repository = repository;
    }

    // Listar todos os chamados
    @GetMapping
    public List<ChamadoSaidaDTO> listarChamados() {
        return repository.findAll().stream().map(ChamadoSaidaDTO::de).toList();
    }

    // Listar chamados de alta prioridade ainda não resolvidos
    @GetMapping("/criticos")
    public List<ChamadoSaidaDTO> listarChamadosCriticos() {
        return repository.findByPrioridadeAndStatusNot(Prioridade.ALTA, Status.RESOLVIDO).stream()
                .map(ChamadoSaidaDTO::de).toList();
    }

    // Consultar chamado por ID
    @GetMapping("/{id}")
    public ChamadoSaidaDTO buscarChamadoPorId(@PathVariable Long id) {
        return ChamadoSaidaDTO.de(obter(id));
    }

    // Filtrar por setor
    @GetMapping("/setor")
    public List<ChamadoSaidaDTO> filtrarChamadoPorSetor(@RequestParam String nome) {
        return repository.findBySetorIgnoreCase(nome).stream()
                .map(ChamadoSaidaDTO::de).toList();
    }

    // Filtrar por prioridade
    @GetMapping("/prioridade")
    public List<ChamadoSaidaDTO> filtrarChamadoPorPrioridade(@RequestParam String nivel) {
        try {
            Prioridade prioridade = Prioridade.valueOf(nivel.trim().toUpperCase());
            return repository.findByPrioridade(prioridade).stream()
                    .map(ChamadoSaidaDTO::de).toList();
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Prioridade inválida");
        }
    }

    // Buscar pelo título
    @GetMapping("/busca")
    public List<ChamadoSaidaDTO> buscarChamadoPorTitulo(@RequestParam String texto) {
        return repository.findByTituloContainingIgnoreCase(texto).stream()
                .map(ChamadoSaidaDTO::de).toList();
    }

    // Retornar a quantidade de chamados por status
    @GetMapping("/resumo")
    public ResumoDTO obterQuantidadeChamadosStatus() {
        long abertos = repository.countByStatus(Status.ABERTO);
        long emAndamento = repository.countByStatus(Status.EM_ANDAMENTO);
        long resolvidos = repository.countByStatus(Status.RESOLVIDO);
        long total = repository.count();
        return new ResumoDTO(abertos, emAndamento, resolvidos, total);
    }

    // Cadastrar um novo chamado (HttpStatus.CREATED = HTTP 201)
    @PostMapping
    public ResponseEntity<ChamadoSaidaDTO> cadastrarChamado(@Valid @RequestBody ChamadoEntradaDTO dto) {
        Status status;
        if (dto.status() != null) {
            status = dto.status();
        } else {
            status = Status.ABERTO;
        }
        Chamado salvo = repository.save(new Chamado(dto.titulo(), dto.solicitante(), dto.setor(), dto.prioridade(), status));
        return ResponseEntity.created(URI.create("/chamados/" + salvo.getId()))
                .body(ChamadoSaidaDTO.de(salvo));
    }

    // Atualizar os dados de um chamado existente (HttpStatus.OK = HTTP 200 ou HttpStatus.NOT_FOUND = HTTP 404)
    @PutMapping("/{id}")
    public ChamadoSaidaDTO atualizarChamado(@PathVariable Long id, @Valid @RequestBody ChamadoEntradaDTO dto) {
        Chamado chamado = obter(id);
        chamado.setTitulo(dto.titulo());
        chamado.setSolicitante(dto.solicitante());
        chamado.setSetor(dto.setor());
        chamado.setPrioridade(dto.prioridade());
        if (dto.status() != null) {
            chamado.setStatus(dto.status());
        }
        return ChamadoSaidaDTO.de(repository.save(chamado));
    }

    // Excluir um chamado existente (HttpStatus.NO_CONTENT = HTTP 204 ou HttpStatus.NOT_FOUND = HTTP 404)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirChamado(@PathVariable Long id) {
        repository.delete(obter(id));
        return ResponseEntity.noContent().build();
    }

    // Buscar chamado por ID ou lançar erro 404 se não existir
    private Chamado obter(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chamado não encontrado"));
    }
}
