package br.unisales.ecovolt_os.datastructures;

import java.util.LinkedList;
import br.unisales.ecovolt_os.model.Peca;

/**
 * Estrutura de Dispersão (Tabela Hash com Encadeamento Separado) para indexação
 * e consulta rápida de peças do estoque pelo nome/código.
 * Complexidade média: O(1) para inserção, busca e remoção.
 * Pior caso (colisões múltiplas): O(n).
 */
public class TabelaHashPecas {

    private static class Entrada {
        String chave;
        Peca valor;

        Entrada(String chave, Peca valor) {
            this.chave = chave;
            this.valor = valor;
        }
    }

    private final LinkedList<Entrada>[] tabela;
    private final int capacidade;
    private int tamanho;

    @SuppressWarnings("unchecked")
    public TabelaHashPecas(int capacidade) {
        this.capacidade = capacidade;
        this.tabela = new LinkedList[capacidade];
        this.tamanho = 0;
        for (int i = 0; i < capacidade; i++) {
            tabela[i] = new LinkedList<>();
        }
    }

    /**
     * Função de dispersão (Hash) normalizada para evitar índices negativos.
     */
    private int calcularIndice(String chave) {
        String chaveNormalizada = chave.trim().toLowerCase();
        return Math.abs(chaveNormalizada.hashCode()) % capacidade;
    }

    /**
     * Insere ou atualiza uma peça na Tabela Hash em tempo médio O(1).
     */
    public void inserir(Peca peca) {
        if (peca == null || peca.getNome() == null) return;

        String chave = peca.getNome().trim().toLowerCase();
        int indice = calcularIndice(chave);
        LinkedList<Entrada> balde = tabela[indice];

        for (Entrada entrada : balde) {
            if (entrada.chave.equals(chave)) {
                entrada.valor = peca; // Atualiza referência existente
                return;
            }
        }

        balde.add(new Entrada(chave, peca));
        tamanho++;
    }

    /**
     * Busca uma peça pelo nome em tempo médio O(1).
     */
    public Peca buscarPorNome(String nome) {
        if (nome == null) return null;

        String chave = nome.trim().toLowerCase();
        int indice = calcularIndice(chave);
        LinkedList<Entrada> balde = tabela[indice];

        for (Entrada entrada : balde) {
            if (entrada.chave.equals(chave)) {
                return entrada.valor;
            }
        }
        return null;
    }

    /**
     * Remove uma peça da tabela hash pelo nome em tempo médio O(1).
     */
    public boolean remover(String nome) {
        if (nome == null) return false;

        String chave = nome.trim().toLowerCase();
        int indice = calcularIndice(chave);
        LinkedList<Entrada> balde = tabela[indice];

        for (Entrada entrada : balde) {
            if (entrada.chave.equals(chave)) {
                balde.remove(entrada);
                tamanho--;
                return true;
            }
        }
        return false;
    }

    public int getTamanho() {
        return tamanho;
    }
}