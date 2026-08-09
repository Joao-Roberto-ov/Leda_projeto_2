public class ListaEncadeada<T> {
    private No<T> cabeca;
    private int tamanho;

    public ListaEncadeada() {
        this.cabeca = null;
        this.tamanho = 0;
    }

    // Inserção no início (O(1))
    public void inserirInicio(T dado) {
        No<T> novoNo = new No<>(dado);
        novoNo.proximo = cabeca;
        cabeca = novoNo;
        tamanho++;
        System.out.println("[LOG - Lista] Inserido no inicio. Tamanho atual: " + tamanho);
    }

    // Inserção no final (O(n))
    public void inserirFinal(T dado) {
        if (cabeca == null) {
            inserirInicio(dado);
            return;
        }
        No<T> atual = cabeca;
        while (atual.proximo != null) {
            atual = atual.proximo;
        }
        atual.proximo = new No<>(dado);
        tamanho++;
        System.out.println("[LOG - Lista] Inserido no final. Tamanho atual: " + tamanho);
    }

    // Remoção do início (O(1))
    public T removerInicio() {
        if (cabeca == null) {
            System.out.println("[LOG - Lista] Tentativa de remocao em lista vazia.");
            return null;
        }
        T dadoRemovido = cabeca.dado;
        cabeca = cabeca.proximo;
        tamanho--;
        System.out.println("[LOG - Lista] Removido do inicio. Tamanho atual: " + tamanho);
        return dadoRemovido;
    }

    public boolean estaVazia() {
        return tamanho == 0;
    }

    public int getTamanho() {
        return tamanho;
    }

    public No<T> getCabeca() {
        return cabeca;
    }
}