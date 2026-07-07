import java.util.ArrayList;
import java.util.List;

/**
 * representa um jogador da partida
 * cada jogador possui um nome, um pelotão (cor), um tabuleiro próprio
 * e uma frota de navios a ser posicionada
 */
public class Jogador {

    private final String nome;
    private final Pelotao pelotao;
    private final Tabuleiro tabuleiro;
    private final List<Navio> frota;

    public Jogador(String nome, Pelotao pelotao) {
        this.nome = nome;
        this.pelotao = pelotao;
        this.tabuleiro = new Tabuleiro();
        this.frota = criarFrotaPadrao();
    }

    /**
     * cria a frota padrão do jogo, com um navio de cada tamanho disponível
     * nos sprites: submarino (2), contratorpedeiro (3), cruzador (4) e porta-aviões (5).
     */
    private List<Navio> criarFrotaPadrao() {
        List<Navio> lista = new ArrayList<>();
        lista.add(new Navio("Porta-Aviões", 5));
        lista.add(new Navio("Cruzador", 4));
        lista.add(new Navio("Contratorpedeiro", 3));
        lista.add(new Navio("Submarino", 2));
        return lista;
    }

    /** retorna o próximo navio da frota que ainda não foi posicionado */
    public Navio getProximoNavioParaPosicionar() {
        for (Navio navio : frota) {
            if (!navio.isPosicionado()) {
                return navio;
            }
        }
        return null;
    }

    /** verifica se todos os navios da frota já foram posicionados */
    public boolean frotaCompletamentePosicionada() {
        return getProximoNavioParaPosicionar() == null;
    }

    public String getNome() {
        return nome;
    }

    public Pelotao getPelotao() {
        return pelotao;
    }

    public Tabuleiro getTabuleiro() {
        return tabuleiro;
    }

    public List<Navio> getFrota() {
        return frota;
    }
}
