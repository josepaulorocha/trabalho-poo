/**
 * representa um navio no jogo de Batalha Naval
 * armazena nome, tamanho, posições ocupadas, orientação e estado de dano
 */
public class Navio {

    private final String nome;
    private final int tamanho;
    private final int[] linhas;
    private final int[] colunas;
    private int acertos;
    private boolean posicionado;
    private boolean horizontal;

    public Navio(String nome, int tamanho) {
        this.nome = nome;
        this.tamanho = tamanho;
        this.linhas = new int[tamanho];
        this.colunas = new int[tamanho];
        this.acertos = 0;
        this.posicionado = false;
    }

    /**
     * define as posições que o navio ocupa no tabuleiro
     *
     * @param linhaInicio  linha inicial
     * @param colunaInicio coluna inicial
     * @param horizontal   true = posição horizontal, false = vertical
     */
    public void definirPosicoes(int linhaInicio, int colunaInicio, boolean horizontal) {
        for (int i = 0; i < tamanho; i++) {
            linhas[i] = horizontal ? linhaInicio : linhaInicio + i;
            colunas[i] = horizontal ? colunaInicio + i : colunaInicio;
        }
        this.horizontal = horizontal;
        this.posicionado = true;
    }

    /** verifica se o navio ocupa a posição informada */
    public boolean ocupaPosicao(int linha, int coluna) {
        return indiceDaPosicao(linha, coluna) != -1;
    }

    /** retorna o índice (0-based) do bloco do navio que ocupa a posição informada, ou -1 se não ocupar */
    public int indiceDaPosicao(int linha, int coluna) {
        for (int i = 0; i < tamanho; i++) {
            if (linhas[i] == linha && colunas[i] == coluna) {
                return i;
            }
        }
        return -1;
    }

    /** registra um acerto no navio */
    public void registrarAcerto() {
        acertos++;
    }

    /** retorna true se todos os espaços do navio foram atingidos */
    public boolean estaAfundado() {
        return acertos >= tamanho;
    }

    // getters
    public String getNome()        { return nome; }
    public int getTamanho()        { return tamanho; }
    public int getAcertos()        { return acertos; }
    public boolean isPosicionado() { return posicionado; }
    public boolean isHorizontal()  { return horizontal; }
    public int[] getLinhas()       { return linhas.clone(); }
    public int[] getColunas()      { return colunas.clone(); }
}
