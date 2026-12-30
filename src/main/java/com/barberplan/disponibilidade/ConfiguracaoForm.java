package com.barberplan.disponibilidade;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Dados gerais da barbearia. */
public class ConfiguracaoForm {

    @NotBlank(message = "Informe o nome da barbearia.")
    @Size(max = 80, message = "Use no máximo 80 caracteres.")
    private String nomeBarbearia;
    @NotBlank(message = "Informe um telefone, WhatsApp ou e-mail.")
    @Size(max = 100, message = "Use no máximo 100 caracteres.")
    private String contato;
    @NotNull(message = "Informe o intervalo.")
    @Min(value = 5, message = "O intervalo mínimo é de 5 minutos.")
    @Max(value = 240, message = "O intervalo máximo é de 240 minutos.")
    private Integer intervaloMinutos;
    @NotNull(message = "Informe a antecedência.")
    @Min(value = 1, message = "A antecedência mínima é de 1 dia.")
    @Max(value = 365, message = "A antecedência máxima é de 365 dias.")
    private Integer antecedenciaMaximaDias;
    @NotNull(message = "Informe o prazo.")
    @Min(value = 1, message = "O prazo mínimo é de 1 mês.")
    @Max(value = 60, message = "O prazo máximo é de 60 meses.")
    private Integer mesesDeRetencao;

    static ConfiguracaoForm de(Configuracao configuracao) {
        ConfiguracaoForm form = new ConfiguracaoForm();
        form.nomeBarbearia = configuracao.getNomeBarbearia();
        form.intervaloMinutos = configuracao.getIntervaloMinutos();
        form.antecedenciaMaximaDias = configuracao.getAntecedenciaMaximaDias();
        form.contato = configuracao.getContato();
        form.mesesDeRetencao = configuracao.getMesesDeRetencao();
        return form;
    }

    public String getNomeBarbearia() {
        return nomeBarbearia;
    }

    public void setNomeBarbearia(String nomeBarbearia) {
        this.nomeBarbearia = nomeBarbearia;
    }

    public String getContato() {
        return contato;
    }

    public void setContato(String contato) {
        this.contato = contato;
    }

    public Integer getMesesDeRetencao() {
        return mesesDeRetencao;
    }

    public void setMesesDeRetencao(Integer mesesDeRetencao) {
        this.mesesDeRetencao = mesesDeRetencao;
    }

    public Integer getIntervaloMinutos() {
        return intervaloMinutos;
    }

    public void setIntervaloMinutos(Integer intervaloMinutos) {
        this.intervaloMinutos = intervaloMinutos;
    }

    public Integer getAntecedenciaMaximaDias() {
        return antecedenciaMaximaDias;
    }

    public void setAntecedenciaMaximaDias(Integer antecedenciaMaximaDias) {
        this.antecedenciaMaximaDias = antecedenciaMaximaDias;
    }
}
