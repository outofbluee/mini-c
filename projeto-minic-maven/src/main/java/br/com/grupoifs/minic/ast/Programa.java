package br.com.grupoifs.minic.ast;

import java.util.List;

public record Programa(List<Instrucao> instrucoes) {

    public Programa {
        instrucoes = List.copyOf(instrucoes);
    }
}