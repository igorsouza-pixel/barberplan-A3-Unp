package com.barberplan.agendamento;

import com.barberplan.servico.Servico;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

/** Horário reservado por um cliente. Início e fim estão no horário local da barbearia. */
@Entity
public class Agendamento {

    /** UUID porque aparece no endereço da confirmação: um número sequencial poderia ser adivinhado. */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Servico servico;
    private String nomeCliente;
    private String telefone;
    private LocalDateTime inicio;
    private LocalDateTime fim;
    @Enumerated(EnumType.STRING)
    private StatusAgendamento status;
    private Instant criadoEm;

    /** Exigido pelo JPA. */
    protected Agendamento() {
    }

    /** O fim é gravado: mudar a duração do serviço depois não altera agendamentos já feitos. */
    public Agendamento(Servico servico, String nomeCliente, String telefone, LocalDateTime inicio, Instant criadoEm) {
        this.servico = servico;
        this.nomeCliente = nomeCliente;
        this.telefone = telefone;
        this.inicio = inicio;
        this.fim = inicio.plusMinutes(servico.getDuracaoMinutos());
        this.status = StatusAgendamento.AGENDADO;
        this.criadoEm = criadoEm;
    }

    /** Dois períodos se sobrepõem quando cada um começa antes de o outro terminar. */
    public boolean conflitaCom(LocalDateTime outroInicio, LocalDateTime outroFim) {
        return inicio.isBefore(outroFim) && outroInicio.isBefore(fim);
    }

    public void cancelar(LocalDateTime agora) {
        if (!agora.isBefore(fim)) {
            throw new AgendamentoEncerradoException();
        }
        status = StatusAgendamento.CANCELADO;
    }

    public boolean isAtivo() {
        return status == StatusAgendamento.AGENDADO;
    }

    public boolean podeSerCancelado(LocalDateTime agora) {
        return isAtivo() && agora.isBefore(fim);
    }

    public String getTelefoneFormatado() {
        return Telefone.formatar(telefone);
    }

    public UUID getId() {
        return id;
    }

    public Servico getServico() {
        return servico;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public String getTelefone() {
        return telefone;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public StatusAgendamento getStatus() {
        return status;
    }
}
