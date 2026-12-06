import java.util.*;

/**
 * Classe Modelo (GrafoModel) responsável pela representação matemática e computacional
 * da rede social da turma. Implementa um grafo simples, não-direcionado e ponderado,
 * onde os vértices são alunos e as arestas representam colegas seguidos em comum.
 */
public class GrafoModel {

    /**
     * Classe interna imutável que representa uma aresta ponderada e não-direcionada
     * conectando dois vértices (alunos) da rede.
     */
    public static class Aresta {
        public final String origem;         // Primeiro vértice da conexão
        public final String destino;        // Segundo vértice da conexão
        public final Set<String> emComum;   // Conjunto de colegas seguidos em comum por ambos

        public Aresta(String origem, String destino, Set<String> emComum) {
            this.origem = origem;
            this.destino = destino;
            // Garante que o conjunto não seja modificado externamente após a criação da aresta
            this.emComum = Collections.unmodifiableSet(emComum);
        }

        /**
         * Retorna o peso w(origem, destino) da aresta, definido pela cardinalidade
         * (quantidade) da interseção de colegas seguidos em comum.
         */
        public int getPeso() {
            return emComum.size();
        }
    }

    /**
     * Estrutura principal de armazenamento: mapeia cada aluno (chave) ao conjunto
     * de colegas da própria turma que ele segue no Instagram (valor).
     * Utiliza LinkedHashMap para preservar a ordem de inserção dos vértices.
     */
    private final Map<String, Set<String>> seguindoTurma = new LinkedHashMap<>();

    /**
     * Cadastra um novo vértice (aluno) ou atualiza sua lista de seguidos na rede.
     * Também garante que todos os colegas mencionados existam como vértices no grafo.
     *
     * @param aluno    Nome ou identificador do aluno.
     * @param seguidos Coleção com os nomes dos colegas seguidos por este aluno.
     */
    public void adicionarOuAtualizarAluno(String aluno, Collection<String> seguidos) {
        if (aluno == null || aluno.trim().isEmpty()) return;
        String nomeLimpo = aluno.trim();

        // Inicializa ou reinicia o conjunto de seguidos do aluno (evita duplicatas)
        seguindoTurma.put(nomeLimpo, new LinkedHashSet<>());

        for (String s : seguidos) {
            if (s != null) {
                String seguidoLimpo = s.trim();
                // Impede strings vazias e auto-arestas/laços (aluno seguir a si mesmo)
                if (!seguidoLimpo.isEmpty() && !seguidoLimpo.equalsIgnoreCase(nomeLimpo)) {
                    // Garante que o colega seguido também exista como vértice no mapa
                    seguindoTurma.putIfAbsent(seguidoLimpo, new LinkedHashSet<>());
                    seguindoTurma.get(nomeLimpo).add(seguidoLimpo);
                }
            }
        }
    }

    /**
     * Remove um vértice (aluno) do grafo e elimina todas as referências a ele
     * nas listas de seguidos dos demais integrantes.
     */
    public void removerAluno(String aluno) {
        seguindoTurma.remove(aluno);
        for (Set<String> lista : seguindoTurma.values()) {
            lista.remove(aluno);
        }
    }

    /**
     * Remove todos os vértices e relações cadastradas no modelo.
     */
    public void limparTudo() {
        seguindoTurma.clear();
    }

    /**
     * Retorna a lista completa de vértices V cadastrados no grafo.
     */
    public List<String> getAlunos() {
        return new ArrayList<>(seguindoTurma.keySet());
    }

    /**
     * Retorna o conjunto de colegas seguidos por um aluno específico.
     */
    public Set<String> getSeguidosDe(String aluno) {
        return seguindoTurma.getOrDefault(aluno, Collections.emptySet());
    }

