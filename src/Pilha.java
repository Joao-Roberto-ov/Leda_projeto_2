public class Pilha<T> {
    private ListaEncadeada<T> lista;

    public Pilha() {
        this.lista = new ListaEncadeada<>();
    }

    // Push: Insere no topo da pilha (início da lista)
    public void push(T dado) {
        lista.inserirInicio(dado);
        System.out.println("[LOG - Pilha] Push executado.");
    }

    // Pop: Remove e retorna o elemento do topo
    public T pop() {
        if (isEmpty()) {
            System.out.println("[LOG - Pilha] Tentativa de Pop em pilha vazia.");
            return null;
        }
        T removido = lista.removerInicio();
        System.out.println("[LOG - Pilha] Pop executado.");
        return removido;
    }

    public boolean isEmpty() {
        return lista.estaVazia();
    }
}
