import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;

/**
 * carrega e prepara as imagens (sprites) usadas na interface gráfica:
 * as embarcações e a grade do oceano
 */
public final class Sprites {

    private static final String PASTA_ASSETS = "assets";
    private static final Map<String, BufferedImage> cache = new HashMap<>();

    private Sprites() {
    }

    /** retorna o fragmento da grade do oceano correspondente a uma célula do tabuleiro */
    public static BufferedImage fatiaGrade(int linha, int coluna, int tamanhoTabuleiro, int tamanhoCelula) {
        BufferedImage grade = carregar("oceangrid_final.png");

        int ladoTotal = (tamanhoTabuleiro + 1) * tamanhoCelula;

        return escalarEFatiar(grade, ladoTotal, ladoTotal,
                coluna * tamanhoCelula, linha * tamanhoCelula, tamanhoCelula, tamanhoCelula);
    }

    /** retorna o fragmento da grade de radar (usada para o tabuleiro do inimigo) correspondente a uma célula do tabuleiro */
    public static BufferedImage fatiaGradeRadar(int linha, int coluna, int tamanhoTabuleiro, int tamanhoCelula) {
        BufferedImage grade = carregar("radargrid_final.png");

        int ladoTotal = (tamanhoTabuleiro + 1) * tamanhoCelula;

        return escalarEFatiar(grade, ladoTotal, ladoTotal,
                coluna * tamanhoCelula, linha * tamanhoCelula, tamanhoCelula, tamanhoCelula);
    }

    /** quantidade de marcadores (tokens) disponíveis na folha */
    private static final int QUANTIDADE_TOKENS = 4;

    /**
     * retorna o token de índice informado redimensionado para o tamanho de uma célula
     */
    public static BufferedImage fatiaToken(int indiceToken, int tamanhoCelula) {
        BufferedImage folha = carregar("Tokens.png");
        int larguraPorToken = folha.getWidth() / QUANTIDADE_TOKENS;
        int origemX = (indiceToken - 1) * larguraPorToken;

        BufferedImage token = new BufferedImage(tamanhoCelula, tamanhoCelula, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = token.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(folha,
                0, 0, tamanhoCelula, tamanhoCelula,
                origemX, 0, origemX + larguraPorToken, folha.getHeight(),
                null);
        g2.dispose();
        return token;
    }

    /** retorna uma cópia da imagem base com um token sobreposto por cima (usado para marcar tiros) */
    public static BufferedImage comToken(BufferedImage base, BufferedImage token) {
        BufferedImage resultado = copiar(base);
        Graphics2D g2 = resultado.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(token, 0, 0, resultado.getWidth(), resultado.getHeight(), null);
        g2.dispose();
        return resultado;
    }

    /** retorna o fragmento de uma embarcação correspondente a um dos seus blocos */
    public static BufferedImage fatiaNavio(int tamanhoNavio, boolean horizontal, int indice, int tamanhoCelula) {
        BufferedImage navio = carregar("ship_" + tamanhoNavio + "_" + (horizontal ? "h" : "v") + ".png");
        int larguraTotal = horizontal ? tamanhoNavio * tamanhoCelula : tamanhoCelula;
        int alturaTotal = horizontal ? tamanhoCelula : tamanhoNavio * tamanhoCelula;
        int deslocX = horizontal ? indice * tamanhoCelula : 0;
        int deslocY = horizontal ? 0 : indice * tamanhoCelula;
        return escalarEFatiar(navio, larguraTotal, alturaTotal, deslocX, deslocY, tamanhoCelula, tamanhoCelula);
    }

    /** retorna uma cópia da imagem com um marcador circular colorido sobreposto */
    public static BufferedImage comMarcador(BufferedImage base, Color cor) {
        BufferedImage resultado = copiar(base);
        Graphics2D g2 = resultado.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int margem = resultado.getWidth() / 4;
        int diametro = resultado.getWidth() - 2 * margem;
        g2.setColor(cor);
        g2.fillOval(margem, margem, diametro, diametro);
        g2.dispose();
        return resultado;
    }

    /** retorna uma cópia acinzentada da imagem, usada para indicar área sem embarcações */
    public static BufferedImage tonalizarCinza(BufferedImage base) {
        BufferedImage resultado = copiar(base);
        Graphics2D g2 = resultado.createGraphics();
        g2.setColor(new Color(90, 90, 90, 170));
        g2.fillRect(0, 0, resultado.getWidth(), resultado.getHeight());
        g2.dispose();
        return resultado;
    }

    private static BufferedImage escalarEFatiar(BufferedImage origem, int larguraTotal, int alturaTotal,
                                                int deslocX, int deslocY, int largura, int altura) {
        BufferedImage fatia = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = fatia.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(origem, -deslocX, -deslocY, larguraTotal, alturaTotal, null);
        g2.dispose();
        return fatia;
    }

    private static BufferedImage copiar(BufferedImage origem) {
        BufferedImage copia = new BufferedImage(origem.getWidth(), origem.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = copia.createGraphics();
        g2.drawImage(origem, 0, 0, null);
        g2.dispose();
        return copia;
    }

    private static BufferedImage carregar(String nomeArquivo) {
        return cache.computeIfAbsent(nomeArquivo, nome -> {
            try {
                return ImageIO.read(new File(PASTA_ASSETS, nome));
            } catch (IOException e) {
                throw new UncheckedIOException("Falha ao carregar imagem: " + nome, e);
            }
        });
    }
}