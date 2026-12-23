
package br.com.grupoifs.minic;

public enum TipoToken {

    // Palavras reservadas
    PALAVRA_CHAVE_INTEIRO,
    PALAVRA_CHAVE_REAL,
    PALAVRA_CHAVE_TEXTO,
    PALAVRA_CHAVE_SE,
    PALAVRA_CHAVE_SENAO,
    PALAVRA_CHAVE_ENQUANTO,
    PALAVRA_CHAVE_LEIA,
    PALAVRA_CHAVE_ESCREVA,

    // Identificadores e literais
    IDENTIFICADOR,
    LITERAL_INTEIRO,
    LITERAL_DECIMAL,
    LITERAL_STRING,

    // Operadores aritméticos
    SOMA,
    SUBTRACAO,
    MULTIPLICACAO,
    DIVISAO,

    // Operadores relacionais e de igualdade
    MAIOR,
    MENOR,
    MAIOR_IGUAL,
    MENOR_IGUAL,
    IGUAL,
    DIFERENTE,

    // Operadores lógicos
    E_LOGICO,
    OU_LOGICO,
    NEGACAO,

    // Símbolos
    ATRIBUICAO,
    PONTO_VIRGULA,
    VIRGULA,
    PARENTESE_ESQUERDO,
    PARENTESE_DIREITO,
    CHAVE_ESQUERDA,
    CHAVE_DIREITA,

    // Fim do arquivo
    FIM_ARQUIVO
}
