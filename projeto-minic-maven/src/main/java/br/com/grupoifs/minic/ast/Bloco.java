package br.com.grupoifs.minic.ast;

import java.util.List;

public record Bloco(
    List<Instrucao> instrucoes
) implements Instrucao {

    public Bloco {
        instrucoes = List.copyOf(instrucoes);
    }
}