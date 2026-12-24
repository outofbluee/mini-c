// Exemplo de programa Mini-C para testar o Parser
inteiro idade;
real altura;
texto nome;

idade = 20;
altura = 1.75;
nome = "Ana";

se (idade >= 18) {
    escreva("Maior de idade:", nome, idade);
} senao {
    escreva("Menor de idade");
}

inteiro contador;
contador = 0;
enquanto (contador < 3) {
    escreva(contador);
    contador = contador + 1;
}
