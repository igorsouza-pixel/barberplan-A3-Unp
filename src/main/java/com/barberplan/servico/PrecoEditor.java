package com.barberplan.servico;

import java.beans.PropertyEditorSupport;
import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Lê e mostra preços como "25,00". Só aceita dígitos e até duas casas decimais: "1.500" é ambíguo, e um valor
 * como "1e999999999" ocuparia o servidor tentando montar um número gigantesco.
 */
class PrecoEditor extends PropertyEditorSupport {

    private static final Pattern VALIDO = Pattern.compile("[0-9]{1,6}([.,][0-9]{1,2})?");

    @Override
    public void setAsText(String texto) {
        String limpo = texto.replace("R$", "").strip();
        if (limpo.isEmpty()) {
            setValue(null);
            return;
        }
        if (!VALIDO.matcher(limpo).matches()) {
            throw new IllegalArgumentException("Preço inválido");
        }
        setValue(new BigDecimal(limpo.replace(',', '.')));
    }

    @Override
    public String getAsText() {
        return getValue() instanceof BigDecimal preco ? preco.setScale(2).toPlainString().replace('.', ',') : "";
    }
}