    /**
     * Constrói o conjunto de arestas E do grafo não-direcionado e ponderado.
     * Compara todos os pares distintos (u, v) de alunos e calcula a interseção
     * matemática de seus conjuntos de seguidos: (S(u) \ {v}) ∩ (S(v) \ {u}).
     *
     * Complexidade temporal: O(|V|³) no pior caso devido aos pares e interseções.
     *
     * @return Lista de arestas ponderadas onde existe pelo menos 1 seguido em comum.
     */
    public List<Aresta> calcularArestasEmComum() {
        List<Aresta> arestas = new ArrayList<>();
        List<String> alunos = getAlunos();

        // Laço duplo triangular: evita comparar um vértice consigo mesmo
        // e evita duplicar arestas não-direcionadas (ex: (A,B) e (B,A))
        for (int i = 0; i < alunos.size(); i++) {
            for (int j = i + 1; j < alunos.size(); j++) {
                String a = alunos.get(i);
                String b = alunos.get(j);

                // Copia os seguidos de A e remove B (foco apenas em terceiros em comum)
                Set<String> comuns = new HashSet<>(getSeguidosDe(a));
                comuns.remove(b);

                // Copia os seguidos de B e remove A
                Set<String> seguidosB = new HashSet<>(getSeguidosDe(b));
                seguidosB.remove(a);

                // Operação de interseção de conjuntos: mantém apenas elementos presentes em ambos
                comuns.retainAll(seguidosB);

                // Cria a aresta ponderada apenas se houver interseção não vazia (peso >= 1)
                if (!comuns.isEmpty()) {
                    arestas.add(new Aresta(a, b, comuns));
                }
            }
        }
        return arestas;
    }

    /**
     * Calcula o grau d(v) de um vértice no grafo não-direcionado, ou seja,
     * o número de arestas incidentes ao aluno (quantidade de colegas conectados a ele).
     */
    public int getGrau(String aluno) {
        int grau = 0;
        for (Aresta a : calcularArestasEmComum()) {
            if (a.origem.equals(aluno) || a.destino.equals(aluno)) {
                grau++;
            }
        }
        return grau;
    }

    /**
     * Calcula a densidade D do grafo simples não-direcionado pela fórmula:
     * D = (2 * |E|) / (|V| * (|V| - 1)), variando entre 0.0 (grafo nulo) e 1.0 (grafo completo).
     */
    public double calcularDensidade() {
        int n = seguindoTurma.size();
        if (n < 2) return 0.0; // Grafo com menos de 2 vértices não possui arestas possíveis
        int e = calcularArestasEmComum().size();
        return (2.0 * e) / (n * (n - 1));
    }

    /**
     * Algoritmo Clássico: Busca em Largura (BFS - Breadth-First Search) aplicada
     * para determinar a conectividade da rede e contar quantos componentes conexos
     * (subgrupos isolados) existem no grafo.
     *
     * @return Número total de componentes conexos (1 indica que o grafo é conexo).
     */
    public int contarComponentesConexos() {
        Set<String> visitados = new HashSet<>();
        int componentes = 0;

        // Percorre todos os vértices; cada vértice ainda não visitado inicia um novo componente
        for (String aluno : getAlunos()) {
            if (!visitados.contains(aluno)) {
                componentes++;
                executarBFS(aluno, visitados);
            }
        }
        return componentes;
    }

    /**
     * Executa o percurso em largura (BFS) a partir de um vértice inicial utilizando
     * uma fila FIFO (Queue), marcando todos os vértices alcançáveis como visitados.
     *
     * Complexidade temporal: O(|V| + |E|).
     */
    private void executarBFS(String inicio, Set<String> visitados) {
        Queue<String> fila = new LinkedList<>();
        Map<String, Set<String>> adj = construirListaAdjacencia();

        visitados.add(inicio);
        fila.add(inicio);

        while (!fila.isEmpty()) {
            String atual = fila.poll();
            // Explora todos os vizinhos adjacentes ao vértice atual
            for (String vizinho : adj.getOrDefault(atual, Collections.emptySet())) {
                if (!visitados.contains(vizinho)) {
                    visitados.add(vizinho);
                    fila.add(vizinho);
                }
            }
        }
    }

    /**
     * Converte a lista de arestas ponderadas em uma Lista de Adjacência simétrica
     * (Map<Vértice, Conjunto de Vizinhos>) para facilitar a navegação dos algoritmos de busca.
     */
    private Map<String, Set<String>> construirListaAdjacencia() {
        Map<String, Set<String>> adj = new HashMap<>();
        for (String a : getAlunos()) {
            adj.put(a, new HashSet<>());
        }
        // Como o grafo é não-direcionado, adiciona a adjacência nos dois sentidos
        for (Aresta aresta : calcularArestasEmComum()) {
            adj.get(aresta.origem).add(aresta.destino);
            adj.get(aresta.destino).add(aresta.origem);
        }
        return adj;
    }
}