import java.util.*;

public class GrafoModel {

    // Representação interna de uma aresta ponderada entre dois alunos
    public static class Aresta {
        public final String origem;
        public final String destino;
        public final Set<String> emComum;

        public Aresta(String origem, String destino, Set<String> emComum) {
            this.origem = origem;
            this.destino = destino;
            this.emComum = Collections.unmodifiableSet(emComum);
        }

        public int getPeso() {
            return emComum.size();
        }
    }

    private final Map<String, Set<String>> seguindoTurma = new LinkedHashMap<>();

    public void adicionarOuAtualizarAluno(String aluno, Collection<String> seguidos) {
        if (aluno == null || aluno.trim().isEmpty()) return;
        String nomeLimpo = aluno.trim();

        seguindoTurma.put(nomeLimpo, new LinkedHashSet<>());
        for (String s : seguidos) {
            if (s != null) {
                String seguidoLimpo = s.trim();
                if (!seguidoLimpo.isEmpty() && !seguidoLimpo.equalsIgnoreCase(nomeLimpo)) {
                    seguindoTurma.putIfAbsent(seguidoLimpo, new LinkedHashSet<>());
                    seguindoTurma.get(nomeLimpo).add(seguidoLimpo);
                }
            }
        }
    }

    public void removerAluno(String aluno) {
        seguindoTurma.remove(aluno);
        for (Set<String> lista : seguindoTurma.values()) {
            lista.remove(aluno);
        }
    }

    public void limparTudo() {
        seguindoTurma.clear();
    }

    public List<String> getAlunos() {
        return new ArrayList<>(seguindoTurma.keySet());
    }

    public Set<String> getSeguidosDe(String aluno) {
        return seguindoTurma.getOrDefault(aluno, Collections.emptySet());
    }

    // Calcula todas as conexões baseadas em colegas seguidos em comum
    public List<Aresta> calcularArestasEmComum() {
        List<Aresta> arestas = new ArrayList<>();
        List<String> alunos = getAlunos();

        for (int i = 0; i < alunos.size(); i++) {
            for (int j = i + 1; j < alunos.size(); j++) {
                String a = alunos.get(i);
                String b = alunos.get(j);

                Set<String> comuns = new HashSet<>(getSeguidosDe(a));
                comuns.remove(b);

                Set<String> seguidosB = new HashSet<>(getSeguidosDe(b));
                seguidosB.remove(a);

                comuns.retainAll(seguidosB);

                if (!comuns.isEmpty()) {
                    arestas.add(new Aresta(a, b, comuns));
                }
            }
        }
        return arestas;
    }

    public int getGrau(String aluno) {
        int grau = 0;
        for (Aresta a : calcularArestasEmComum()) {
            if (a.origem.equals(aluno) || a.destino.equals(aluno)) {
                grau++;
            }
        }
        return grau;
    }

    public double calcularDensidade() {
        int n = seguindoTurma.size();
        if (n < 2) return 0.0;
        int e = calcularArestasEmComum().size();
        return (2.0 * e) / (n * (n - 1));
    }
    // Algoritmo Clássico 1: Busca em Largura (BFS) para contar componentes conexos
    public int contarComponentesConexos() {
        Set<String> visitados = new HashSet<>();
        int componentes = 0;

        for (String aluno : getAlunos()) {
            if (!visitados.contains(aluno)) {
                componentes++;
                executarBFS(aluno, visitados);
            }
        }
        return componentes;
    }

    private void executarBFS(String inicio, Set<String> visitados) {
        Queue<String> fila = new LinkedList<>();
        Map<String, Set<String>> adj = construirListaAdjacencia();

        visitados.add(inicio);
        fila.add(inicio);

        while (!fila.isEmpty()) {
            String atual = fila.poll();
            for (String vizinho : adj.getOrDefault(atual, Collections.emptySet())) {
                if (!visitados.contains(vizinho)) {
                    visitados.add(vizinho);
                    fila.add(vizinho);
                }
            }
        }
    }

    private Map<String, Set<String>> construirListaAdjacencia() {
        Map<String, Set<String>> adj = new HashMap<>();
        for (String a : getAlunos()) adj.put(a, new HashSet<>());
        for (Aresta aresta : calcularArestasEmComum()) {
            adj.get(aresta.origem).add(aresta.destino);
            adj.get(aresta.destino).add(aresta.origem);
        }
        return adj;
    }
}