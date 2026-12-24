package br.com.grupoifs.minic;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import br.com.grupoifs.minic.ast.Programa;

/**
 * Ponto de entrada do compilador Mini-C.
 * Recebe o caminho de um arquivo .mc, executa o lexer e o parser e exibe a AST.
 */
public class Main {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Uso: java -jar scanner-minic-1.0-SNAPSHOT.jar <arquivo.mc>");
            System.out.println("Exemplo: java -jar scanner-minic-1.0-SNAPSHOT.jar exemplos/programa.mc");
            return;
        }

        Path arquivo = Paths.get(args[0]);

        try {
            String codigoFonte = Files.readString(arquivo, StandardCharsets.UTF_8);

            // Etapa 1: transforma os caracteres em tokens.
            AnalisadorLexico lexico = new AnalisadorLexico(codigoFonte);
            var tokens = lexico.analisar();

            // Etapa 2: valida a sequência de tokens e constrói a AST.
            AnalisadorSintatico sintatico = new AnalisadorSintatico(tokens);
            Programa programa = sintatico.analisar();

            System.out.println("Análise sintática concluída com sucesso!");
            System.out.println();
            System.out.println("Árvore Sintática Abstrata (AST):");
            System.out.println(programa);

        } catch (IOException e) {
            System.err.println("Não foi possível ler o arquivo '" + arquivo + "': " + e.getMessage());
            System.exit(1);
        } catch (RuntimeException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}
