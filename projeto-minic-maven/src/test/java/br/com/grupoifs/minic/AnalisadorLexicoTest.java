
package br.com.grupoifs.minic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

public class AnalisadorLexicoTest {

	@Test
	public void deveReconhecerPalavrasReservadas() {

		AnalisadorLexico analisador = new AnalisadorLexico("inteiro real texto se senao enquanto leia escreva");

		List<Token> tokens = analisador.analisar();

		assertEquals(TipoToken.PALAVRA_CHAVE_INTEIRO, tokens.get(0).getTipo());
		assertEquals(TipoToken.PALAVRA_CHAVE_REAL, tokens.get(1).getTipo());
		assertEquals(TipoToken.PALAVRA_CHAVE_TEXTO, tokens.get(2).getTipo());
		assertEquals(TipoToken.PALAVRA_CHAVE_SE, tokens.get(3).getTipo());
		assertEquals(TipoToken.PALAVRA_CHAVE_SENAO, tokens.get(4).getTipo());
		assertEquals(TipoToken.PALAVRA_CHAVE_ENQUANTO, tokens.get(5).getTipo());
		assertEquals(TipoToken.PALAVRA_CHAVE_LEIA, tokens.get(6).getTipo());
		assertEquals(TipoToken.PALAVRA_CHAVE_ESCREVA, tokens.get(7).getTipo());

		assertEquals(TipoToken.FIM_ARQUIVO, tokens.get(8).getTipo());
	}

	@Test
	public void deveReconhecerIdentificadores() {

		AnalisadorLexico analisador = new AnalisadorLexico("idade altura nome1 minha_variavel");

		List<Token> tokens = analisador.analisar();

		assertEquals(TipoToken.IDENTIFICADOR, tokens.get(0).getTipo());
		assertEquals("idade", tokens.get(0).getLexema());

		assertEquals(TipoToken.IDENTIFICADOR, tokens.get(1).getTipo());
		assertEquals("altura", tokens.get(1).getLexema());

		assertEquals(TipoToken.IDENTIFICADOR, tokens.get(2).getTipo());
		assertEquals("nome1", tokens.get(2).getLexema());

		assertEquals(TipoToken.IDENTIFICADOR, tokens.get(3).getTipo());
		assertEquals("minha_variavel", tokens.get(3).getLexema());
	}

	@Test
	public void deveDiferenciarPalavraReservadaDeIdentificador() {

		AnalisadorLexico analisador = new AnalisadorLexico("inteiro numero");

		List<Token> tokens = analisador.analisar();

		assertEquals(TipoToken.PALAVRA_CHAVE_INTEIRO, tokens.get(0).getTipo());
		assertEquals(TipoToken.IDENTIFICADOR, tokens.get(1).getTipo());
	}

	@Test
	public void deveReconhecerNumerosInteiros() {

		AnalisadorLexico analisador = new AnalisadorLexico("10 250 1000");

		List<Token> tokens = analisador.analisar();

		assertEquals(TipoToken.LITERAL_INTEIRO, tokens.get(0).getTipo());
		assertEquals("10", tokens.get(0).getLexema());

		assertEquals(TipoToken.LITERAL_INTEIRO, tokens.get(1).getTipo());
		assertEquals("250", tokens.get(1).getLexema());

		assertEquals(TipoToken.LITERAL_INTEIRO, tokens.get(2).getTipo());
		assertEquals("1000", tokens.get(2).getLexema());
	}

	@Test
	public void deveReconhecerNumerosDecimais() {

		AnalisadorLexico analisador = new AnalisadorLexico("5.5 10.75");

		List<Token> tokens = analisador.analisar();

		assertEquals(TipoToken.LITERAL_DECIMAL, tokens.get(0).getTipo());
		assertEquals("5.5", tokens.get(0).getLexema());

		assertEquals(TipoToken.LITERAL_DECIMAL, tokens.get(1).getTipo());
		assertEquals("10.75", tokens.get(1).getLexema());
	}

	@Test
	public void deveReconhecerStrings() {

		AnalisadorLexico analisador = new AnalisadorLexico("\"Olá mundo\" \"Mini-C\"");

		List<Token> tokens = analisador.analisar();

		assertEquals(TipoToken.LITERAL_STRING, tokens.get(0).getTipo());
		assertEquals("\"Olá mundo\"", tokens.get(0).getLexema());

		assertEquals(TipoToken.LITERAL_STRING, tokens.get(1).getTipo());
		assertEquals("\"Mini-C\"", tokens.get(1).getLexema());
	}

