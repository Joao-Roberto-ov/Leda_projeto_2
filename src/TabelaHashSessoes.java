public class TabelaHashSessoes {
    private ListaEncadeada<EntradaSessao>[] tabela;
    private int capacidade;

    public TabelaHashSessoes(int capacidade) {
        this.capacidade = capacidade;
        this.tabela = new ListaEncadeada[capacidade];
        for (int i = 0; i < capacidade; i++) {
            tabela[i] = new ListaEncadeada<>(); // Inicializa cada índice com a Lista encadeada
        }
    }

    // Função de Hash
    private int hash(String token) {
        return Math.abs(token.hashCode()) % capacidade;
    }

    public void inserirSessao(String token, Jogador jogador) {
        int indice = hash(token);
        ListaEncadeada<EntradaSessao> lista = tabela[indice];

        // Verificando se já existe colisão nesse índice para o log
        if (!lista.estaVazia()) {
            System.out.println("[LOG - Tabela Hash] COLISAO DETECTADA no indice " + indice + " para o token " + token);
        }

        lista.inserirInicio(new EntradaSessao(token, jogador));
        System.out.println("[LOG - Tabela Hash] Sessao inserida no indice " + indice + ". Jogador: " + jogador.getNick());
    }

    // busca
    public Jogador buscarSessao(String token) {
        int indice = hash(token);
        ListaEncadeada<EntradaSessao> lista = tabela[indice];

        System.out.println("[LOG - Tabela Hash] Buscando token no indice " + indice);

        // Pega o primeiro nó da lista daquele índice
        No<EntradaSessao> atual = lista.getCabeca();

        // Percorre a lista encadeada procurando o token exato
        while (atual != null) {
            if (atual.dado.token.equals(token)) {
                System.out.println("[LOG - Tabela Hash] Sessao encontrada para o jogador: " + atual.dado.jogador.getNick());
                return atual.dado.jogador;
            }
            atual = atual.proximo;
        }

        System.out.println("[LOG - Tabela Hash] Sessao nao encontrada ou expirada.");
        return null;
    }
}