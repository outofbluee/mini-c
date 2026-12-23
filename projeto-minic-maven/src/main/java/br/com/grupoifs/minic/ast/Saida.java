package br.com.grupoifs.minic.ast;

import java.util.List;

public record Saida(
    List<Expressao> expressoes
) implements Instrucao {

    public Saida {
        expressoes = List.copyOf(expressoes);
    }
}