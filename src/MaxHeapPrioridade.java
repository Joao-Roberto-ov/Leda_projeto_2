public class MaxHeapPrioridade {
    private Jogador[] heap;
    private int tamanho;
    private int capacidade;

    public MaxHeapPrioridade(int capacidade) {
        this.capacidade = capacidade;
        this.tamanho = 0;
        this.heap = new Jogador[capacidade];
    }

    private int pai(int i) { return (i - 1) / 2; }
    private int filhoEsquerdo(int i) { return (2 * i) + 1; }
    private int filhoDireito(int i) { return (2 * i) + 2; }

    // Compara a prioridade entre dois jogadores (VIP > Level)
    private boolean temPrioridade(Jogador j1, Jogador j2) {
        if (j1.isVip() && !j2.isVip()) return true;
        if (!j1.isVip() && j2.isVip()) return false;
        return j1.getLevel() > j2.getLevel();
    }

    private void trocar(int i, int j) {
        Jogador temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
        System.out.println("[LOG - Heap] Swap: Trocando posicoes " + i + " e " + j);
    }

    public void inserir(Jogador jogador) {
        if (tamanho == capacidade) {
            System.out.println("[LOG - Heap] Heap cheia!");
            return;
        }

        heap[tamanho] = jogador;
        int atual = tamanho;
        tamanho++;

        System.out.println("[LOG - Heap] Inserindo jogador: " + jogador.getNick());

        // Heapify Up
        while (atual != 0 && temPrioridade(heap[atual], heap[pai(atual)])) {
            trocar(atual, pai(atual));
            atual = pai(atual);
        }
    }

    public Jogador extrairMaximo() {
        if (tamanho <= 0) {
            System.out.println("[LOG - Heap] Heap vazia!");
            return null;
        }
        if (tamanho == 1) {
            tamanho--;
            return heap[0];
        }

        Jogador raiz = heap[0];
        heap[0] = heap[tamanho - 1]; // Move o último para a raiz
        tamanho--;

        System.out.println("[LOG - Heap] Extraindo jogador de maior prioridade: " + raiz.getNick());
        heapifyDown(0);

        return raiz;
    }

    // Heapify Down
    private void heapifyDown(int i) {
        int maior = i;
        int esq = filhoEsquerdo(i);
        int dir = filhoDireito(i);

        if (esq < tamanho && temPrioridade(heap[esq], heap[maior])) {
            maior = esq;
        }
        if (dir < tamanho && temPrioridade(heap[dir], heap[maior])) {
            maior = dir;
        }

        if (maior != i) {
            trocar(i, maior);
            heapifyDown(maior);
        }
    }
}