package br.com.grupoifs.minic.ast;

public record ExpressaoUnaria(
    OperadorUnario operador,
    Expressao operando
) implements Expressao {
}