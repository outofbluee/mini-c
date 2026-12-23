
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
	private int linhaInicio;
	private int coluna;
	private int colunaInicio;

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

	private boolean ehLetra(char caractere) {
		return (caractere >= 'a' && caractere <= 'z') || (caractere >= 'A' && caractere <= 'Z');
	}

	private boolean ehDigito(char caractere) {
		return caractere >= '0' && caractere <= '9';
	}

	private void adicionarToken(TipoToken tipo) {
	    String lexema = codigoFonte.substring(inicio, atual);

	    Token token = new Token(
	        tipo,
	        lexema,
	        linhaInicio,
	        colunaInicio
	    );

	    tokens.add(token);
	}

	public List<Token> analisar() {

		while (!estaNoFim()) {
			inicio = atual;
			linhaInicio = linha;
			colunaInicio = coluna;

			analisarToken();
		}

		tokens.add(new Token(TipoToken.FIM_ARQUIVO, "", linha, coluna));

		return List.copyOf(tokens);
	}

	private void analisarToken() {

		char caractere = avancar();

		if (Character.isWhitespace(caractere)) {
			return;
		}

		if (ehLetra(caractere)) {
			analisarIdentificador();
			return;
		}

		if (ehDigito(caractere)) {
			analisarNumero();
			return;
		}

		if (caractere == '"') {
			analisarString();
			return;
		}

		switch (caractere) {
		// Operadores aritméticos
		case '+' -> adicionarToken(TipoToken.SOMA);
		case '-' -> adicionarToken(TipoToken.SUBTRACAO);
		case '*' -> adicionarToken(TipoToken.MULTIPLICACAO);
		case '/' -> {
			if (corresponder('/')) {
				// Comentário de uma linha
				while (espiar() != '\n' && !estaNoFim()) {
					avancar();
				}
			} else if (corresponder('*')) {
				// Comentário de várias linhas
				analisarComentarioBloco();
			} else {
				// Operador de divisão
				adicionarToken(TipoToken.DIVISAO);
			}
		}

		// Operadores relacionais
		case '>' -> adicionarToken(corresponder('=') ? TipoToken.MAIOR_IGUAL : TipoToken.MAIOR);

		case '<' -> adicionarToken(corresponder('=') ? TipoToken.MENOR_IGUAL : TipoToken.MENOR);

		// Operadores de igualdade e negação
		case '=' -> adicionarToken(corresponder('=') ? TipoToken.IGUAL : TipoToken.ATRIBUICAO);

		case '!' -> adicionarToken(corresponder('=') ? TipoToken.DIFERENTE : TipoToken.NEGACAO);

		// Operadores lógicos
		case '&' -> {
			if (corresponder('&')) {
				adicionarToken(TipoToken.E_LOGICO);
			} else {
				throw new RuntimeException("Operador '&' inválido na linha " + linha + ", coluna " + colunaInicio);
			}
		}

		case '|' -> {
			if (corresponder('|')) {
				adicionarToken(TipoToken.OU_LOGICO);
			} else {
				throw new RuntimeException("Operador '|' inválido na linha " + linha + ", coluna " + colunaInicio);
			}
		}

		// Símbolos de pontuação
		case ';' -> adicionarToken(TipoToken.PONTO_VIRGULA);
		case ',' -> adicionarToken(TipoToken.VIRGULA);
		case '(' -> adicionarToken(TipoToken.PARENTESE_ESQUERDO);
		case ')' -> adicionarToken(TipoToken.PARENTESE_DIREITO);
		case '{' -> adicionarToken(TipoToken.CHAVE_ESQUERDA);
		case '}' -> adicionarToken(TipoToken.CHAVE_DIREITA);

		default -> throw new RuntimeException(
				"Caractere inesperado '" + caractere + "' na linha " + linha + ", coluna " + colunaInicio);
		}

	}

	private void analisarIdentificador() {

		while (ehLetra(espiar()) || ehDigito(espiar()) || espiar() == '_') {
			avancar();
		}

		String lexema = codigoFonte.substring(inicio, atual);

		TipoToken tipo = identificarPalavraReservada(lexema);

		tokens.add(new Token(tipo, lexema, linhaInicio, colunaInicio));
	}

	private TipoToken identificarPalavraReservada(String lexema) {

		return switch (lexema) {
		case "inteiro" -> TipoToken.PALAVRA_CHAVE_INTEIRO;
		case "real" -> TipoToken.PALAVRA_CHAVE_REAL;
		case "texto" -> TipoToken.PALAVRA_CHAVE_TEXTO;
		case "se" -> TipoToken.PALAVRA_CHAVE_SE;
		case "senao" -> TipoToken.PALAVRA_CHAVE_SENAO;
		case "enquanto" -> TipoToken.PALAVRA_CHAVE_ENQUANTO;
		case "leia" -> TipoToken.PALAVRA_CHAVE_LEIA;
		case "escreva" -> TipoToken.PALAVRA_CHAVE_ESCREVA;
		default -> TipoToken.IDENTIFICADOR;
		};
	}

	private void analisarNumero() {

		while (ehDigito(espiar())) {
			avancar();
		}

		// Verifica se existe uma parte decimal
		if (espiar() == '.' && ehDigito(espiarProximo())) {
			avancar();

			while (ehDigito(espiar())) {
				avancar();
			}

			adicionarToken(TipoToken.LITERAL_DECIMAL);
			return;
		}

		adicionarToken(TipoToken.LITERAL_INTEIRO);
	}

	private void analisarString() {

		while (espiar() != '"' && !estaNoFim() && espiar() != '\n') {
			avancar();
		}

		if (estaNoFim() || espiar() != '"') {
			throw new RuntimeException("String não terminada na linha " + linha + ", coluna " + colunaInicio);
		}

		// Consome a aspa de fechamento
		avancar();

		adicionarToken(TipoToken.LITERAL_STRING);
	}

	private void analisarComentarioBloco() {
		while (!estaNoFim()) {

			if (espiar() == '*' && espiarProximo() == '/') {
				avancar(); // Consome *
				avancar(); // Consome /
				return;
			}

			avancar();
		}

		throw new RuntimeException("Comentário de bloco não terminado na linha " + linha);
	}

}