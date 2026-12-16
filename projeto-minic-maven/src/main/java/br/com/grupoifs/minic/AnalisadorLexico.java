
package br.com.grupoifs.minic;

import java.util.ArrayList;
import java.util.List;

public class AnalisadorLexico {

    // Código-fonte que será analisado
    private final String codigoFonte;

    // Lista de tokens encontrados
    private final List<Token> tokens;

    // Controle de posição no código
    private int inicio;
    private int atual;

    // Controle de localização
    private int linha;
    private int coluna;
    private int colunaInicio;

    // Construtor
    public AnalisadorLexico(String codigoFonte) {
        this.codigoFonte = codigoFonte;
        this.tokens = new ArrayList<>();

        this.inicio = 0;
        this.atual = 0;

        this.linha = 1;
        this.coluna = 1;
        this.colunaInicio = 1;
    }
    
    private char avancar() {
        char caractere = codigoFonte.charAt(atual);
        atual++;

        if (caractere == '\n') {
            linha++;
            coluna = 1;
        } else {
            coluna++;
        }

        return caractere;
    }
    
    private char espiar() {
        if (estaNoFim()) {
            return '\0';
        }

        return codigoFonte.charAt(atual);
    }
    
    private char espiarProximo() {
        if (atual + 1 >= codigoFonte.length()) {
            return '\0';
        }

        return codigoFonte.charAt(atual + 1);
    }
    
    private boolean corresponder(char esperado) {
        if (estaNoFim()) {
            return false;
        }

        if (codigoFonte.charAt(atual) != esperado) {
            return false;
        }

        atual++;
        coluna++;

        return true;
    }
    
    private boolean estaNoFim() {
        return atual >= codigoFonte.length();
    }
    
    private void adicionarToken(TipoToken tipo) {
        String lexema = codigoFonte.substring(inicio, atual);

        Token token = new Token(
            tipo,
            lexema,
            linha,
            colunaInicio
        );

        tokens.add(token);
    }
}