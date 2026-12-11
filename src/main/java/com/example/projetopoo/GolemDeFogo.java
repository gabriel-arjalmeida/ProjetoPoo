package com.example.projetopoo;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.Objects;

public class GolemDeFogo extends Golem {

    // tamanho na tela e velocidade
    private static final double LARGURA = 320;
    private static final double ALTURA = 352;
    private static final double VELOCIDADE = 0.7;

    private static final String PASTA = "/imagens/GOLEM_FOGO_ANIMACOES/";
    private static final double CICLO_ANDAR_SEG = 0.6;
    private static final long DURACAO_QUEDA_NS = 1_200_000_000L;

    // cada folha: arquivo, grade, tamanho da celula, escala e ponto dos pes dentro da celula
    // (a escala e o ponto dos pes foram medidos nos proprios sprites)
    enum Folha {
        FRENTE("Sprite Sheet de Golem de Lava em Movimento.png", 4, 2, 384, 512, 0.791, 190.4, 473.4),
        COSTAS("Sprite de Golem de Lava em Caminhada.png",      4, 2, 384, 512, 0.862, 191.4, 437.0),
        LADO  ("Folha de sprites do golem de lava.png",         4, 2, 543, 362, 1.026, 288.0, 345.0),
        CAIR  ("Golem de Lava em Colapso.png",                  4, 4, 313.5, 313.5, 1.173, 158.5, 307),
        ATAQUE("golem_fogo_ataque.png",                         4, 4, 1016, 1024, 0.342, 508, 1000);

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

    // base (pes) de cada quadro da queda, medida no sprite
    static final double[] PES_CAIR = {
            307, 308, 308, 308,
            307, 307, 309, 309,
            305, 300, 303, 301,
            289, 289, 289, 288
    };

    private final Image[] imagens = new Image[Folha.values().length];
    private final AnimacaoSprite animAndar = new AnimacaoSprite(Folha.FRENTE.quadros(), CICLO_ANDAR_SEG);

    private boolean andando = false;
    private long inicioQueda = 0;


    public GolemDeFogo(double mundoX, double mundoY, double alturaTela, double larguraTela) {
        super(mundoX, mundoY, VELOCIDADE, VELOCIDADE, LARGURA, ALTURA, alturaTela, larguraTela, 100, 100);
        for (Folha f : Folha.values()) {
            imagens[f.ordinal()] = carregar(f.arquivo);
        }
    }

    private static Image carregar(String arquivo) {
        return new Image(Objects.requireNonNull(
                GolemDeFogo.class.getResourceAsStream(PASTA + arquivo)));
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
    public void atualizarAnimacao(boolean andou) {
        this.andando = andou;
        animAndar.atualizar(andou); // andando: roda; parado: volta ao quadro 0
    }

    @Override
    public void receberDano(int dano) {
        setVida(Math.max(getVida()- dano, 0));
    }

    @Override
    public void receberDanoDeFogo(int dano) {
        if (isDerrotado()) return;
        System.out.println("O golem engoliu o fogo! ");   // sem tirar vida
    }

    @Override
    protected void derrotar() {
        super.derrotar();
        inicioQueda = System.nanoTime();
    }

    @Override
    public void mover(Direcao direcao) {
    }

    /* @Override
    public void receberAtaque(TipoAtaque ataque) {

        if (isDerrotado()) return;

        if (ataque == TipoAtaque.FOGO) {
            System.out.println("O golem engoliu o fogo! ");
        }
        if (ataque == TipoAtaque.GELO){
            //faz aí aquilles
        }

        setVida(Math.max(getVida() - ataque.getDano(), 0)); // pra vida nao ficar negativa
        System.out.println("Golem vida: " + getVida() + "/" + getVidaMaxima());

        if (getVida() == 0) {
            derrotar();
            System.out.println("O morreu pae! ");
        }
    }
     */

    // ---------- ataque: Pisao de Lava ----------
    @Override public int getDanoAtaque()          { return 8; }
    @Override public double getRaioAtaque()       { return 280; }
    @Override protected Color getCorAtaque()      { return Color.ORANGERED; }
    @Override protected long getTempoPreparoMs()  { return 900; }
    @Override protected long getIntervaloAtaqueMs() { return 2200; }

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

        double pe = (f == Folha.CAIR) ? PES_CAIR[quadro] : f.pe;
        double dx = ancoraX - f.centroX * f.escala;
        double dy = ancoraY - pe * f.escala;

        g.save();
        if (espelhar) {
            g.translate(ancoraX, 0);
            g.scale(-1, 1);
            g.translate(-ancoraX, 0);
        }
        g.drawImage(img, sx, sy, f.cw, f.ch, dx, dy, w, h);
        g.restore();
    }

    public void desenharAviso(GraphicsContext g) {
        g.save();

        g.setFill(Color.WHITE);
        g.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);

        g.fillText("Ataques do tipo Fogo não funcionam contra o Golem de Fogo!", 800, 90);

        g.restore();
    }
}