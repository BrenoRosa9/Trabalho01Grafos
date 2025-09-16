import java.util.Locale;

public class MainGrafoDemo {

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        // Vértices: 0 (topo-esq), 1 (topo-dir), 2 (base-dir), 3 (base-esq)
        // Arestas: (0-1), (1-2)x2, (2-3), (3-0) e laço em 1
        int[][] m = new int[4][4];

        // arestas simples
        m[0][1] = m[1][0] = 1; // 0-1
        m[2][3] = m[3][2] = 1; // 2-3
        m[0][3] = m[3][0] = 1; // 0-3

        // arestas paralelas entre 1 e 2
        m[1][2] = m[2][1] = 2;

        // laço no vértice 1
        m[1][1] = 1;

        System.out.println(AnalisadorDeGrafo.tipoDoGrafo(m));
        System.out.println(AnalisadorDeGrafo.arestasDoGrafo(m));
        System.out.println(AnalisadorDeGrafo.grausDoVertice(m));
        System.out.println(AnalisadorDeGrafo.buscaEmProfundidade(m));
    }
}
