import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ServidorMultiplayerTest {

    private ServidorMultiplayer servidor;

    @BeforeEach
    public void setUp() {
        // Inicializa um servidor novo antes de cada teste
        servidor = new ServidorMultiplayer();
    }

    @Test
    public void testFilaMatchmaking() {
        FilaMatchmaking<Jogador> fila = new FilaMatchmaking<>();
        assertTrue(fila.isVazia());

        Jogador j1 = new Jogador("UID1", "TroveKnight", 50, false);
        Jogador j2 = new Jogador("UID2", "Survivor_OH", 30, false);

        fila.entrarNaFila(j1);
        fila.entrarNaFila(j2);

        assertFalse(fila.isVazia());

        // Verifica o FIFO (O primeiro a entrar deve ser o primeiro a sair)
        assertEquals(j1, fila.sairDaFila(), "O primeiro jogador a sair deve ser o TroveKnight.");
        assertEquals(j2, fila.sairDaFila(), "O segundo jogador a sair deve ser o Survivor_OH.");
        assertNull(fila.sairDaFila(), "A fila deve estar vazia e retornar null.");
    }

    @Test
    public void testTabelaHashSessoes() {
        TabelaHashSessoes hash = new TabelaHashSessoes(10);
        Jogador j1 = new Jogador("UID1", "ProGamer", 99, true);

        String token = "TOKEN_SECRETO_123";
        hash.inserirSessao(token, j1);

        // Testa a busca bem-sucedida
        Jogador encontrado = hash.buscarSessao(token);
        assertNotNull(encontrado);
        assertEquals("ProGamer", encontrado.getNick());

        // Testa busca de um token inexistente
        assertNull(hash.buscarSessao("TOKEN_FALSO_404"), "Deve retornar null para sessões inexistentes.");
    }

    @Test
    public void testMaxHeapPrioridade() {
        MaxHeapPrioridade heap = new MaxHeapPrioridade(10);

        Jogador jComumLevelBaixo = new Jogador("UID1", "Novato", 10, false);
        Jogador jComumLevelAlto = new Jogador("UID2", "Veterano", 80, false);
        Jogador jVipLevelBaixo = new Jogador("UID3", "VipIniciante", 5, true);
        Jogador jVipLevelAlto = new Jogador("UID4", "VipMestre", 90, true);

        heap.inserir(jComumLevelBaixo);
        heap.inserir(jComumLevelAlto);
        heap.inserir(jVipLevelBaixo);
        heap.inserir(jVipLevelAlto);

        // VIP > Level.
        // 1º a sair: VipMestre (VIP, level 90)
        assertEquals(jVipLevelAlto, heap.extrairMaximo());

        // 2º a sair: VipIniciante (VIP, level 5)
        assertEquals(jVipLevelBaixo, heap.extrairMaximo());

        // 3º a sair: Veterano (Não-VIP, level 80)
        assertEquals(jComumLevelAlto, heap.extrairMaximo());

        // 4º a sair: Novato (Não-VIP, level 10)
        assertEquals(jComumLevelBaixo, heap.extrairMaximo());
    }

    @Test
    public void testArvoreAVL() {
        ArvoreAVL avl = new ArvoreAVL();

        Jogador j1 = new Jogador("100", "NoMansSky_Fan", 40, false);
        Jogador j2 = new Jogador("050", "PlayerDois", 20, false);
        Jogador j3 = new Jogador("150", "PlayerTres", 60, false);

        avl.inserir(j1);
        avl.inserir(j2);
        avl.inserir(j3);

        // Testa a busca em O(log n)
        assertNotNull(avl.buscar("100"));
        assertEquals("NoMansSky_Fan", avl.buscar("100").getNick());
        assertNull(avl.buscar("999"), "ID inexistente deve retornar null.");

        // Testa a remoção
        avl.remover("100");
        assertNull(avl.buscar("100"), "O jogador deve ter sido removido da árvore.");
    }

    @Test
    public void testIntegracaoServidor() {
        // Registro no Banco (AVL)
        servidor.registrarJogador("ID_01", "Comum1", 10, false);
        servidor.registrarJogador("ID_02", "Vip1", 20, true);

        // Login (Hash e Filas)
        String tokenComum = servidor.realizarLogin("ID_01");
        String tokenVip = servidor.realizarLogin("ID_02");

        assertNotNull(tokenComum, "O token de sessão não pode ser nulo.");
        assertNotNull(tokenVip, "O token de sessão não pode ser nulo.");

        // Matchmaking (Extração via Heap/Fila Dupla)
        Jogador primeiroAlocado = servidor.alocarProximoJogadorNoMundo();

        // O VIP1 furs a fila por ser VIP (vai para a Heap)
        assertNotNull(primeiroAlocado);
        assertEquals("Vip1", primeiroAlocado.getNick());

        Jogador segundoAlocado = servidor.alocarProximoJogadorNoMundo();
        assertEquals("Comum1", segundoAlocado.getNick());
    }
}