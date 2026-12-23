package br.com.grupoifs.minic.ast;

public record Declaracao(
    TipoVariavel tipo,
    String nome
) implements Instrucao {
}