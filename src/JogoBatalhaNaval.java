import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/**
 * classe principal do jogo Batalha Naval
 * responsável por montar a interface gráfica e controlar o fluxo da partida:
 * cadastro dos jogadores, posicionamento dos navios e fase de batalha
 */
public class JogoBatalhaNaval extends JFrame {

    private static final int LARGURA_JANELA = 1000;
    private static final int ALTURA_JANELA = 660;
    private static final int CELULA = PainelTabuleiroVisual.TAMANHO_CELULA;

    private static final Color COR_FUNDO = new Color(235, 240, 245);

    // índices dos tokens
    private static final int TOKEN_ACERTO_NAVIO_INIMIGO = 1; // jogador acertou embarcação do inimigo
    private static final int TOKEN_ACERTO_NAVIO_PROPRIO = 2; // inimigo acertou embarcação do jogador
    private static final int TOKEN_ACERTO_AGUA = 3;          // tiro acertou a água
    private static final int TOKEN_NAVIO_AFUNDADO = 4;       // embarcação foi afundada

    private final JPanel painelPrincipal;

    private Jogador jogador1;
    private Jogador jogador2;
    private boolean orientacaoHorizontal = true;

    public JogoBatalhaNaval() {
        super("Batalha Naval - Pelotão Azul x Pelotão Vermelho");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(LARGURA_JANELA, ALTURA_JANELA);
        setLocationRelativeTo(null);
        setResizable(false);

        this.painelPrincipal = new JPanel(new BorderLayout());
        this.painelPrincipal.setBackground(COR_FUNDO);
        setContentPane(painelPrincipal);

        mostrarTelaNomes();
        setVisible(true);
    }

    // utilitários gerais
    private void trocarTela(JPanel novaTela) {
        painelPrincipal.removeAll();
        painelPrincipal.add(novaTela, BorderLayout.CENTER);
        painelPrincipal.revalidate();
        painelPrincipal.repaint();
    }

    private Color corDoPelotao(Pelotao pelotao) {
        return pelotao == Pelotao.AZUL ? new Color(30, 80, 160) : new Color(170, 30, 30);
    }

