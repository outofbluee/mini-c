
package br.com.grupoifs.minic;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import br.com.grupoifs.minic.ast.*;

public class AnalisadorSintatico {

    private final List<Token> tokens;
    private int posicao;

    public AnalisadorSintatico(List<Token> tokens) {
        this.tokens = tokens;
        this.posicao = 0;
    }

    // Métodos auxiliares

    private Token atual() {
        return tokens.get(posicao);
    }

    private boolean estaNoFim() {
        return atual().getTipo() == TipoToken.FIM_ARQUIVO;
    }

    private Token avancar() {
        Token token = atual();

        if (!estaNoFim()) {
            posicao++;
        }

        return token;
    }

    private boolean verificar(TipoToken tipo) {
        return atual().getTipo() == tipo;
    }

    private Token consumir(TipoToken tipo, String mensagem) {
        if (verificar(tipo)) {
            return avancar();
        }

        Token token = atual();

        throw new RuntimeException(
            "Erro sintático na linha " + token.getLinha()
            + ", coluna " + token.getColuna()
            + ": " + mensagem
        );
    }

    // Análise do programa

    public Programa analisar() {
        return programa();
    }

    private Programa programa() {
        List<Instrucao> instrucoes = new ArrayList<>();

        while (!estaNoFim()) {
            instrucoes.add(instrucao());
        }

        consumir(
            TipoToken.FIM_ARQUIVO,
            "Esperado fim do arquivo."
        );

        return new Programa(instrucoes);
    }

    // Instruções

    private Instrucao instrucao() {
        return switch (atual().getTipo()) {

            case PALAVRA_CHAVE_INTEIRO,
                 PALAVRA_CHAVE_REAL,
                 PALAVRA_CHAVE_TEXTO -> declaracao();

            case IDENTIFICADOR -> atribuicao();

            case PALAVRA_CHAVE_LEIA -> entrada();

            case PALAVRA_CHAVE_ESCREVA -> saida();

            case PALAVRA_CHAVE_SE -> condicional();

            case PALAVRA_CHAVE_ENQUANTO -> repeticao();

            case CHAVE_ESQUERDA -> bloco();

            default -> {
                Token token = atual();

                throw new RuntimeException(
                    "Erro sintático na linha " + token.getLinha()
                    + ", coluna " + token.getColuna()
                    + ": instrução inválida."
                );
            }
        };
    }

    private Declaracao declaracao() {
        TipoVariavel tipo;

        if (verificar(TipoToken.PALAVRA_CHAVE_INTEIRO)) {
            avancar();
            tipo = TipoVariavel.INTEIRO;

        } else if (verificar(TipoToken.PALAVRA_CHAVE_REAL)) {
            avancar();
            tipo = TipoVariavel.REAL;

        } else {
            consumir(
                TipoToken.PALAVRA_CHAVE_TEXTO,
                "Esperado um tipo válido."
            );

            tipo = TipoVariavel.TEXTO;
        }

        String nome = consumir(
            TipoToken.IDENTIFICADOR,
            "Esperado um identificador."
        ).getLexema();

        consumir(
            TipoToken.PONTO_VIRGULA,
            "Esperado ';'."
        );

        return new Declaracao(tipo, nome);
    }

    private Atribuicao atribuicao() {
        String nome = consumir(
            TipoToken.IDENTIFICADOR,
            "Esperado um identificador."
        ).getLexema();

        consumir(
            TipoToken.ATRIBUICAO,
            "Esperado '='."
        );

        Expressao valor = expressao();

        consumir(
            TipoToken.PONTO_VIRGULA,
            "Esperado ';'."
        );

        return new Atribuicao(nome, valor);
    }

    // Expressões

    private Expressao expressao() {
        return expressaoLogica();
    }

    private Expressao expressaoLogica() {
        Expressao esquerda = expressaoRelacional();

        while (verificar(TipoToken.E_LOGICO)
                || verificar(TipoToken.OU_LOGICO)) {

            TipoToken tipo = avancar().getTipo();
            OperadorBinario operador = converterOperadorBinario(tipo);

            Expressao direita = expressaoRelacional();

            esquerda = new ExpressaoBinaria(
                esquerda,
                operador,
                direita
            );
        }

        return esquerda;
    }

