package br.com.grupoifs.minic.ast;

public record ExpressaoBinaria(
    Expressao esquerda,
    OperadorBinario operador,
    Expressao direita
) implements Expressao {
}