    private JLabel criarTitulo(String texto, Color cor) {
        JLabel titulo = new JLabel(texto, SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(cor);
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        return titulo;
    }

    /**
     * define a imagem de um botão
     */
    private void definirIcone(JButton botao, BufferedImage imagem) {
        ImageIcon icone = new ImageIcon(imagem);
        botao.setIcon(icone);
        botao.setDisabledIcon(icone);
    }

    /** envolve o tabuleiro em um painel que respeita seu tamanho fixo */
    private JPanel centralizarTabuleiro(PainelTabuleiroVisual painelTabuleiro) {
        JPanel envoltorio = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        envoltorio.setBackground(COR_FUNDO);
        envoltorio.add(painelTabuleiro);
        return envoltorio;
    }

    // tela 1: cadastro dos nomes dos jogadores
    private void mostrarTelaNomes() {
        JPanel tela = new JPanel(new GridBagLayout());
        tela.setBackground(COR_FUNDO);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        tela.add(criarTitulo("BATALHA NAVAL", new Color(40, 40, 40)), gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        JLabel rotuloJ1 = new JLabel("Nome do Jogador 1 (Pelotão Azul):");
        rotuloJ1.setForeground(corDoPelotao(Pelotao.AZUL));
        tela.add(rotuloJ1, gbc);
        gbc.gridx = 1;
        JTextField campoNome1 = new JTextField(15);
        tela.add(campoNome1, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel rotuloJ2 = new JLabel("Nome do Jogador 2 (Pelotão Vermelho):");
        rotuloJ2.setForeground(corDoPelotao(Pelotao.VERMELHO));
        tela.add(rotuloJ2, gbc);
        gbc.gridx = 1;
        JTextField campoNome2 = new JTextField(15);
        tela.add(campoNome2, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JButton botaoContinuar = new JButton("Continuar");
        botaoContinuar.addActionListener(e -> {
            String nome1 = campoNome1.getText().trim();
            String nome2 = campoNome2.getText().trim();

            if (nome1.isEmpty() || nome2.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Os nomes dos dois jogadores devem ser preenchidos.",
                        "Entrada inválida", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (nome1.equalsIgnoreCase(nome2)) {
                JOptionPane.showMessageDialog(this,
                        "Os jogadores devem ter nomes diferentes.",
                        "Entrada inválida", JOptionPane.WARNING_MESSAGE);
                return;
            }

            jogador1 = new Jogador(nome1, Pelotao.AZUL);
            jogador2 = new Jogador(nome2, Pelotao.VERMELHO);
            mostrarTelaPosicionamento(jogador1);
        });
        tela.add(botaoContinuar, gbc);

        trocarTela(tela);
    }

    // tela 2: posicionamento dos navios do jogador
    private void mostrarTelaPosicionamento(Jogador jogador) {
        orientacaoHorizontal = true;
        JPanel tela = new JPanel(new BorderLayout(10, 10));
        tela.setBackground(COR_FUNDO);

        Color cor = corDoPelotao(jogador.getPelotao());
        JLabel titulo = criarTitulo(
                jogador.getNome() + " - " + jogador.getPelotao().getDescricao() +
                        " - Posicione seus navios", cor);
        tela.add(titulo, BorderLayout.NORTH);

        PainelTabuleiroVisual painelTabuleiro = new PainelTabuleiroVisual(Tabuleiro.TAMANHO);
        tela.add(centralizarTabuleiro(painelTabuleiro), BorderLayout.CENTER);

        JPanel painelInferior = new JPanel(new GridLayout(2, 1));
        painelInferior.setBackground(COR_FUNDO);

        JLabel rotuloNavioAtual = new JLabel("", SwingConstants.CENTER);
        rotuloNavioAtual.setFont(new Font("SansSerif", Font.PLAIN, 15));
        painelInferior.add(rotuloNavioAtual);

        JLabel rotuloOrientacao = new JLabel("", SwingConstants.CENTER);
        rotuloOrientacao.setFont(new Font("SansSerif", Font.ITALIC, 13));
        painelInferior.add(rotuloOrientacao);
        tela.add(painelInferior, BorderLayout.SOUTH);

        atualizarRotuloNavio(jogador, rotuloNavioAtual);
        atualizarRotuloOrientacao(rotuloOrientacao);

        for (int lVis = 0; lVis <= Tabuleiro.TAMANHO; lVis++) {
            for (int cVis = 0; cVis <= Tabuleiro.TAMANHO; cVis++) {
                JButton botao = painelTabuleiro.getBotao(lVis, cVis);
                definirIcone(botao, Sprites.fatiaGrade(lVis, cVis, Tabuleiro.TAMANHO, CELULA));

                if (lVis == 0 || cVis == 0) {
                    botao.setEnabled(false); // Desabilita clique nas letras/números
                } else {
                    final int lTab = lVis - 1; // Corrige o índice para a matriz lógica
                    final int cTab = cVis - 1;
                    botao.addActionListener(e ->
                            tratarCliquePosicionamento(jogador, lTab, cTab, painelTabuleiro, rotuloNavioAtual));
                    botao.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            if (SwingUtilities.isRightMouseButton(e)) {
                                orientacaoHorizontal = !orientacaoHorizontal;
                                atualizarRotuloOrientacao(rotuloOrientacao);
                            }
                        }
                    });
                }
            }
        }

        trocarTela(tela);
    }

    private void atualizarRotuloNavio(Jogador jogador, JLabel rotulo) {
        Navio proximo = jogador.getProximoNavioParaPosicionar();
        if (proximo != null) {
            rotulo.setText("Posicione: " + proximo.getNome() + " (" + proximo.getTamanho() + " bloco(s))");
        } else {
            rotulo.setText("Todos os navios foram posicionados!");
        }
    }

    private void atualizarRotuloOrientacao(JLabel rotulo) {
        String orientacao = orientacaoHorizontal ? "Horizontal" : "Vertical";
        rotulo.setText("Orientação: " + orientacao + " (clique com o botão direito para rotacionar)");
    }

    private void tratarCliquePosicionamento(Jogador jogador, int linha, int coluna,
                                            PainelTabuleiroVisual painelTabuleiro, JLabel rotulo) {
        Navio navio = jogador.getProximoNavioParaPosicionar();
        if (navio == null) {
            return;
        }

        boolean sucesso = jogador.getTabuleiro().posicionarNavio(navio, linha, coluna, orientacaoHorizontal);
        if (!sucesso) {
            JOptionPane.showMessageDialog(this,
                    "Posição inválida: fora do tabuleiro, sobrepondo outro navio ou muito próxima de outra embarcação.",
                    "Entrada inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        pintarNaviosPosicionados(jogador, painelTabuleiro);
        atualizarRotuloNavio(jogador, rotulo);

        if (jogador.frotaCompletamentePosicionada()) {
            desabilitarTabuleiro(painelTabuleiro);
            avancarAposPosicionamento(jogador);
        }
    }

    private void pintarNaviosPosicionados(Jogador jogador, PainelTabuleiroVisual painelTabuleiro) {
        Tabuleiro tabuleiro = jogador.getTabuleiro();
        for (int linha = 0; linha < Tabuleiro.TAMANHO; linha++) {
            for (int coluna = 0; coluna < Tabuleiro.TAMANHO; coluna++) {
                Navio navio = tabuleiro.getNavioNaPosicao(linha, coluna);
                if (navio != null) {
                    int indice = navio.indiceDaPosicao(linha, coluna);
                    BufferedImage sprite = Sprites.fatiaNavio(navio.getTamanho(), navio.isHorizontal(), indice, CELULA);
                    definirIcone(painelTabuleiro.getBotao(linha + 1, coluna + 1), sprite);
                }
            }
        }
    }

    private void desabilitarTabuleiro(PainelTabuleiroVisual painelTabuleiro) {
        for (int linha = 0; linha < painelTabuleiro.getTamanho(); linha++) {
            for (int coluna = 0; coluna < painelTabuleiro.getTamanho(); coluna++) {
                painelTabuleiro.getBotao(linha, coluna).setEnabled(false);
            }
        }
    }

    private void avancarAposPosicionamento(Jogador jogadorQueTerminou) {
        if (jogadorQueTerminou == jogador1) {
            mostrarTelaTransicao(jogador2,
                    "Posicionamento concluído!",
                    "Passe o computador para " + jogador2.getNome() + " posicionar seus navios.",
                    () -> mostrarTelaPosicionamento(jogador2));
        } else {
            mostrarTelaTransicao(jogador1,
                    "Todos os navios foram posicionados!",
                    "A batalha vai começar. Passe o computador para " + jogador1.getNome() + ".",
                    () -> mostrarTelaBatalha(jogador1));
        }
    }

    // tela de transição (ocultar informação entre jogadores)
    private void mostrarTelaTransicao(Jogador proximoJogador, String mensagemTopo,
                                      String mensagemDetalhe, Runnable acaoContinuar) {
        JPanel tela = new JPanel(new BorderLayout(10, 10));
        tela.setBackground(COR_FUNDO);

        JLabel titulo = criarTitulo(mensagemTopo, new Color(40, 40, 40));
        tela.add(titulo, BorderLayout.NORTH);

        JLabel detalhe = new JLabel("<html><center>" + mensagemDetalhe + "</center></html>", SwingConstants.CENTER);
        detalhe.setFont(new Font("SansSerif", Font.PLAIN, 16));
        tela.add(detalhe, BorderLayout.CENTER);

        JButton botaoContinuar = new JButton("Estou pronto, " + proximoJogador.getNome());
        botaoContinuar.setForeground(corDoPelotao(proximoJogador.getPelotao()));
        botaoContinuar.addActionListener(e -> acaoContinuar.run());

        JPanel painelBotao = new JPanel();
        painelBotao.setBackground(COR_FUNDO);
        painelBotao.add(botaoContinuar);
        tela.add(painelBotao, BorderLayout.SOUTH);

        trocarTela(tela);
    }

    // tela de batalha
    private void mostrarTelaBatalha(Jogador atacante) {
        Jogador defensor = (atacante == jogador1) ? jogador2 : jogador1;

        JPanel tela = new JPanel(new BorderLayout(10, 10));
        tela.setBackground(COR_FUNDO);

        Color cor = corDoPelotao(atacante.getPelotao());
        JLabel titulo = criarTitulo(
                "Vez de " + atacante.getNome() + " (" + atacante.getPelotao().getDescricao() + ") atacar!", cor);
        tela.add(titulo, BorderLayout.NORTH);

        JPanel painelTabuleiros = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        painelTabuleiros.setBackground(COR_FUNDO);

        JPanel ladoEsquerdo = new JPanel(new BorderLayout(5, 5));
        ladoEsquerdo.setBackground(COR_FUNDO);
        ladoEsquerdo.add(new JLabel("Sua frota", SwingConstants.CENTER), BorderLayout.NORTH);
        PainelTabuleiroVisual painelProprio = new PainelTabuleiroVisual(Tabuleiro.TAMANHO);
        pintarTabuleiroProprio(atacante, painelProprio);
        ladoEsquerdo.add(centralizarTabuleiro(painelProprio), BorderLayout.CENTER);

        JPanel ladoDireito = new JPanel(new BorderLayout(5, 5));
        ladoDireito.setBackground(COR_FUNDO);
        ladoDireito.add(new JLabel("Tabuleiro inimigo - clique para atacar", SwingConstants.CENTER), BorderLayout.NORTH);
        PainelTabuleiroVisual painelInimigo = new PainelTabuleiroVisual(Tabuleiro.TAMANHO);
        pintarTabuleiroAtaque(defensor, painelInimigo);
        ladoDireito.add(centralizarTabuleiro(painelInimigo), BorderLayout.CENTER);

        painelTabuleiros.add(ladoEsquerdo);
        painelTabuleiros.add(ladoDireito);
        tela.add(painelTabuleiros, BorderLayout.CENTER);

        for (int lVis = 0; lVis <= Tabuleiro.TAMANHO; lVis++) {
            for (int cVis = 0; cVis <= Tabuleiro.TAMANHO; cVis++) {
                JButton botao = painelInimigo.getBotao(lVis, cVis);
                if (lVis == 0 || cVis == 0) {
                    botao.setEnabled(false);
                } else {
                    final int lTab = lVis - 1;
                    final int cTab = cVis - 1;
                    botao.addActionListener(e -> tratarCliqueAtaque(atacante, defensor, lTab, cTab, painelInimigo));
                }
            }
        }

        trocarTela(tela);
    }

    private void pintarTabuleiroProprio(Jogador jogador, PainelTabuleiroVisual painel) {
        Tabuleiro tabuleiro = jogador.getTabuleiro();
        for (int lVis = 0; lVis <= Tabuleiro.TAMANHO; lVis++) {
            for (int cVis = 0; cVis <= Tabuleiro.TAMANHO; cVis++) {
                JButton botao = painel.getBotao(lVis, cVis);
                botao.setEnabled(false);
                if (lVis == 0 || cVis == 0) {
                    definirIcone(botao, Sprites.fatiaGrade(lVis, cVis, Tabuleiro.TAMANHO, CELULA));
                } else {
                    definirIcone(botao, obterImagemCelula(tabuleiro, lVis - 1, cVis - 1));
                }
            }
        }
    }

    private void pintarTabuleiroAtaque(Jogador defensor, PainelTabuleiroVisual painel) {
        Tabuleiro tabuleiro = defensor.getTabuleiro();
        for (int lVis = 0; lVis <= Tabuleiro.TAMANHO; lVis++) {
            for (int cVis = 0; cVis <= Tabuleiro.TAMANHO; cVis++) {
                JButton botao = painel.getBotao(lVis, cVis);
                if (lVis == 0 || cVis == 0) {
                    definirIcone(botao, Sprites.fatiaGradeRadar(lVis, cVis, Tabuleiro.TAMANHO, CELULA));
                    botao.setEnabled(false);
                } else {
                    definirIcone(botao, obterImagemCelulaOculta(tabuleiro, lVis - 1, cVis - 1));
                    botao.setEnabled(!tabuleiro.foiAtacado(lVis - 1, cVis - 1));
                }
            }
        }
    }

    /** monta a imagem de uma célula do próprio tabuleiro */
    private BufferedImage obterImagemCelula(Tabuleiro tabuleiro, int linha, int coluna) {
        BufferedImage base;
        Navio navio = tabuleiro.getNavioNaPosicao(linha, coluna);
        if (navio != null) {
            int indice = navio.indiceDaPosicao(linha, coluna);
            base = Sprites.fatiaNavio(navio.getTamanho(), navio.isHorizontal(), indice, CELULA);
        } else {
            base = Sprites.fatiaGrade(linha + 1, coluna + 1, Tabuleiro.TAMANHO, CELULA);
        }

        if (tabuleiro.estaBloqueada(linha, coluna) && navio == null) {
            return Sprites.tonalizarCinza(Sprites.fatiaGrade(linha + 1, coluna + 1, Tabuleiro.TAMANHO, CELULA));
        }
        if (tabuleiro.foiAtacado(linha, coluna)) {
            return Sprites.comToken(base, Sprites.fatiaToken(indiceTokenDoTiro(navio, false), CELULA));
        }
        return base;
    }

    /**
     * determina qual token deve ser sobreposto em uma célula já atacada, de acordo
     * com o resultado do tiro: água, acerto em embarcação ainda não afundada
     * (verde no tabuleiro do inimigo, vermelho no tabuleiro próprio), ou
     * embarcação afundada
     *
     * @param tabuleiroInimigo true quando a célula pertence ao tabuleiro do inimigo (radar)
     */
    private int indiceTokenDoTiro(Navio navio, boolean tabuleiroInimigo) {
        if (navio == null) {
            return TOKEN_ACERTO_AGUA;
        }
        if (navio.estaAfundado()) {
            return TOKEN_NAVIO_AFUNDADO;
        }
        return tabuleiroInimigo ? TOKEN_ACERTO_NAVIO_INIMIGO : TOKEN_ACERTO_NAVIO_PROPRIO;
    }

    /** monta a imagem de uma célula do tabuleiro inimigo */
    private BufferedImage obterImagemCelulaOculta(Tabuleiro tabuleiro, int linha, int coluna) {
        Navio navio = tabuleiro.getNavioNaPosicao(linha, coluna);
        BufferedImage base;
        if (navio != null && navio.estaAfundado()) {
            int indice = navio.indiceDaPosicao(linha, coluna);
            base = Sprites.fatiaNavio(navio.getTamanho(), navio.isHorizontal(), indice, CELULA);
        } else {
            base = Sprites.fatiaGradeRadar(linha + 1, coluna + 1, Tabuleiro.TAMANHO, CELULA);
        }

        if (tabuleiro.estaBloqueada(linha, coluna) && navio == null) {
            return Sprites.tonalizarCinza(Sprites.fatiaGradeRadar(linha + 1, coluna + 1, Tabuleiro.TAMANHO, CELULA));
        }
        if (tabuleiro.foiAtacado(linha, coluna)) {
            return Sprites.comToken(base, Sprites.fatiaToken(indiceTokenDoTiro(navio, true), CELULA));
        }
        return base;
    }

    private void tratarCliqueAtaque(Jogador atacante, Jogador defensor, int linha, int coluna,
                                    PainelTabuleiroVisual painelInimigo) {
        ResultadoTiro resultado = defensor.getTabuleiro().atacar(linha, coluna);

        if (resultado == ResultadoTiro.JA_ATACADO || resultado == ResultadoTiro.BLOQUEADO) {
            return;
        }

        pintarTabuleiroAtaque(defensor, painelInimigo);

        String mensagem;
        switch (resultado) {
            case AGUA:
                mensagem = atacante.getNome() + " acertou a água! Passe a vez.";
                break;
            case ACERTO:
                mensagem = atacante.getNome() + " acertou uma embarcação inimiga! Jogue novamente.";
                break;
            case AFUNDOU:
                mensagem = atacante.getNome() + " afundou uma embarcação inimiga! Jogue novamente.";
                break;
            default:
                mensagem = "";
        }
        JOptionPane.showMessageDialog(this, mensagem, "Resultado do ataque", JOptionPane.INFORMATION_MESSAGE);

        if (defensor.getTabuleiro().todosNaviosAfundados()) {
            mostrarTelaVitoria(atacante);
            return;
        }

        // regra: acertar um navio concede um novo tiro imediato
        // só passa a vez quando o tiro erra (água)
        if (resultado == ResultadoTiro.AGUA) {
            mostrarTelaTransicao(defensor,
                    "Fim do turno de " + atacante.getNome(),
                    "Passe o computador para " + defensor.getNome() + " jogar.",
                    () -> mostrarTelaBatalha(defensor));
        }
    }
    private void mostrarTelaVitoria(Jogador vencedor) {
        JPanel tela = new JPanel(new BorderLayout(10, 10));
        tela.setBackground(COR_FUNDO);

        Color cor = corDoPelotao(vencedor.getPelotao());
        JLabel titulo = criarTitulo(
                vencedor.getNome() + " (" + vencedor.getPelotao().getDescricao() + ") venceu a batalha!", cor);
        tela.add(titulo, BorderLayout.CENTER);

        JButton botaoSair = new JButton("Sair");
        botaoSair.addActionListener(e -> System.exit(0));

        JButton botaoNovoJogo = new JButton("Nova Partida");
        botaoNovoJogo.addActionListener(e -> mostrarTelaNomes());

        JPanel painelBotoes = new JPanel();
        painelBotoes.setBackground(COR_FUNDO);
        painelBotoes.add(botaoNovoJogo);
        painelBotoes.add(botaoSair);
        tela.add(painelBotoes, BorderLayout.SOUTH);

        trocarTela(tela);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(JogoBatalhaNaval::new);
    }
}