    private Expressao expressaoRelacional() {
        Expressao esquerda = expressaoAditiva();

        while (verificar(TipoToken.MAIOR)
                || verificar(TipoToken.MENOR)
                || verificar(TipoToken.MAIOR_IGUAL)
                || verificar(TipoToken.MENOR_IGUAL)
                || verificar(TipoToken.IGUAL)
                || verificar(TipoToken.DIFERENTE)) {

            TipoToken tipo = avancar().getTipo();
            OperadorBinario operador = converterOperadorBinario(tipo);

            Expressao direita = expressaoAditiva();

            esquerda = new ExpressaoBinaria(
                esquerda,
                operador,
                direita
            );
        }

        return esquerda;
    }

    private Expressao expressaoAditiva() {
        Expressao esquerda = expressaoMultiplicativa();

        while (verificar(TipoToken.SOMA)
                || verificar(TipoToken.SUBTRACAO)) {

            TipoToken tipo = avancar().getTipo();
            OperadorBinario operador = converterOperadorBinario(tipo);

            Expressao direita = expressaoMultiplicativa();

            esquerda = new ExpressaoBinaria(
                esquerda,
                operador,
                direita
            );
        }

        return esquerda;
    }

    private Expressao expressaoMultiplicativa() {
        Expressao esquerda = expressaoUnaria();

        while (verificar(TipoToken.MULTIPLICACAO)
                || verificar(TipoToken.DIVISAO)) {

            TipoToken tipo = avancar().getTipo();
            OperadorBinario operador = converterOperadorBinario(tipo);

            Expressao direita = expressaoUnaria();

            esquerda = new ExpressaoBinaria(
                esquerda,
                operador,
                direita
            );
        }

        return esquerda;
    }

    private Expressao expressaoUnaria() {
        if (verificar(TipoToken.NEGACAO)
                || verificar(TipoToken.SUBTRACAO)) {

            TipoToken tipo = avancar().getTipo();

            OperadorUnario operador =
                tipo == TipoToken.NEGACAO
                    ? OperadorUnario.NEGACAO
                    : OperadorUnario.MENOS;

            Expressao operando = expressaoUnaria();

            return new ExpressaoUnaria(operador, operando);
        }

        return expressaoPrimaria();
    }

    private Expressao expressaoPrimaria() {
        if (verificar(TipoToken.LITERAL_INTEIRO)) {
            String valor = avancar().getLexema();

            return new Literal(valor, TipoLiteral.INTEIRO);

        } else if (verificar(TipoToken.LITERAL_DECIMAL)) {
            String valor = avancar().getLexema();

            return new Literal(valor, TipoLiteral.DECIMAL);

        } else if (verificar(TipoToken.LITERAL_STRING)) {
            String valor = avancar().getLexema();

            return new Literal(valor, TipoLiteral.TEXTO);

        } else if (verificar(TipoToken.IDENTIFICADOR)) {
            String nome = avancar().getLexema();

            return new Variavel(nome);

        } else if (verificar(TipoToken.PARENTESE_ESQUERDO)) {
            avancar();

            Expressao expressao = expressao();

            consumir(
                TipoToken.PARENTESE_DIREITO,
                "Esperado ')'."
            );

            return expressao;
        }

        Token token = atual();

        throw new RuntimeException(
            "Erro sintático na linha " + token.getLinha()
            + ", coluna " + token.getColuna()
            + ": expressão inválida."
        );
    }