	@Test
	public void deveReconhecerOperadoresESimbolos() {
		AnalisadorLexico analisador = new AnalisadorLexico("+ - * / > < ! = ; , ( ) { }");

		List<Token> tokens = analisador.analisar();

		TipoToken[] tiposEsperados = { TipoToken.SOMA, TipoToken.SUBTRACAO, TipoToken.MULTIPLICACAO, TipoToken.DIVISAO,
				TipoToken.MAIOR, TipoToken.MENOR, TipoToken.NEGACAO, TipoToken.ATRIBUICAO, TipoToken.PONTO_VIRGULA,
				TipoToken.VIRGULA, TipoToken.PARENTESE_ESQUERDO, TipoToken.PARENTESE_DIREITO, TipoToken.CHAVE_ESQUERDA,
				TipoToken.CHAVE_DIREITA, TipoToken.FIM_ARQUIVO };

		assertEquals(tiposEsperados.length, tokens.size());

		for (int i = 0; i < tiposEsperados.length; i++) {
			assertEquals(tiposEsperados[i], tokens.get(i).getTipo());
		}
	}

	@Test
	public void deveReconhecerOperadoresCompostos() {
		AnalisadorLexico analisador = new AnalisadorLexico(">= <= == != && || > < ! =");

		List<Token> tokens = analisador.analisar();

		TipoToken[] tiposEsperados = { TipoToken.MAIOR_IGUAL, TipoToken.MENOR_IGUAL, TipoToken.IGUAL,
				TipoToken.DIFERENTE, TipoToken.E_LOGICO, TipoToken.OU_LOGICO, TipoToken.MAIOR, TipoToken.MENOR,
				TipoToken.NEGACAO, TipoToken.ATRIBUICAO, TipoToken.FIM_ARQUIVO };

		assertEquals(tiposEsperados.length, tokens.size());

		for (int i = 0; i < tiposEsperados.length; i++) {
			assertEquals(tiposEsperados[i], tokens.get(i).getTipo());
		}
	}

	@Test
	public void deveRejeitarOperadoresLogicosIncompletos() {
		assertThrows(RuntimeException.class, () -> new AnalisadorLexico("&").analisar());

		assertThrows(RuntimeException.class, () -> new AnalisadorLexico("|").analisar());
	}

	@Test
	public void deveIgnorarComentarioDeLinha() {
		AnalisadorLexico analisador = new AnalisadorLexico("inteiro idade; // declaração da idade\nescreva(idade);");

		List<Token> tokens = analisador.analisar();

		TipoToken[] tiposEsperados = { TipoToken.PALAVRA_CHAVE_INTEIRO, TipoToken.IDENTIFICADOR, TipoToken.PONTO_VIRGULA,
				TipoToken.PALAVRA_CHAVE_ESCREVA, TipoToken.PARENTESE_ESQUERDO, TipoToken.IDENTIFICADOR,
				TipoToken.PARENTESE_DIREITO, TipoToken.PONTO_VIRGULA, TipoToken.FIM_ARQUIVO };

		assertEquals(tiposEsperados.length, tokens.size());

		for (int i = 0; i < tiposEsperados.length; i++) {
			assertEquals(tiposEsperados[i], tokens.get(i).getTipo());
		}
	}

	@Test
	public void deveIgnorarComentarioDeBloco() {
		AnalisadorLexico analisador = new AnalisadorLexico("inteiro /* comentário\n de bloco */ idade;");

		List<Token> tokens = analisador.analisar();

		assertEquals(4, tokens.size());
		assertEquals(TipoToken.PALAVRA_CHAVE_INTEIRO, tokens.get(0).getTipo());
		assertEquals(TipoToken.IDENTIFICADOR, tokens.get(1).getTipo());
		assertEquals(TipoToken.PONTO_VIRGULA, tokens.get(2).getTipo());
		assertEquals(TipoToken.FIM_ARQUIVO, tokens.get(3).getTipo());
	}

	@Test
	public void deveRejeitarComentarioDeBlocoNaoTerminado() {
		assertThrows(RuntimeException.class,
				() -> new AnalisadorLexico("int idade; /* comentário sem fechamento").analisar());
	}
	
	@Test
	public void deveRegistrarPosicaoDosTokens() {
	    AnalisadorLexico analisador =
	        new AnalisadorLexico("int idade;\nprint(idade);");

	    List<Token> tokens = analisador.analisar();

	    assertEquals(1, tokens.get(0).getLinha());
	    assertEquals(1, tokens.get(0).getColuna());

	    assertEquals(2, tokens.get(3).getLinha());
	    assertEquals(1, tokens.get(3).getColuna());
	}

}
