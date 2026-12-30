package com.barberplan.comum;

import java.beans.PropertyEditorSupport;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;

/**
 * Limpa todo texto digitado em formulários antes da validação. Sem isso, caracteres invisíveis passariam por
 * nome preenchido, e o caractere nulo faria o banco recusar a gravação com erro.
 */
@ControllerAdvice
public class LimpezaDeTexto {

    @InitBinder
    void limparTextos(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String texto) {
                setValue(limpar(texto));
            }
        });
    }

    static String limpar(String texto) {
        return texto
                // Caracteres de controle, invisíveis ou que não formam texto válido, menos quebras de linha.
                .replaceAll("[\\p{Cc}\\p{Cf}\\p{Cs}&&[^\\s]]", "")
                // Quebras de linha, tabulações e todo tipo de espaço viram um espaço comum.
                .replaceAll("[\\s\\p{Z}]+", " ")
                .strip();
    }
}
