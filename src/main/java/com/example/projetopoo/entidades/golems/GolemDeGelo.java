package com.example.projetopoo.entidades.golems;

import com.example.projetopoo.base.AnimacaoSprite;
import com.example.projetopoo.base.Direcao;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.Objects;

public class GolemDeGelo extends Golem {

    private static final double LARGURA = 320;
    private static final double ALTURA = 340;
    private static final double VELOCIDADE = 2.0;

    private static final String PASTA = "/imagens/animations/GOLEM_GELO_ANIMACOES/";
    private static final double CICLO_ANDAR_SEG = 0.6;
    private static final long DURACAO_QUEDA_NS = 1_200_000_000L;

    //Não me pergunte esses recortes
    enum Folha {
        FRENTE("golem_gelo_frente.png", 4, 2, 776, 820, 0.440, 388, 796),
        COSTAS("golem_gelo_costas.png", 4, 2, 764, 852, 0.440, 382, 828),
        LADO  ("golem_gelo_lado.png",   4, 2, 684, 812, 0.440, 342, 788),
        CAIR  ("golem_gelo_cair.png",   4, 4, 752, 608, 0.515, 376, 584);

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
        super(mundoX, mundoY, VELOCIDADE, VELOCIDADE, LARGURA, ALTURA, alturaTela, larguraTela, 450, 450);
        for (Folha f : Folha.values()) {
            imagens[f.ordinal()] = carregar(f.arquivo);
        }
    }

    private static Image carregar(String arquivo) {
        return new Image(Objects.requireNonNull(
                GolemDeGelo.class.getResourceAsStream(PASTA + arquivo)));
    }

    // coluna e linha de um quadro dentro da folha
    static int coluna(int quadro, int colunas) { return quadro % colunas; }
    static int linha(int quadro, int colunas)  { return quadro / colunas; }

    //avanca no tempo e para no ultimo quadro
    static int quadroDaQueda(long decorridoNs, long duracaoNs, int quadros) {
        if (decorridoNs <= 0) return 0;
        long q = decorridoNs * quadros / duracaoNs;
        return (int) Math.min(quadros - 1, q);
    }

    // chamado pelo Jogo depois do perseguir()
    @Override
    public void atualizarAnimacao(boolean andou) {
        this.andando = andou;
        animAndar.atualizar(andou);
    }

    @Override
    public void receberDano(int dano) {
        setVida(Math.max(getVida() - dano, 0));
    }

    @Override
    public void derrotar() {
        super.derrotar();
        inicioQueda = System.nanoTime();
    }

    @Override
    public void mover(Direcao direcao) {
    }

    @Override
    public void desenhar(GraphicsContext g) {
        desenharAreaAtaque(g);
        //toca a queda e fica no ultimo quadro morto
        if (isDerrotado()) {
            int q = quadroDaQueda(System.nanoTime() - inicioQueda, DURACAO_QUEDA_NS, Folha.CAIR.quadros());
            desenharQuadro(g, Folha.CAIR, q, false);
            return;
        }

        // pose de frente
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

        // meio dos pes do golem na tela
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