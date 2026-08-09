public class FilaMatchmaking<T> {
    private Pilha<T> pilhaEntrada;
    private Pilha<T> pilhaSaida;

    public FilaMatchmaking() {
        this.pilhaEntrada = new Pilha<>();
        this.pilhaSaida = new Pilha<>();
    }

    // Enqueue: Adiciona o jogador ao final da fila
    public void entrarNaFila(T dado) {
        System.out.println("[LOG - Fila] Enqueue: Adicionando elemento na Pilha de Entrada.");
        pilhaEntrada.push(dado);
    }

    // Dequeue: Remove e retorna o jogador do início da fila
    public T sairDaFila() {
        System.out.println("[LOG - Fila] Dequeue solicitado.");

        // Se a pilha de saída estiver vazia, transfere tudo da entrada para a saída
        if (pilhaSaida.isEmpty()) {
            System.out.println("[LOG - Fila] Pilha de Saida vazia. Transferindo elementos da Pilha de Entrada...");
            while (!pilhaEntrada.isEmpty()) {
                pilhaSaida.push(pilhaEntrada.pop());
            }
        }

        // Se ainda estiver vazia após a tentativa de transferência, a fila inteira está vazia
        if (pilhaSaida.isEmpty()) {
            System.out.println("[LOG - Fila] A fila esta completamente vazia.");
            return null;
        }

        System.out.println("[LOG - Fila] Removendo elemento da Pilha de Saida.");
        return pilhaSaida.pop();
    }

    public boolean isVazia() {
        return pilhaEntrada.isEmpty() && pilhaSaida.isEmpty();
    }
}