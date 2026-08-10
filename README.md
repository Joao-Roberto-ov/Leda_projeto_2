# Sistema de Matchmaking e Gerenciamento de Sessões — ServidorMultiplayer

Backend lógico de matchmaking para um servidor multiplayer de jogo, desenvolvido para a Atividade da Unidade 2 da disciplina de Estrutura de Dados (2026.1). O projeto integra quatro estruturas de dados clássicas — Lista Encadeada, Pilha, Árvore AVL e Heap Binária — além de uma Tabela Hash construída sobre a própria Lista Encadeada, todas trabalhando juntas dentro da classe `ServidorMultiplayer`.

**Alunos:** João Roberto e Ana Carolina Fonseca
**Repositório original:** [github.com/Joao-Roberto-ov/Leda_projeto_2](https://github.com/Joao-Roberto-ov/Leda_projeto_2)

---

## Visão Geral

O sistema simula três fluxos principais de um servidor de jogo:

| Fluxo | Descrição |
|---|---|
| `registrarJogador()` | Cadastra um novo jogador na Árvore AVL (banco de perfis) |
| `realizarLogin()` | Busca o jogador na AVL, gera um token de sessão, registra a sessão na Tabela Hash e encaminha o jogador para a fila correta (Heap se VIP, Fila comum caso contrário) |
| `alocarProximoJogadorNoMundo()` | Retira o próximo jogador a entrar no mundo, priorizando sempre a Heap (VIPs) antes da Fila comum |

---

## Estruturas de Dados

| Estrutura | Arquivo(s) | Papel no sistema | Complexidade principal |
|---|---|---|---|
| Lista Simplesmente Encadeada | `No.java`, `ListaEncadeada.java` | Bloco de construção genérico (`<T>`) usado pela Pilha e pelo chaining da Tabela Hash | Inserção/remoção no início: O(1) |
| Pilha | `Pilha.java` | Implementada sobre a Lista Encadeada; base exclusiva da Fila | push/pop: O(1) |
| Fila via Duas Pilhas | `FilaMatchmaking.java` | Fila FIFO da fila de espera comum (não-VIP) | entrarNaFila: O(1) · sairDaFila: O(1) amortizado |
| Árvore AVL | `ArvoreAVL.java`, `NoAVL.java` | Cadastro geral de jogadores (`bancoDePerfis`), indexado por `id` | inserir/buscar/remover: O(log n) garantido |
| Heap Binária (Max-Heap) | `MaxHeapPrioridade.java` | Fila de prioridade de entrada VIP (`filaVip`) | inserir/extrairMaximo: O(log n) |
| Tabela Hash com Encadeamento | `TabelaHashSessoes.java`, `EntradaSessao.java` | Mapeia token de sessão → jogador logado (`sessoesAtivas`) | inserir/buscarSessao: O(1) médio |
| Jogador (entidade de domínio) | `Jogador.java` | Objeto (`id`, `nick`, `level`, `isVip`) que trafega por todas as estruturas | — |

Para as justificativas de escolha de cada estrutura (por exemplo, por que AVL e não Hash no cadastro de jogadores, e vice-versa na tabela de sessões), veja a documentação técnica completa em `Documentacao_LEDA_U2.pdf`.

---

## Estrutura de Pastas

```
Leda_projeto_2/
├── src/
│   ├── No.java
│   ├── ListaEncadeada.java
│   ├── Pilha.java
│   ├── FilaMatchmaking.java
│   ├── NoAVL.java
│   ├── ArvoreAVL.java
│   ├── MaxHeapPrioridade.java
│   ├── EntradaSessao.java
│   ├── TabelaHashSessoes.java
│   ├── Jogador.java
│   └── ServidorMultiplayer.java   ← contém o main()
├── Documentacao_LEDA_U2.pdf
└── README.md
```

Todas as classes estão no pacote padrão (sem `package` declarado), então basta compilar todos os arquivos do diretório `src/` juntos.

---

## Como Compilar e Executar

Pré-requisito: JDK instalado (Java 8+).

```bash
# 1. Clonar o repositório
git clone https://github.com/Joao-Roberto-ov/Leda_projeto_2.git
cd Leda_projeto_2/src

# 2. Compilar todas as classes
javac *.java

# 3. Executar a simulação
java ServidorMultiplayer
```

O `main()` já vem com uma simulação pronta: cadastra 4 jogadores (2 VIP, 2 comuns), realiza o login de todos e depois processa a entrada no mundo, mostrando no console a prioridade da Heap sobre a Fila.

### Exemplo de saída (resumida)

```
=== Iniciando Servidor Multiplayer ===
[Servidor] Conta criada com sucesso para: Explorer_NMS
[Servidor] Conta criada com sucesso para: TroveKnight
[Servidor] Conta criada com sucesso para: HumanSurvivor
[Servidor] Conta criada com sucesso para: ProGamer

=== Iniciando Fluxo de Login ===
[Servidor] Login aprovado. Sessao gerada para Explorer_NMS
[Servidor] Explorer_NMS entrou na fila de espera comum.
[Servidor] Login aprovado. Sessao gerada para TroveKnight
[Servidor] TroveKnight possui passe VIP. Entrando na fila prioritária.
...

=== Processando Entrada no Mundo (MatchMaking) ===
[Servidor] Alocando jogador no mapa do mundo: ProGamer      # VIP, maior level primeiro
[Servidor] Alocando jogador no mapa do mundo: TroveKnight    # VIP
[Servidor] Alocando jogador no mapa do mundo: Explorer_NMS   # Fila comum, ordem de chegada
[Servidor] Alocando jogador no mapa do mundo: HumanSurvivor
```

---

## Fluxo de Integração

```
registrarJogador(id, nick, level, isVip)
  → ArvoreAVL.inserir(jogador)

realizarLogin(id)
  → ArvoreAVL.buscar(id)
  → TabelaHashSessoes.inserirSessao(token, jogador)
  → se isVip:  MaxHeapPrioridade.inserir(jogador)
  → senão:     FilaMatchmaking.entrarNaFila(jogador)   [usa Pilha/ListaEncadeada por baixo]

alocarProximoJogadorNoMundo()
  → MaxHeapPrioridade.extrairMaximo() primeiro
  → se vazia:  FilaMatchmaking.sairDaFila()
```

---

## Pontos de Atenção / Limitações Conhecidas

- **`MaxHeapPrioridade`** tem capacidade fixa (`new MaxHeapPrioridade(50)`); ao atingir o limite, novas inserções são silenciosamente descartadas (apenas loga `"Heap cheia!"`).
- **`TabelaHashSessoes`** também tem capacidade fixa (100, definida em `ServidorMultiplayer`), sem *rehash*/redimensionamento dinâmico caso o número de sessões cresça muito além disso.
- **`Pilha`** não expõe um método `peek()`/`topo()` — não é necessário para o sistema atual, mas é uma extensão possível.

---

## Documentação Técnica

A justificativa completa de cada escolha de estrutura, a análise de complexidade assintótica de todas as operações e o diagrama de fluxo estão detalhados em `Documentacao_LEDA_U2.pdf`, na raiz deste repositório.
