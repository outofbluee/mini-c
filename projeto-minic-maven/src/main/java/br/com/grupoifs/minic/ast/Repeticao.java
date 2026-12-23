package br.com.grupoifs.minic.ast;

public record Repeticao(
    Expressao condicao,
    Bloco bloco
) implements Instrucao {
}