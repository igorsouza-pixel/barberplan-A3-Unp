package com.barberplan.agendamento;

import java.util.Optional;
import java.util.regex.Pattern;

/** Converte telefones brasileiros para um formato único: DDD e número, só com dígitos. */
final class Telefone {

    /** DDD sem zeros, seguido de celular (9 dígitos, começa com 9) ou fixo (8 dígitos, começa de 2 a 5). */
    private static final Pattern VALIDO = Pattern.compile("[1-9]{2}(9[0-9]{8}|[2-5][0-9]{7})");

    private Telefone() {
    }

    /** Aceita "(84) 99999-0000", "084 99999-0000" ou "+55 84 99999-0000". Devolve vazio se não for válido. */
    static Optional<String> normalizar(String texto) {
        if (texto == null) {
            return Optional.empty();
        }
        String digitos = texto.replaceAll("[^0-9]", "");
        // Zero antes do DDD ("084") ou do código do país ("0055").
        digitos = digitos.replaceFirst("^0+", "");
        if (digitos.length() > 11 && digitos.startsWith("55")) {
            digitos = digitos.substring(2);
        }
        return Optional.of(digitos).filter(numero -> VALIDO.matcher(numero).matches());
    }

    /** Converte "84999990000" em "(84) 99999-0000". */
    static String formatar(String normalizado) {
        int hifen = normalizado.length() - 4;
        return "(" + normalizado.substring(0, 2) + ") "
                + normalizado.substring(2, hifen) + "-" + normalizado.substring(hifen);
    }
}
