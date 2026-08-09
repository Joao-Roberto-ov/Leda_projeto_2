public class ArvoreAVL {
    private NoAVL raiz;

    // Função utilitária para obter a altura do nó
    private int altura(NoAVL no) {
        if (no == null) return 0;
        return no.altura;
    }

    // Função utilitária para obter o fator de balanceamento
    private int fatorBalanceamento(NoAVL no) {
        if (no == null) return 0;
        return altura(no.esquerdo) - altura(no.direito);
    }

    // Rotação à Direita
    private NoAVL rotacaoDireita(NoAVL y) {
        System.out.println("[LOG - AVL] Rotacao a direita aplicada no nó de ID: " + y.jogador.getId());
        NoAVL x = y.esquerdo;
        NoAVL T2 = x.direito;

        x.direito = y;
        y.esquerdo = T2;

        y.altura = Math.max(altura(y.esquerdo), altura(y.direito)) + 1;
        x.altura = Math.max(altura(x.esquerdo), altura(x.direito)) + 1;

        return x;
    }

    // Rotação à Esquerda
    private NoAVL rotacaoEsquerda(NoAVL x) {
        System.out.println("[LOG - AVL] Rotacao a esquerda aplicada no nó de ID: " + x.jogador.getId());
        NoAVL y = x.direito;
        NoAVL T2 = y.esquerdo;

        y.esquerdo = x;
        x.direito = T2;

        x.altura = Math.max(altura(x.esquerdo), altura(x.direito)) + 1;
        y.altura = Math.max(altura(y.esquerdo), altura(y.direito)) + 1;

        return y;
    }

    // Metodo público de inserção
    public void inserir(Jogador jogador) {
        System.out.println("[LOG - AVL] Inserindo jogador de ID: " + jogador.getId());
        raiz = inserirRecursivo(raiz, jogador);
    }

    private NoAVL inserirRecursivo(NoAVL no, Jogador jogador) {
        if (no == null) return new NoAVL(jogador);

        // Usamos compareTo porque o ID é uma String
        int comparacao = jogador.getId().compareTo(no.jogador.getId());

        if (comparacao < 0) {
            no.esquerdo = inserirRecursivo(no.esquerdo, jogador);
        } else if (comparacao > 0) {
            no.direito = inserirRecursivo(no.direito, jogador);
        } else {
            System.out.println("[LOG - AVL] Jogador ja existe na arvore!");
            return no; // não é permitido id duplicado
        }

        no.altura = 1 + Math.max(altura(no.esquerdo), altura(no.direito));
        int balanceamento = fatorBalanceamento(no);

        // Casos de desbalanceamento
        // Esquerda Esquerda
        if (balanceamento > 1 && jogador.getId().compareTo(no.esquerdo.jogador.getId()) < 0)
            return rotacaoDireita(no);

        // Direita Direita
        if (balanceamento < -1 && jogador.getId().compareTo(no.direito.jogador.getId()) > 0)
            return rotacaoEsquerda(no);

        // Esquerda Direita
        if (balanceamento > 1 && jogador.getId().compareTo(no.esquerdo.jogador.getId()) > 0) {
            no.esquerdo = rotacaoEsquerda(no.esquerdo);
            return rotacaoDireita(no);
        }

        // Direita Esquerda
        if (balanceamento < -1 && jogador.getId().compareTo(no.direito.jogador.getId()) < 0) {
            no.direito = rotacaoDireita(no.direito);
            return rotacaoEsquerda(no);
        }

        return no;
    }

    // Busca (O(log n))
    public Jogador buscar(String id) {
        System.out.println("[LOG - AVL] Buscando jogador pelo ID: " + id);
        NoAVL resultado = buscarRecursivo(raiz, id);
        return (resultado != null) ? resultado.jogador : null;
    }

    private NoAVL buscarRecursivo(NoAVL no, String id) {
        if (no == null || no.jogador.getId().equals(id)) return no;

        if (no.jogador.getId().compareTo(id) > 0) {
            return buscarRecursivo(no.esquerdo, id);
        }
        return buscarRecursivo(no.direito, id);
    }

    // metodos de remoção

    public void remover(String id) {
        System.out.println("[LOG - AVL] Removendo jogador de ID: " + id);
        raiz = removerRecursivo(raiz, id);
    }

    private NoAVL removerRecursivo(NoAVL raiz, String id) {
        if (raiz == null) return raiz;

        int comparacao = id.compareTo(raiz.jogador.getId());

        if (comparacao < 0) {
            raiz.esquerdo = removerRecursivo(raiz.esquerdo, id);
        } else if (comparacao > 0) {
            raiz.direito = removerRecursivo(raiz.direito, id);
        } else {
            // Nó com apenas um filho ou sem filhos
            if ((raiz.esquerdo == null) || (raiz.direito == null)) {
                NoAVL temp = (raiz.esquerdo != null) ? raiz.esquerdo : raiz.direito;
                if (temp == null) {
                    raiz = null;
                } else {
                    raiz = temp;
                }
            } else {
                // Nó com dois filhos: pega o sucessor (menor nó da subárvore direita)
                NoAVL temp = noMinimo(raiz.direito);
                raiz.jogador = temp.jogador;
                raiz.direito = removerRecursivo(raiz.direito, temp.jogador.getId());
            }
        }

        if (raiz == null) return raiz;

        raiz.altura = Math.max(altura(raiz.esquerdo), altura(raiz.direito)) + 1;
        int balanceamento = fatorBalanceamento(raiz);

        // Casos de desbalanceamento pós-remoção
        if (balanceamento > 1 && fatorBalanceamento(raiz.esquerdo) >= 0)
            return rotacaoDireita(raiz);
        if (balanceamento > 1 && fatorBalanceamento(raiz.esquerdo) < 0) {
            raiz.esquerdo = rotacaoEsquerda(raiz.esquerdo);
            return rotacaoDireita(raiz);
        }
        if (balanceamento < -1 && fatorBalanceamento(raiz.direito) <= 0)
            return rotacaoEsquerda(raiz);
        if (balanceamento < -1 && fatorBalanceamento(raiz.direito) > 0) {
            raiz.direito = rotacaoDireita(raiz.direito);
            return rotacaoEsquerda(raiz);
        }

        return raiz;
    }

    private NoAVL noMinimo(NoAVL no) {
        NoAVL atual = no;
        while (atual.esquerdo != null) {
            atual = atual.esquerdo;
        }
        return atual;
    }
}