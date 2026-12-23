package br.com.grupoifs.minic.ast;

public record Literal(
    String valor,
    TipoLiteral tipo
) implements Expressao {
}