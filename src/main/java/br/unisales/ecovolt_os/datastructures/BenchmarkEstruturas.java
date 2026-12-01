package br.unisales.ecovolt_os.datastructures;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.TreeMap;

import br.unisales.ecovolt_os.model.OrdemServico;
import br.unisales.ecovolt_os.model.Peca;

/**
 * Classe de Avaliação Empírica de Desempenho (Entrega 4).
 * Compara o custo computacional (tempo de execução) de operações de inserção,
 * busca e priorização sobre entradas de tamanhos crescentes (N = 100 a 100.000).
 */
public class BenchmarkEstruturas {

    private static final int[] TAMANHOS_ENTRADA = {100, 1_000, 10_000, 50_000, 100_000};

    public static void main(String[] args) {
        System.out.println("====================================================================================");
        System.out.println("  ECOVOLT OS - BENCHMARK DE ESTRUTURAS DE DADOS (ENTREGA 4)");
        System.out.println("====================================================================================\n");

        executarBenchmarkBuscaPecas();
        System.out.println();
        executarBenchmarkPriorizacaoOS();
    }

    /**
     * Compara busca por chave (nome da peça) em:
     * 1. Estrutura Linear: LinkedList / ArrayList -> O(n)
     * 2. Estrutura Hierárquica Balanceada: TreeMap (Árvore Rubro-Negra) -> O(log n)
     * 3. Estrutura de Dispersão: TabelaHashPecas (implementação própria) -> O(1) médio
     */
    private static void executarBenchmarkBuscaPecas() {
        System.out.println("--- 1. COMPARATIVO DE BUSCA NO CATÁLOGO DE PEÇAS (1.000 buscas aleatórias) ---");
        System.out.printf("%-12s | %-18s | %-18s | %-18s%n",
                "N (Peças)", "Lista Linear O(n)", "Árvore RB O(log n)", "Tabela Hash O(1)");
        System.out.println("------------------------------------------------------------------------------------");

        Random random = new Random(42);
        int quantidadeBuscas = 1_000;

        for (int n : TAMANHOS_ENTRADA) {
            List<Peca> listaLinear = new LinkedList<>();
            TreeMap<String, Peca> arvoreBalanceada = new TreeMap<>();
            // Capacidade ajustada para manter fator de carga controlado (~0.75)
            TabelaHashPecas tabelaHash = new TabelaHashPecas(Math.max(101, (int) (n * 1.3)));

            // Popula as estruturas
            for (int i = 0; i < n; i++) {
                Peca p = new Peca();
                p.setId((long) i);
                p.setNome("Peca_Eletrica_" + i);
                p.setPrecoUnitario(BigDecimal.valueOf(50.0 + (i % 200)));
                p.setQuantidadeEstoque(10);

                listaLinear.add(p);
                arvoreBalanceada.put(p.getNome().toLowerCase(), p);
                tabelaHash.inserir(p);
            }

            // Gera chaves alvo aleatórias (incluindo piores casos no final da lista)
            String[] chavesBusca = new String[quantidadeBuscas];
            for (int i = 0; i < quantidadeBuscas; i++) {
                int alvo = (i % 2 == 0) ? (n - 1 - (i % Math.min(n, 50))) : random.nextInt(n);
                chavesBusca[i] = "Peca_Eletrica_" + alvo;
            }

            // Medição 1: Busca Sequencial na Lista Linear O(n)
            long inicioLinear = System.nanoTime();
            for (String chave : chavesBusca) {
                for (Peca p : listaLinear) {
                    if (p.getNome().equalsIgnoreCase(chave)) {
                        break;
                    }
                }
            }
            double tempoLinearMs = (System.nanoTime() - inicioLinear) / 1_000_000.0;

            // Medição 2: Busca na Árvore Rubro-Negra (TreeMap) O(log n)
            long inicioArvore = System.nanoTime();
            for (String chave : chavesBusca) {
                arvoreBalanceada.get(chave.toLowerCase());
            }
            double tempoArvoreMs = (System.nanoTime() - inicioArvore) / 1_000_000.0;

            // Medição 3: Busca na TabelaHashPecas O(1)
            long inicioHash = System.nanoTime();
            for (String chave : chavesBusca) {
                tabelaHash.buscarPorNome(chave);
            }
            double tempoHashMs = (System.nanoTime() - inicioHash) / 1_000_000.0;

            System.out.printf("%-12d | %14.3f ms | %14.3f ms | %14.3f ms%n",
                    n, tempoLinearMs, tempoArvoreMs, tempoHashMs);
        }
    }

    /**
     * Compara a extração ordenada por urgência (dataPrevisao) de Ordens de Serviço:
     * 1. Lista Não Ordenada (busca linear pelo menor prazo a cada retirada) -> O(n²)
     * 2. Min-Heap Binário (HeapPrioridadeOS) -> O(n log n)
     */
    private static void executarBenchmarkPriorizacaoOS() {
        System.out.println("--- 2. TRIAGEM E EXTRAÇÃO DE ORDENS DE SERVIÇO POR URGÊNCIA ---");
        System.out.printf("%-12s | %-22s | %-22s%n",
                "N (Ordens)", "Lista Linear O(n²)", "Min-Heap Binário O(n log n)");
        System.out.println("------------------------------------------------------------------------------------");

        Random random = new Random(42);
        LocalDate hoje = LocalDate.now();

        for (int n : TAMANHOS_ENTRADA) {
            List<OrdemServico> dadosBase = new ArrayList<>(n);
            for (int i = 0; i < n; i++) {
                OrdemServico os = new OrdemServico();
                os.setId((long) i);
                os.setDataPrevisao(hoje.plusDays(random.nextInt(60)));
                dadosBase.add(os);
            }

            // Medição 1: Lista Linear (encontrar e remover a OS mais urgente repetidamente)
            List<OrdemServico> lista = new ArrayList<>(dadosBase);
            long inicioLista = System.nanoTime();
            while (!lista.isEmpty()) {
                int idxMaisUrgente = 0;
                for (int i = 1; i < lista.size(); i++) {
                    if (lista.get(i).getDataPrevisao().isBefore(lista.get(idxMaisUrgente).getDataPrevisao())) {
                        idxMaisUrgente = i;
                    }
                }
                lista.remove(idxMaisUrgente);
            }
            double tempoListaMs = (System.nanoTime() - inicioLista) / 1_000_000.0;

            // Medição 2: Min-Heap Binário (inserção + extração completa)
            HeapPrioridadeOS heap = new HeapPrioridadeOS();
            long inicioHeap = System.nanoTime();
            for (OrdemServico os : dadosBase) {
                heap.inserir(os);
            }
            while (!heap.estaVazio()) {
                heap.removerMaisUrgente();
            }
            double tempoHeapMs = (System.nanoTime() - inicioHeap) / 1_000_000.0;

            System.out.printf("%-12d | %18.3f ms | %18.3f ms%n",
                    n, tempoListaMs, tempoHeapMs);
        }
    }
}