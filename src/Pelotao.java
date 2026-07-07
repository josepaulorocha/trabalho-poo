/**
 * representa o pelotão (cor) de cada jogador
 */
public enum Pelotao {
    AZUL("Pelotão Azul"),
    VERMELHO("Pelotão Vermelho");

    private final String descricao;

    Pelotao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
