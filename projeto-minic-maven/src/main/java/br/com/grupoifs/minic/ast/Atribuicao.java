package br.com.grupoifs.minic.ast;

public record Atribuicao(
    String nome,
    Expressao valor
) implements Instrucao {
}