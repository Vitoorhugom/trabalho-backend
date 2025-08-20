package com.example.tarefas.service;

import com.example.tarefas.dto.TarefaRequest;
import com.example.tarefas.dto.TarefaResponse;
import com.example.tarefas.entity.Tarefa;
import com.example.tarefas.exception.ResourceNotFoundException;
import com.example.tarefas.repository.TarefaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TarefaService {

    private final TarefaRepository repository;

    public TarefaService(TarefaRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public TarefaResponse criar(TarefaRequest req) {
        Tarefa t = new Tarefa(req.getNome(), req.getDataEntrega(), req.getResponsavel());
        Tarefa salvo = repository.save(t);
        return toResponse(salvo);
    }

    @Transactional(readOnly = true)
    public List<TarefaResponse> listar() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TarefaResponse buscarPorId(Long id) {
        Tarefa t = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa não encontrada: " + id));
        return toResponse(t);
    }

    @Transactional
    public TarefaResponse atualizar(Long id, TarefaRequest req) {
        Tarefa t = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa não encontrada: " + id));

        t.setNome(req.getNome());
        t.setDataEntrega(req.getDataEntrega());
        t.setResponsavel(req.getResponsavel());
        Tarefa salvo = repository.save(t);
        return toResponse(salvo);
    }

    @Transactional
    public void remover(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Tarefa não encontrada: " + id);
        }
        repository.deleteById(id);
    }

    private TarefaResponse toResponse(Tarefa t) {
        return new TarefaResponse(t.getId(), t.getNome(), t.getDataEntrega(), t.getResponsavel());
    }
}
