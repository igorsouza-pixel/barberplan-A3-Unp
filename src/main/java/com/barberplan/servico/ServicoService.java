package com.barberplan.servico;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Consulta e edição dos serviços. O cliente só vê os ativos. */
@Service
@Transactional(readOnly = true)
public class ServicoService {

    private final ServicoRepository servicos;

    public ServicoService(ServicoRepository servicos) {
        this.servicos = servicos;
    }

    public List<Servico> listarAtivos() {
        return servicos.findByAtivoTrueOrderById();
    }

    public Servico buscarAtivo(Long id) {
        return servicos.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new ServicoNaoEncontradoException(id));
    }

    public List<Servico> listarTodos() {
        return servicos.findAll(Sort.by("id"));
    }

    /** Busca também os inativos. */
    public Servico buscar(Long id) {
        return servicos.findById(id).orElseThrow(() -> new ServicoNaoEncontradoException(id));
    }

    /**
     * Cria (id nulo) ou atualiza um serviço. Não existe exclusão: o serviço pode ter agendamentos,
     * então o barbeiro o desativa.
     */
    @Transactional
    public void salvar(Long id, ServicoForm form) {
        String nome = form.getNome().strip();
        servicos.findByNomeIgnoreCase(nome)
                .filter(outro -> !outro.getId().equals(id))
                .ifPresent(outro -> {
                    throw new NomeDeServicoEmUsoException(nome);
                });

        if (id == null) {
            servicos.save(new Servico(nome, form.getPreco(), form.getDuracaoMinutos(), form.isAtivo()));
        } else {
            buscar(id).atualizar(nome, form.getPreco(), form.getDuracaoMinutos(), form.isAtivo());
        }
    }
}
