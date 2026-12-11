package com.example.projetopoo;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class GolemDeGelo extends Golem {

    // tamanho na tela e velocidade
    private static final double LARGURA = 320;
    private static final double ALTURA = 340;
    private static final double VELOCIDADE = 0.7;

    private static final String PASTA = "/imagens/GOLEM_GELO_ANIMACOES/";
    private static final double CICLO_ANDAR_SEG = 0.6;
    private static final long DURACAO_QUEDA_NS = 1_200_000_000L;

    // cada folha: arquivo, grade, tamanho da celula, escala e ponto dos pes dentro da celula
    // (as folhas foram recortadas com cada quadro centralizado na celula e com os pes na mesma
    // altura, por isso centroX = metade da celula e o pe e o mesmo em todos os quadros)
    enum Folha {
        FRENTE("golem_gelo_frente.png", 4, 2, 776, 820, 0.440, 388, 796),
        COSTAS("golem_gelo_costas.png", 4, 2, 764, 852, 0.440, 382, 828),
        LADO  ("golem_gelo_lado.png",   4, 2, 684, 812, 0.440, 342, 788),
        CAIR  ("golem_gelo_cair.png",   4, 4, 752, 608, 0.515, 376, 584),
        ATAQUE("golem_gelo_ataque.png", 4, 4, 1016, 1008, 0.352, 508, 984);

        final String arquivo;
        final int colunas, linhas;
        final double cw, ch, escala, centroX, pe;

        Folha(String arquivo, int colunas, int linhas, double cw, double ch,
              double escala, double centroX, double pe) {
            this.arquivo = arquivo;
            this.colunas = colunas;
            this.linhas = linhas;
            this.cw = cw;
            this.ch = ch;
            this.escala = escala;
            this.centroX = centroX;
            this.pe = pe;
        }

        int quadros() { return colunas * linhas; }
    }

    private final Image[] imagens = new Image[Folha.values().length];
    private final AnimacaoSprite animAndar = new AnimacaoSprite(Folha.FRENTE.quadros(), CICLO_ANDAR_SEG);

    private boolean andando = false;
    private long inicioQueda = 0;


    public GolemDeGelo(double mundoX, double mundoY, double alturaTela, double larguraTela) {
        super(mundoX, mundoY, VELOCIDADE, VELOCIDADE, LARGURA, ALTURA, alturaTela, larguraTela, 100, 100);
        for (Folha f : Folha.values()) {
            imagens[f.ordinal()] = carregar(f.arquivo);
        }
    }

    private static Image carregar(String arquivo) {
        java.io.InputStream in = GolemDeGelo.class.getResourceAsStream(PASTA + arquivo);
        if (in == null) {
            throw new IllegalStateException("Imagem nao encontrada: " + PASTA + arquivo);
        }
        return new Image(in);
    }

    // coluna e linha de um quadro dentro da folha (funcoes puras, faceis de testar)
    static int coluna(int quadro, int colunas) { return quadro % colunas; }
    static int linha(int quadro, int colunas)  { return quadro / colunas; }

    // quadro da queda: avanca no tempo e para no ultimo quadro
    static int quadroDaQueda(long decorridoNs, long duracaoNs, int quadros) {
        if (decorridoNs <= 0) return 0;
        long q = decorridoNs * quadros / duracaoNs;
        return (int) Math.min(quadros - 1, q);
    }

    // chamado pelo Jogo depois do perseguir()
    @Override
    public void atualizarAnimacao(boolean andou) {
        this.andando = andou;
        animAndar.atualizar(andou); // andando: roda; parado: volta ao quadro 0
    }

    @Override
    public void receberDano(int dano) {
        setVida(Math.max(getVida() - dano, 0));
    }

    @Override
    protected void derrotar() {
        super.derrotar();
        inicioQueda = System.nanoTime();
    }

    @Override
    public void mover(Direcao direcao) {
    }

    // ---------- ataque: Estilhaco Congelante (mais lento e mais forte que o de fogo) ----------
    @Override public int getDanoAtaque()          { return 10; }
    @Override public double getRaioAtaque()       { return 300; }
    @Override protected Color getCorAtaque()      { return Color.DEEPSKYBLUE; }
    @Override protected long getTempoPreparoMs()  { return 1100; }
    @Override protected long getIntervaloAtaqueMs() { return 2800; }

    @Override
    public void desenhar(GraphicsContext g) {
        desenharAtaque(g);        // anel no chao, por baixo do golem
        desenharAnimacao(g);      // sprite
        desenharBarraDeVida(g);   // vida em cima da cabeca
    }

    private void desenharAnimacao(GraphicsContext g) {
        // caido: toca a queda e fica no ultimo quadro (escombro)
        if (isDerrotado()) {
            int q = quadroDaQueda(System.nanoTime() - inicioQueda, DURACAO_QUEDA_NS, Folha.CAIR.quadros());
            desenharQuadro(g, Folha.CAIR, q, false);
            return;
        }

        // atacando: preparo, golpe e recuperacao (folha de ataque)
        int qa = getQuadroAtaque();
        if (qa >= 0) {
            desenharQuadro(g, Folha.ATAQUE, qa, false);
            return;
        }

        // parado: pose de frente
        if (!andando) {
            desenharQuadro(g, Folha.FRENTE, 0, false);
            return;
        }

        int q = animAndar.getQuadro();
        switch (getDirecao()) {
            case CIMA:     desenharQuadro(g, Folha.COSTAS, q, false); break;
            case ESQUERDA: desenharQuadro(g, Folha.LADO, q, true);    break;
            case DIREITA:  desenharQuadro(g, Folha.LADO, q, false);   break;
            default:       desenharQuadro(g, Folha.FRENTE, q, false); break;
        }
    }

    private void desenharQuadro(GraphicsContext g, Folha f, int quadro, boolean espelhar) {
        Image img = imagens[f.ordinal()];
        double sx = coluna(quadro, f.colunas) * f.cw;
        double sy = linha(quadro, f.colunas) * f.ch;
        double w = f.cw * f.escala;
        double h = f.ch * f.escala;

        // ancora: meio dos pes do golem na tela
        double ancoraX = getX() + getLargura() / 2;
        double ancoraY = getY() + getAltura();

        double dx = ancoraX - f.centroX * f.escala;
        double dy = ancoraY - f.pe * f.escala;

        g.save();
        if (espelhar) {
            g.translate(ancoraX, 0);
            g.scale(-1, 1);
            g.translate(-ancoraX, 0);
        }
        g.drawImage(img, sx, sy, f.cw, f.ch, dx, dy, w, h);
        g.restore();
    }
}