    private OperadorBinario converterOperadorBinario(TipoToken tipo) {
        return switch (tipo) {
            case SOMA -> OperadorBinario.SOMA;
            case SUBTRACAO -> OperadorBinario.SUBTRACAO;
            case MULTIPLICACAO -> OperadorBinario.MULTIPLICACAO;
            case DIVISAO -> OperadorBinario.DIVISAO;

            case MAIOR -> OperadorBinario.MAIOR;
            case MENOR -> OperadorBinario.MENOR;
            case MAIOR_IGUAL -> OperadorBinario.MAIOR_IGUAL;
            case MENOR_IGUAL -> OperadorBinario.MENOR_IGUAL;
            case IGUAL -> OperadorBinario.IGUAL;
            case DIFERENTE -> OperadorBinario.DIFERENTE;

            case E_LOGICO -> OperadorBinario.E_LOGICO;
            case OU_LOGICO -> OperadorBinario.OU_LOGICO;

            default -> throw new IllegalArgumentException(
                "Operador binário não reconhecido: " + tipo
            );
        };
    }

    // Entrada e saída

    private Entrada entrada() {
        consumir(
            TipoToken.PALAVRA_CHAVE_LEIA,
            "Esperado 'leia'."
        );

        consumir(
            TipoToken.PARENTESE_ESQUERDO,
            "Esperado '(' após 'leia'."
        );

        String nome = consumir(
            TipoToken.IDENTIFICADOR,
            "Esperado um identificador."
        ).getLexema();

        consumir(
            TipoToken.PARENTESE_DIREITO,
            "Esperado ')'."
        );

        consumir(
            TipoToken.PONTO_VIRGULA,
            "Esperado ';'."
        );

        return new Entrada(nome);
    }

    private Saida saida() {
        consumir(
            TipoToken.PALAVRA_CHAVE_ESCREVA,
            "Esperado 'escreva'."
        );

        consumir(
            TipoToken.PARENTESE_ESQUERDO,
            "Esperado '(' após 'escreva'."
        );

        List<Expressao> expressoes = listaExpressoes();

        consumir(
            TipoToken.PARENTESE_DIREITO,
            "Esperado ')'."
        );

        consumir(
            TipoToken.PONTO_VIRGULA,
            "Esperado ';'."
        );

        return new Saida(expressoes);
    }

    private List<Expressao> listaExpressoes() {
        List<Expressao> expressoes = new ArrayList<>();

        expressoes.add(expressao());

        while (verificar(TipoToken.VIRGULA)) {
            avancar();
            expressoes.add(expressao());
        }

        return expressoes;
    }

    // Blocos e estruturas de controle

    private Bloco bloco() {
        consumir(
            TipoToken.CHAVE_ESQUERDA,
            "Esperado '{'."
        );

        List<Instrucao> instrucoes = new ArrayList<>();

        while (!verificar(TipoToken.CHAVE_DIREITA) && !estaNoFim()) {
            instrucoes.add(instrucao());
        }

        consumir(
            TipoToken.CHAVE_DIREITA,
            "Esperado '}'."
        );

        return new Bloco(instrucoes);
    }

    private Condicional condicional() {
        consumir(
            TipoToken.PALAVRA_CHAVE_SE,
            "Esperado 'se'."
        );

        consumir(
            TipoToken.PARENTESE_ESQUERDO,
            "Esperado '(' após 'se'."
        );

        Expressao condicao = expressao();

        consumir(
            TipoToken.PARENTESE_DIREITO,
            "Esperado ')' após a condição."
        );

        Bloco blocoSe = bloco();
        Optional<Bloco> blocoSenao = Optional.empty();

        if (verificar(TipoToken.PALAVRA_CHAVE_SENAO)) {
            avancar();
            blocoSenao = Optional.of(bloco());
        }

        return new Condicional(condicao, blocoSe, blocoSenao);
    }

    private Repeticao repeticao() {
        consumir(
            TipoToken.PALAVRA_CHAVE_ENQUANTO,
            "Esperado 'enquanto'."
        );

        consumir(
            TipoToken.PARENTESE_ESQUERDO,
            "Esperado '(' após 'enquanto'."
        );

        Expressao condicao = expressao();

        consumir(
            TipoToken.PARENTESE_DIREITO,
            "Esperado ')' após a condição."
        );

        Bloco bloco = bloco();

        return new Repeticao(condicao, bloco);
    }
}
