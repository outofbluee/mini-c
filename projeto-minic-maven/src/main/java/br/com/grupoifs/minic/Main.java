package br.com.grupoifs.minic;

public class Main {

    public static void main(String[] args) {

        Token token = new Token(
            TipoToken.PALAVRA_CHAVE_INT,
            "int",
            1,
            1
        );

        System.out.println(token);
    }
}
