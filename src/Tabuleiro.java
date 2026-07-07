import java.util.ArrayList;
import java.util.List;

/**
 * representa o tabuleiro de um jogador
 * controla o posicionamento dos navios e o registro dos ataques recebidos
 */
public class Tabuleiro {

    public static final int TAMANHO = 10;

    // grade[i][j] == 0  -> célula vazia
    // grade[i][j] == id -> célula ocupada pelo navio de identificador "id"
    private final int[][] grade;
    private final boolean[][] atacado;
    private final boolean[][] bloqueada;
    private final List<Navio> navios;

    public Tabuleiro() {
        this.grade = new int[TAMANHO][TAMANHO];
        this.atacado = new boolean[TAMANHO][TAMANHO];
        this.bloqueada = new boolean[TAMANHO][TAMANHO];
        this.navios = new ArrayList<>();
    }

    /**
     * tenta posicionar um navio no tabuleiro.
     *
     * @return true se o navio foi posicionado com sucesso, false caso a posição seja inválida
     */
    public boolean posicionarNavio(Navio navio, int linha, int coluna, boolean horizontal) {
        if (!cabeNoTabuleiro(navio, linha, coluna, horizontal)) {
            return false;
        }
        if (existeSobreposicao(navio, linha, coluna, horizontal)) {
            return false;
        }
        if (existeNavioAdjacente(navio, linha, coluna, horizontal)) {
            return false;
        }

        navio.definirPosicoes(linha, coluna, horizontal);
        int id = navios.size() + 1;
        int[] linhas = navio.getLinhas();
        int[] colunas = navio.getColunas();
        for (int i = 0; i < navio.getTamanho(); i++) {
            grade[linhas[i]][colunas[i]] = id;
        }
        navios.add(navio);
        return true;
    }

    private boolean cabeNoTabuleiro(Navio navio, int linha, int coluna, boolean horizontal) {
        int tamanho = navio.getTamanho();
        if (linha < 0 || coluna < 0) {
            return false;
        }
        if (horizontal) {
            return coluna + tamanho <= TAMANHO && linha < TAMANHO;
        } else {
            return linha + tamanho <= TAMANHO && coluna < TAMANHO;
        }
    }

    private boolean existeSobreposicao(Navio navio, int linha, int coluna, boolean horizontal) {
        int tamanho = navio.getTamanho();
        for (int i = 0; i < tamanho; i++) {
            int l = horizontal ? linha : linha + i;
            int c = horizontal ? coluna + i : coluna;
            if (grade[l][c] != 0) {
                return true;
            }
        }
        return false;
    }

    /** verifica se há algum navio a menos de 1 célula de distância da posição pretendida */
    private boolean existeNavioAdjacente(Navio navio, int linha, int coluna, boolean horizontal) {
        int tamanho = navio.getTamanho();
        for (int i = 0; i < tamanho; i++) {
            int l = horizontal ? linha : linha + i;
            int c = horizontal ? coluna + i : coluna;
            for (int dl = -1; dl <= 1; dl++) {
                for (int dc = -1; dc <= 1; dc++) {
                    int nl = l + dl;
                    int nc = c + dc;
                    if (dentroDoTabuleiro(nl, nc) && grade[nl][nc] != 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** marca como bloqueadas (sem possibilidade de navio) as células vazias ao redor de um navio afundado. */
    private void bloquearAreaAoRedor(Navio navio) {
        int[] linhas = navio.getLinhas();
        int[] colunas = navio.getColunas();
        for (int i = 0; i < navio.getTamanho(); i++) {
            for (int dl = -1; dl <= 1; dl++) {
                for (int dc = -1; dc <= 1; dc++) {
                    int nl = linhas[i] + dl;
                    int nc = colunas[i] + dc;
                    if (dentroDoTabuleiro(nl, nc) && grade[nl][nc] == 0) {
                        bloqueada[nl][nc] = true;
                        atacado[nl][nc] = true;
                    }
                }
            }
        }
    }

    private boolean dentroDoTabuleiro(int linha, int coluna) {
        return linha >= 0 && linha < TAMANHO && coluna >= 0 && coluna < TAMANHO;
    }

    /** recebe um ataque na posição indicada e retorna o resultado do disparo */
    public ResultadoTiro atacar(int linha, int coluna) {
        if (bloqueada[linha][coluna]) {
            return ResultadoTiro.BLOQUEADO;
        }
        if (atacado[linha][coluna]) {
            return ResultadoTiro.JA_ATACADO;
        }
        atacado[linha][coluna] = true;

        int idNavio = grade[linha][coluna];
        if (idNavio == 0) {
            return ResultadoTiro.AGUA;
        }

        Navio navio = navios.get(idNavio - 1);
        navio.registrarAcerto();
        if (navio.estaAfundado()) {
            bloquearAreaAoRedor(navio);
            return ResultadoTiro.AFUNDOU;
        }
        return ResultadoTiro.ACERTO;
    }

    /** verifica se a célula já recebeu um ataque (inclui células bloqueadas) */
    public boolean foiAtacado(int linha, int coluna) {
        return atacado[linha][coluna];
    }

    /** verifica se a célula está bloqueada por estar ao redor de um navio afundado */
    public boolean estaBloqueada(int linha, int coluna) {
        return bloqueada[linha][coluna];
    }

    /** verifica se existe um navio posicionado na célula informada. */
    public boolean possuiNavio(int linha, int coluna) {
        return grade[linha][coluna] != 0;
    }

    /** retorna o navio posicionado na célula informada, ou null caso não exista */
    public Navio getNavioNaPosicao(int linha, int coluna) {
        int id = grade[linha][coluna];
        return id == 0 ? null : navios.get(id - 1);
    }

    /** verifica se todos os navios da frota foram afundados */
    public boolean todosNaviosAfundados() {
        if (navios.isEmpty()) {
            return false;
        }
        for (Navio navio : navios) {
            if (!navio.estaAfundado()) {
                return false;
            }
        }
        return true;
    }

    public int getQuantidadeNaviosPosicionados() {
        return navios.size();
    }

    public List<Navio> getNavios() {
        return navios;
    }
}