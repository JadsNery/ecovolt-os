package br.unisales.ecovolt_os.datastructures;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import br.unisales.ecovolt_os.model.OrdemServico;

/**
 * Estrutura Hierárquica (Min-Heap Binário) para priorização de Ordens de Serviço
 * com base na dataPrevisao mais próxima (maior urgência de entrega).
 * Complexidade: O(1) para consultar a OS mais urgente; O(log n) para inserir e remover.
 */
public class HeapPrioridadeOS {

    private final List<OrdemServico> heap;

    public HeapPrioridadeOS() {
        this.heap = new ArrayList<>();
    }

    public boolean estaVazio() {
        return heap.isEmpty();
    }

    public int getTamanho() {
        return heap.size();
    }

    /**
     * Consulta a Ordem de Serviço mais urgente (raiz do heap) em O(1).
     */
    public OrdemServico consultarMaisUrgente() {
        return heap.isEmpty() ? null : heap.get(0);
    }

    /**
     * Insere uma nova Ordem de Serviço mantendo a propriedade de Min-Heap em O(log n).
     */
    public void inserir(OrdemServico os) {
        if (os == null) return;
        heap.add(os);
        subir(heap.size() - 1);
    }

    /**
     * Remove e retorna a Ordem de Serviço mais urgente em O(log n).
     */
    public OrdemServico removerMaisUrgente() {
        if (heap.isEmpty()) return null;

        OrdemServico raiz = heap.get(0);
        OrdemServico ultimo = heap.remove(heap.size() - 1);

        if (!heap.isEmpty()) {
            heap.set(0, ultimo);
            descer(0);
        }
        return raiz;
    }

    /**
     * Retorna uma cópia ordenada por prioridade sem destruir o heap original.
     */
    public List<OrdemServico> listarPorPrioridade() {
        HeapPrioridadeOS copia = new HeapPrioridadeOS();
        for (OrdemServico os : this.heap) {
            copia.inserir(os);
        }
        List<OrdemServico> ordenadas = new ArrayList<>();
        while (!copia.estaVazio()) {
            ordenadas.add(copia.removerMaisUrgente());
        }
        return ordenadas;
    }

    private void subir(int indice) {
        while (indice > 0) {
            int pai = (indice - 1) / 2;
            if (compararUrgencia(heap.get(indice), heap.get(pai)) < 0) {
                trocar(indice, pai);
                indice = pai;
            } else {
                break;
            }
        }
    }

    private void descer(int indice) {
        int tamanho = heap.size();
        while (true) {
            int esquerda = 2 * indice + 1;
            int direita = 2 * indice + 2;
            int menor = indice;

            if (esquerda < tamanho && compararUrgencia(heap.get(esquerda), heap.get(menor)) < 0) {
                menor = esquerda;
            }
            if (direita < tamanho && compararUrgencia(heap.get(direita), heap.get(menor)) < 0) {
                menor = direita;
            }
            if (menor != indice) {
                trocar(indice, menor);
                indice = menor;
            } else {
                break;
            }
        }
    }

    /**
     * Compara duas OS pela dataPrevisao (datas mais antigas/próximas têm maior prioridade).
     */
    private int compararUrgencia(OrdemServico a, OrdemServico b) {
        LocalDate dataA = a.getDataPrevisao() != null ? a.getDataPrevisao() : LocalDate.MAX;
        LocalDate dataB = b.getDataPrevisao() != null ? b.getDataPrevisao() : LocalDate.MAX;
        return dataA.compareTo(dataB);
    }

    private void trocar(int i, int j) {
        OrdemServico temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }
}