import java.util.Scanner;
import java.util.UUID;

public class ServidorMultiplayer {
    private ArvoreAVL bancoDePerfis;
    private TabelaHashSessoes sessoesAtivas;
    private FilaMatchmaking<Jogador> filaComum;
    private MaxHeapPrioridade filaVip;

    public ServidorMultiplayer() {
        this.bancoDePerfis = new ArvoreAVL();
        this.sessoesAtivas = new TabelaHashSessoes(100);
        this.filaComum = new FilaMatchmaking<>();
        this.filaVip = new MaxHeapPrioridade(50);
    }

    private static void pausarConsole() {
        try {
            Thread.sleep(800);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void registrarJogador(String id, String nick, int level, boolean isVip) {
        System.out.println("\n--- [SISTEMA] Iniciando Cadastro ---");
        Jogador novoJogador = new Jogador(id, nick, level, isVip);
        bancoDePerfis.inserir(novoJogador);
        System.out.println("-> Conta criada com sucesso para: " + nick + "\n");
        pausarConsole();
    }

    public String realizarLogin(String id) {
        System.out.println("\n--- [SISTEMA] Iniciando Login ---");
        Jogador jogador = bancoDePerfis.buscar(id);

        if (jogador == null) {
            System.out.println("-> Erro: Jogador com ID " + id + " nao encontrado no banco.\n");
            pausarConsole();
            return null;
        }

        String tokenSessao = UUID.randomUUID().toString();
        sessoesAtivas.inserirSessao(tokenSessao, jogador);

        if (jogador.isVip()) {
            filaVip.inserir(jogador);
            System.out.println("-> " + jogador.getNick() + " (VIP) direcionado para a Fila de Prioridade.");
        } else {
            filaComum.entrarNaFila(jogador);
            System.out.println("-> " + jogador.getNick() + " direcionado para a Fila Comum.");
        }

        System.out.println("-> Fim do processo de login.\n");
        pausarConsole();
        return tokenSessao;
    }

    public Jogador alocarProximoJogadorNoMundo() {
        System.out.println("\n--- [SISTEMA] iniciando matchmaking ---");
        Jogador proximo = filaVip.extrairMaximo();

        if (proximo == null && !filaComum.isVazia()) {
            proximo = filaComum.sairDaFila();
        }

        if (proximo != null) {
            System.out.println("-> SUCESSO: Alocando jogador no mapa do mundo: " + proximo.getNick() + "\n");
        } else {
            System.out.println("-> AVISO: Nenhuma fila possui jogadores aguardando no momento.\n");
        }

        pausarConsole();
        return proximo;
    }

    private static int lerInteiro(Scanner scanner, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("-> [ERRO] Entrada invalida. Por favor, digite apenas numeros inteiros.");
            }
        }
    }

    private static String lerStringNaoVazia(Scanner scanner, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim();
            if (!entrada.isEmpty()) {
                return entrada;
            }
            System.out.println("-> [ERRO] O campo nao pode ficar em branco. Digite um valor valido.");
        }
    }

    private static boolean lerBooleano(Scanner scanner, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim().toLowerCase();
            if (entrada.equals("true") || entrada.equals("t") || entrada.equals("sim") || entrada.equals("s")) {
                return true;
            } else if (entrada.equals("false") || entrada.equals("f") || entrada.equals("nao") || entrada.equals("n")) {
                return false;
            }
            System.out.println("-> [ERRO] Entrada invalida. Digite 'true' ou 'false' (ou sim/nao).");
        }
    }

    // ========================================================================
    // MAIN COM MENU INTERATIVO BLINDADO
    // ========================================================================
    public static void main(String[] args) {
        ServidorMultiplayer server = new ServidorMultiplayer();
        Scanner scanner = new Scanner(System.in);
        int opcao = 0;

        // Cadastro inicial silencioso apenas para ter dados no banco na hora de testar
        server.bancoDePerfis.inserir(new Jogador("UID001", "Explorer_NMS", 45, false));
        server.bancoDePerfis.inserir(new Jogador("UID002", "TroveKnight", 80, true));
        server.bancoDePerfis.inserir(new Jogador("UID003", "HumanSurvivor", 12, false));

        System.out.println("===========================================");
        System.out.println("   bem-vindo ao servidor");
        System.out.println("===========================================");
        System.out.println("Banco de dados iniciado com 3 contas pre-cadastradas.");

        while (opcao != 5) {
            System.out.println("\n===========================================");
            System.out.println("                  MENU");
            System.out.println("===========================================");
            System.out.println("1. Registrar Nova Conta (Testar AVL)");
            System.out.println("2. Fazer Login (Testar Hash e Insercao nas Filas)");
            System.out.println("3. Alocar Jogador no Mundo (Testar Extracao das Filas)");
            System.out.println("4. Preencher Fila Automaticamente (Simular transito)");
            System.out.println("5. Encerrar Servidor");


            opcao = lerInteiro(scanner, "Escolha uma opcao: ");

            switch (opcao) {
                case 1:
                    String id = lerStringNaoVazia(scanner, "Digite o ID: ");
                    String nick = lerStringNaoVazia(scanner, "Digite o Nickname: ");
                    int level = lerInteiro(scanner, "Digite o Level: ");
                    boolean vip = lerBooleano(scanner, "E VIP? (true/false ou sim/nao): ");
                    server.registrarJogador(id, nick, level, vip);
                    break;
                case 2:
                    String loginId = lerStringNaoVazia(scanner, "Digite o ID do jogador para logar (Ex: UID001): ");
                    server.realizarLogin(loginId);
                    break;
                case 3:
                    server.alocarProximoJogadorNoMundo();
                    break;
                case 4:
                    System.out.println("\n[Simulando picos de login...]");
                    server.realizarLogin("UID001");
                    server.realizarLogin("UID002");
                    server.realizarLogin("UID003");
                    break;
                case 5:
                    System.out.println("Encerrando o servidor...");
                    break;
                default:
                    System.out.println("-> [ERRO] Opcao invalida. Digite um numero de 1 a 5.");
            }
        }
        scanner.close();
    }
}