public class FilaAtendimentoCircular {
    // Atributos da Fila (declarados no corpo da classe, fora de métodos)
    private String[] filaBicicletas;
    private int inicio;
    private int fim;
    private int capacidade;
    private int totalElementos;

    // Construtor da classe (Atividade_1)
    public FilaAtendimentoCircular(int tamanhoMaximo) {
        capacidade = tamanhoMaximo;
        filaBicicletas = new String[capacidade];
        inicio = 0;
        fim = 0;
        totalElementos = 0;
    }

    // Verifica se a fila está vazia
    public boolean estaVazia() {
        return totalElementos == 0;
    }

    // Verifica se a fila está cheia
    public boolean estaCheia() {
        return totalElementos == capacidade;
    }

    // Adiciona uma bicicleta no final da fila
    public void enfileirar(String bicicleta) {
        if (estaCheia()) {
            System.out.println("Erro: A fila de espera da oficina está cheia!");
        } else {
            filaBicicletas[fim] = bicicleta;
            fim = (fim + 1) % capacidade; 
            totalElementos++;
            System.out.println(">> " + bicicleta + " entrou na fila de espera.");
        }
    }

    // Remove a bicicleta do início da fila para atendimento
    public String desenfileirar() {
        if (estaVazia()) {
            System.out.println("Erro: Nenhuma bicicleta na fila de espera.");
            return null;
        } else {
            String bicicletaAtendida = filaBicicletas[inicio];
            inicio = (inicio + 1) % capacidade;
            totalElementos--;
            System.out.println("<< " + bicicletaAtendida + " foi liberada após o conserto.");
            return bicicletaAtendida;
        }
    }

    // Método principal para testes (ponto de entrada do programa)
    public static void main(String[] args) {
        // Criando a fila da oficina com capacidade para 3 bicicletas usando o nome correto da classe
        FilaAtendimentoCircular oficina = new FilaAtendimentoCircular(3);

        System.out.println("--- CHEGADA DE BICICLETAS ---");
        oficina.enfileirar("Bicicleta Caloi (Revisão Geral)");
        oficina.enfileirar("Bicicleta Monark (Troca de Pneu)");
        oficina.enfileirar("Bicicleta Specialized (Ajuste de Marcha)");

        // Tentando adicionar com a fila cheia
        System.out.println("\n--- TENTANDO ADICIONAR COM FILA CHEIA ---");
        oficina.enfileirar("Bicicleta Trek (Reparo no Freio)");

        System.out.println("\n--- ATENDIMENTO NA OFICINA ---");
        oficina.desenfileirar();

        System.out.println("\n--- NOVA ENTRADA APÓS LIBERAÇÃO ---");
        oficina.enfileirar("Bicicleta Trek (Reparo no Freio)");
    }
}