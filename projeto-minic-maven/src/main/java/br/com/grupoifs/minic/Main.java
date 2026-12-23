package br.com.grupoifs.minic;

public class Main {

    public static void main(String[] args) {

        Token token = new Token(
            TipoToken.PALAVRA_CHAVE_INTEIRO,
            "int",
            1,
            1
        );

        System.out.println(token);
    }
}
