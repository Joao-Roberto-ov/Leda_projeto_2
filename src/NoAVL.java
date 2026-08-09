public class NoAVL {
    Jogador jogador;
    NoAVL esquerdo;
    NoAVL direito;
    int altura;

    public NoAVL(Jogador jogador) {
        this.jogador = jogador;
        this.altura = 1; // Novo nó é inicialmente adicionado na folha
    }
}