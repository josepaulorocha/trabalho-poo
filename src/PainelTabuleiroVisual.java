import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Insets;

/**
 * componente gráfico que representa visualmente um tabuleiro NxN
 * cada célula é um botão de tamanho fixo, preenchido com sprites da grade
 * do oceano e de embarcações
 */
public class PainelTabuleiroVisual extends JPanel {

    public static final int TAMANHO_CELULA = 40;

    private final JButton[][] botoes;
    private final int tamanho;

    public PainelTabuleiroVisual(int tamanhoLogico) {
        this.tamanho = tamanhoLogico + 1;
        this.botoes = new JButton[this.tamanho][this.tamanho];
        setLayout(new GridLayout(this.tamanho, this.tamanho, 0, 0));
        setPreferredSize(new Dimension(this.tamanho * TAMANHO_CELULA, this.tamanho * TAMANHO_CELULA));
        inicializarBotoes();
    }

    private void inicializarBotoes() {
        for (int linha = 0; linha < tamanho; linha++) {
            for (int coluna = 0; coluna < tamanho; coluna++) {
                JButton botao = new JButton();
                botao.setPreferredSize(new Dimension(TAMANHO_CELULA, TAMANHO_CELULA));
                botao.setMargin(new Insets(0, 0, 0, 0));
                botao.setContentAreaFilled(false);
                botao.setBorderPainted(false);
                botao.setFocusPainted(false);
                botoes[linha][coluna] = botao;
                add(botao);
            }
        }
    }

    public JButton getBotao(int linha, int coluna) {
        return botoes[linha][coluna];
    }

    public int getTamanho() {
        return tamanho;
    }
}