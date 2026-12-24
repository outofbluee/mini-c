package br.com.grupoifs.minic;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class AnalisadorSintaticoTest {

    private void analisarCodigo(String codigoFonte) {
        AnalisadorLexico lexico = new AnalisadorLexico(codigoFonte);
        AnalisadorSintatico sintatico = new AnalisadorSintatico(lexico.analisar());
        sintatico.analisar();
    }

    // Programa

    @Test
    void deveAceitarProgramaVazio() {
        assertDoesNotThrow(() -> analisarCodigo(""));
    }

    @Test
    void deveAceitarProgramaComVariasInstrucoes() {
        String codigo = """
            inteiro idade;
            real altura;
            texto nome;
            idade = 20;
            altura = 1.75;
            nome = "Ana";
            escreva(nome, idade, altura);
            """;

        assertDoesNotThrow(() -> analisarCodigo(codigo));
    }

    @Test
    void deveRejeitarInstrucaoInvalida() {
        assertThrows(RuntimeException.class,
            () -> analisarCodigo("@"));
    }

    // Declaracoes e atribuicoes

    @Test
    void deveAceitarDeclaracoesDosTresTipos() {
        String codigo = "inteiro quantidade; real preco; texto descricao;";
        assertDoesNotThrow(() -> analisarCodigo(codigo));
    }

    @Test
    void deveRejeitarDeclaracaoSemIdentificador() {
        assertThrows(RuntimeException.class,
            () -> analisarCodigo("inteiro ;"));
    }

    @Test
    void deveRejeitarDeclaracaoSemPontoEVirgula() {
        assertThrows(RuntimeException.class,
            () -> analisarCodigo("inteiro idade"));
    }

    @Test
    void deveAceitarAtribuicoesComExpressoes() {
        String codigo = """
            inteiro resultado;
            resultado = 10 + 2 * (8 - 3);
            resultado = -resultado;
            resultado = !resultado;
            """;

        assertDoesNotThrow(() -> analisarCodigo(codigo));
    }

    @Test
    void deveRejeitarAtribuicaoSemOperadorDeAtribuicao() {
        assertThrows(RuntimeException.class,
            () -> analisarCodigo("inteiro x; x 10;"));
    }

    @Test
    void deveRejeitarAtribuicaoComExpressaoIncompleta() {
        assertThrows(RuntimeException.class,
            () -> analisarCodigo("inteiro x; x = 10 + ;"));
    }

    // Entrada e saida

    @Test
    void deveAceitarEntrada() {
        assertDoesNotThrow(() -> analisarCodigo("inteiro idade; leia(idade);"));
    }

    @Test
    void deveRejeitarEntradaSemIdentificador() {
        assertThrows(RuntimeException.class,
            () -> analisarCodigo("leia(10);"));
    }

    @Test
    void deveAceitarSaidaComUmaOuMaisExpressoes() {
        String codigo = """
            inteiro x;
            escreva("Valor:");
            escreva(x, x + 1, 3.5);
            """;

        assertDoesNotThrow(() -> analisarCodigo(codigo));
    }

    @Test
    void deveRejeitarSaidaComListaVazia() {
        assertThrows(RuntimeException.class,
            () -> analisarCodigo("escreva();"));
    }

    // Blocos e estruturas de controle

    @Test
    void deveAceitarBlocoVazioEBlocoComInstrucoes() {
        String codigo = "{} { inteiro x; x = 1; }";
        assertDoesNotThrow(() -> analisarCodigo(codigo));
    }

    @Test
    void deveRejeitarBlocoSemChaveDeFechamento() {
        assertThrows(RuntimeException.class,
            () -> analisarCodigo("{ inteiro x;"));
    }

    @Test
    void deveAceitarCondicionalSemSenao() {
        String codigo = "se (idade >= 18) { escreva(\"Maior\"); }";
        assertDoesNotThrow(() -> analisarCodigo(codigo));
    }

    @Test
    void deveAceitarCondicionalComSenao() {
        String codigo = """
            se (idade >= 18) {
                escreva("Maior");
            } senao {
                escreva("Menor");
            }
            """;

        assertDoesNotThrow(() -> analisarCodigo(codigo));
    }

    @Test
    void deveRejeitarCondicionalSemParenteses() {
        assertThrows(RuntimeException.class,
            () -> analisarCodigo("se idade >= 18 { escreva(1); }"));
    }

    @Test
    void deveRejeitarSenaoSemBloco() {
        assertThrows(RuntimeException.class,
            () -> analisarCodigo("se (x > 0) {} senao escreva(x);"));
    }

    @Test
    void deveAceitarRepeticaoEnquanto() {
        String codigo = """
            inteiro contador;
            contador = 0;
            enquanto (contador < 5) {
                escreva(contador);
                contador = contador + 1;
            }
            """;

        assertDoesNotThrow(() -> analisarCodigo(codigo));
    }

    @Test
    void deveRejeitarRepeticaoSemBloco() {
        assertThrows(RuntimeException.class,
            () -> analisarCodigo("enquanto (x < 5) escreva(x);"));
    }

    // Expressoes

    @Test
    void deveAceitarExpressoesAritmeticasRelacionaisELogicas() {
        String codigo = """
            inteiro x;
            x = (1 + 2) * 3 / 4 - 5;
            se (x >= 1 && x != 2 || !x) {
                escreva(x);
            }
            """;

        assertDoesNotThrow(() -> analisarCodigo(codigo));
    }

    @Test
    void deveRejeitarExpressaoComParentesesNaoFechados() {
        assertThrows(RuntimeException.class,
            () -> analisarCodigo("inteiro x; x = (1 + 2;"));
    }

    @Test
    void deveConstruirUmaAstComAsInstrucoesDoPrograma() {
        AnalisadorLexico lexico = new AnalisadorLexico(
            "inteiro idade; idade = 20; escreva(idade);"
        );
        AnalisadorSintatico sintatico = new AnalisadorSintatico(lexico.analisar());

        br.com.grupoifs.minic.ast.Programa programa = sintatico.analisar();

        org.junit.jupiter.api.Assertions.assertEquals(3, programa.instrucoes().size());
        org.junit.jupiter.api.Assertions.assertInstanceOf(
            br.com.grupoifs.minic.ast.Declaracao.class, programa.instrucoes().get(0)
        );
        org.junit.jupiter.api.Assertions.assertInstanceOf(
            br.com.grupoifs.minic.ast.Atribuicao.class, programa.instrucoes().get(1)
        );
        org.junit.jupiter.api.Assertions.assertInstanceOf(
            br.com.grupoifs.minic.ast.Saida.class, programa.instrucoes().get(2)
        );
    }
}
