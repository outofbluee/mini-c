# Mini-C — Entrega 3: Analisador Sintático

## O que esta etapa faz

O analisador léxico (`AnalisadorLexico`) transforma o código-fonte em tokens.
O analisador sintático (`AnalisadorSintatico`) consome esses tokens, verifica se
a sequência segue a gramática Mini-C e constrói uma Árvore Sintática Abstrata (AST).

## Construções reconhecidas

- Declarações: `inteiro`, `real` e `texto`;
- Atribuições e expressões;
- Entrada `leia(...)` e saída `escreva(...)`;
- Blocos `{ ... }`;
- Condicionais `se (...) { ... } senao { ... }`;
- Repetição `enquanto (...) { ... }`;
- Operadores aritméticos, relacionais, de igualdade e lógicos;
- Parênteses e operadores unários `-` e `!`.

## Mensagens de erro

Os erros sintáticos incluem linha e coluna do token em que a estrutura esperada
não corresponde à gramática. A análise sintática não verifica variáveis
não declaradas nem compatibilidade de tipos: isso pertence à Entrega 4 (semântica).

## Requisitos para executar

Este projeto usa recursos da linguagem Java 21 (records e switch expressions).
É necessário JDK 21 e Maven instalado. O JDK 11 não é suficiente para compilar
a versão atual do projeto.

## Executar os testes

Na pasta `projeto-minic-maven`, execute:

```bash
mvn test
```

## Executar o analisador

Ainda na pasta `projeto-minic-maven`, execute:

```bash
mvn package
java -cp target/classes br.com.grupoifs.minic.Main exemplos/programa.mc
```

O programa informa se a análise sintática foi concluída e imprime a AST construída.
Para analisar outro arquivo, substitua o caminho `exemplos/programa.mc`.
