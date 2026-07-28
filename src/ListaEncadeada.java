public class ListaEncadeada<T> {
    private No<T> cabeca;
    private int tamanho;

    public ListaEncadeada(){
        this.cabeca = null;
        this.tamanho = 0;
    }

    public void colocarNoInicio(T dado){
        No<T> novoNo = new No<>(dado);
        novoNo.proximo = cabeca;
        cabeca = novoNo;
        tamanho ++;
        System.out.println("Log da Lista -- Inserido no inicio. Tamanho atual: "+ tamanho);
    }

    public void colocarNoFinal(T dado){
        if (cabeca == null){
            colocarNoInicio(dado);
            return;
        }

        No<T> atual = cabeca;
        while (atual.proximo != null){
            atual = atual.proximo;
        }
        atual.proximo = new No<>(dado);
        tamanho++;
        System.out.println("Log da Lista -- Inserido no final. Tamanho atual: " + tamanho);
    }

    public T removerInicio(){
        if (cabeca == null){
            System.out.println("Log da Lista -- Tentativa de remoção em lista vazia");
            return null;
        }
        T dadoRemovido = cabeca.dado;
        cabeca = cabeca.proximo;
        tamanho--;
        System.out.println("log da Lista -- Removido do inicio. Tamanho atual: " + tamanho);
        return dadoRemovido;
    }

    public boolean estaVazia(){
        return tamanho == 0;
    }

    public int getTamanho(){
        return tamanho;
    }
}
