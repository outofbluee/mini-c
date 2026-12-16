package br.com.grupoifs.minic;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class TokenTest {

    @Test
    public void deveCriarTokenCorretamente() {

        Token token = new Token(
            TipoToken.PALAVRA_CHAVE_INT,
            "int",
            1,
            1
        );

        assertEquals(TipoToken.PALAVRA_CHAVE_INT, token.getTipo());
        assertEquals("int", token.getLexema());
        assertEquals(1, token.getLinha());
        assertEquals(1, token.getColuna());
    }
}
