/**
 * Trabalho Parcial 1 - Teoria dos Grafos
 * Disciplina: SUP-CMP.178.0.1-2025/2
 * Professora: Patrícia Kayser Vargas Mangan
 *
 * Aluno: Breno Spagnolo da Rosa
 * Data: 16/09/2025
 */
public class AnalisadorDeGrafo {

    // tipo do grafo
    public static String tipoDoGrafo(int[][] matriz) {
        if (!matrizValida(matriz)) return "Matriz inválida";
        boolean dirigido = ehDirigido(matriz);
        boolean simples  = ehSimples(matriz);

        StringBuilder sb = new StringBuilder();
        sb.append("Tipo: ").append(dirigido ? "Dirigido" : "Não-dirigido").append('\n');
        sb.append("Estrutura: ").append(simples ? "Simples" : "Multigrafo").append('\n');

        if (ehNulo(matriz)) {
            sb.append("Classificação: Nulo");
        } else if (ehCompleto(matriz, dirigido)) {
            sb.append("Classificação: Completo");
        } else if (ehRegular(matriz, dirigido)) {
            sb.append("Classificação: Regular");
        } else {
            sb.append("Classificação: Grafo geral");
        }
        return sb.toString();
    }

    // quantidade e conjunto de arestas
    public static String arestasDoGrafo(int[][] matriz) {
        if (!matrizValida(matriz)) return "Matriz inválida";
        final int n = matriz.length;
        final boolean dirigido = ehDirigido(matriz);

        StringBuilder arestas = new StringBuilder();
        int total = 0;

        if (dirigido) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    int mult = matriz[i][j]; //qt arestas direcionadas
                    for (int k = 0; k < mult; k++) {
                        appendSeparador(arestas, total);
                        arestas.append("(").append(i).append(",").append(j).append(")");
                        total++;
                    }
                }
            }
        } else {
            for (int i = 0; i < n; i++) {
                for (int j = i; j < n; j++) {
                    int mult = matriz[i][j];
                    for (int k = 0; k < mult; k++) {
                        appendSeparador(arestas, total);
                        arestas.append("(").append(i).append(",").append(j).append(")");
                        total++;
                    }
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Quantidade de arestas: ").append(total).append('\n');
        sb.append("Conjunto de arestas: {").append(arestas).append("}");
        return sb.toString();
    }

    //grau do grafo, grau de cada vértice e sequência de graus
    public static String grausDoVertice(int[][] matriz) {
        if (!matrizValida(matriz)) return "Matriz inválida";
        final int n = matriz.length;
        final boolean dirigido = ehDirigido(matriz);

        StringBuilder sb = new StringBuilder();

        if (!dirigido) {
            int[] graus = grausNaoDirigido(matriz);
            int max = 0;
            for (int g : graus) max = Math.max(max, g);

            sb.append("Grau do grafo: ").append(max).append('\n');
            sb.append("Graus dos vértices:\n");
            for (int v = 0; v < n; v++) {
                sb.append("Vértice ").append(v).append(": grau = ").append(graus[v]).append('\n');
            }
            sb.append("Sequência de graus: [").append(joinArray(graus)).append("]");
        } else {
            int[] in = new int[n], out = new int[n], tot = new int[n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    out[i] += matriz[i][j];
                    in[j]  += matriz[i][j];
                }
            }
            int maxTot = 0;
            for (int v = 0; v < n; v++) {
                tot[v] = in[v] + out[v];
                maxTot = Math.max(maxTot, tot[v]);
            }

            sb.append("Grau do grafo (máximo grau total): ").append(maxTot).append('\n');
            sb.append("Grafo dirigido - Graus por vértice:\n");
            for (int v = 0; v < n; v++) {
                sb.append("Vértice ").append(v)
                        .append(": in = ").append(in[v])
                        .append(", out = ").append(out[v])
                        .append(", total = ").append(tot[v]).append('\n');
            }
            sb.append("Sequência de graus totais: [").append(joinArray(tot)).append("]");
        }
        return sb.toString();
    }

    // ordem de exploração (DFS)
    public static String buscaEmProfundidade(int[][] matriz) {
        if (!matrizValida(matriz)) return "Matriz inválida";
        final int n = matriz.length;
        boolean[] visitado = new boolean[n];
        StringBuilder ordem = new StringBuilder();

        for (int start = 0; start < n; start++) {
            if (!visitado[start]) {
                if (ordem.length() > 0) ordem.append(" | ");
                dfs(matriz, start, visitado, ordem);
            }
        }
        return "Busca em Profundidade (DFS):\nOrdem de exploração: " + ordem;
    }

    private static boolean matrizValida(int[][] m) {
        if (m == null || m.length == 0) return false;
        int n = m.length;
        for (int i = 0; i < n; i++) {
            if (m[i] == null || m[i].length != n) return false;
        }
        return true;
    }

    private static boolean ehDirigido(int[][] m) {
        int n = m.length;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (m[i][j] != m[j][i]) return true;
            }
        }
        return false;
    }

    private static boolean ehSimples(int[][] m) {
        int n = m.length;
        for (int i = 0; i < n; i++) {
            if (m[i][i] > 0) return false;    // laços
        }
        for (int i = 0; i < n; i++) {         // multiarestas
            for (int j = 0; j < n; j++) {
                if (m[i][j] > 1) return false;
            }
        }
        return true;
    }

    private static boolean ehNulo(int[][] m) {
        int n = m.length;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                if (m[i][j] > 0) return false;
        return true;
    }

    private static boolean ehCompleto(int[][] m, boolean dirigido) {
        int n = m.length;
        if (dirigido) {
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (i != j && m[i][j] == 0) return false;
            return true;
        } else {
            for (int i = 0; i < n; i++)
                for (int j = i + 1; j < n; j++)
                    if (m[i][j] == 0) return false;
            return true;
        }
    }

    private static boolean ehRegular(int[][] m, boolean dirigido) {
        int n = m.length;
        if (!dirigido) {
            int[] graus = grausNaoDirigido(m);
            for (int i = 1; i < n; i++)
                if (graus[i] != graus[0]) return false;
            return true;
        } else {
            int[] in = new int[n], out = new int[n];
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++) {
                    out[i] += m[i][j];
                    in[j]  += m[i][j];
                }
            for (int i = 1; i < n; i++)
                if (in[i] != in[0] || out[i] != out[0]) return false;
            return true;
        }
    }

    private static int[] grausNaoDirigido(int[][] m) {
        int n = m.length;
        int[] graus = new int[n];
        for (int i = 0; i < n; i++) {
            int g = 0;
            for (int j = 0; j < n; j++) {
                g += (i == j) ? 2 * m[i][j] : m[i][j]; // laço conta 2
            }
            graus[i] = g;
        }
        return graus;
    }

    private static void dfs(int[][] m, int v, boolean[] visitado, StringBuilder ordem) {
        visitado[v] = true;
        if (ordem.length() > 0 && !ordem.toString().endsWith(" | ")) ordem.append(" -> ");
        ordem.append(v);
        for (int w = 0; w < m.length; w++) {
            if (m[v][w] > 0 && !visitado[w]) {
                dfs(m, w, visitado, ordem);
            }
        }
    }

    private static void appendSeparador(StringBuilder sb, int count) {
        if (count > 0) sb.append(", ");
    }

    private static String joinArray(int[] arr) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(arr[i]);
        }
        return sb.toString();
    }
}
