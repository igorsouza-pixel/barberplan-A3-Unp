package com.barberplan.servico;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Dados do serviço editados pelo barbeiro. */
public class ServicoForm {

    @NotBlank(message = "Informe o nome do serviço.")
    @Size(max = 60, message = "Use no máximo 60 caracteres.")
    private String nome;

    /** O formato é conferido por PrecoEditor. */
    @NotNull(message = "Informe o preço.")
    private BigDecimal preco;

    @NotNull(message = "Informe a duração.")
    @Min(value = 5, message = "A duração mínima é de 5 minutos.")
    @Max(value = 480, message = "A duração máxima é de 480 minutos.")
    private Integer duracaoMinutos;

    private boolean ativo = true;

    static ServicoForm de(Servico servico) {
        ServicoForm form = new ServicoForm();
        form.nome = servico.getNome();
        form.preco = servico.getPreco();
        form.duracaoMinutos = servico.getDuracaoMinutos();
        form.ativo = servico.isAtivo();
        return form;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public Integer getDuracaoMinutos() {
        return duracaoMinutos;
    }

    public void setDuracaoMinutos(Integer duracaoMinutos) {
        this.duracaoMinutos = duracaoMinutos;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}
