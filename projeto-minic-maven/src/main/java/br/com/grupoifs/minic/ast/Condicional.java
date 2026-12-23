package br.com.grupoifs.minic.ast;

import java.util.Optional;

public record Condicional(
    Expressao condicao,
    Bloco blocoSe,
    Optional<Bloco> blocoSenao
) implements Instrucao {

    public Condicional {
        blocoSenao = blocoSenao == null
            ? Optional.empty()
            : blocoSenao;
    }
}