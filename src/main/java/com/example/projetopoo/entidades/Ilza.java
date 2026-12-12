package com.example.projetopoo.entidades;

import ClassesJogo.Entidades;
import com.example.projetopoo.base.AnimacaoSprite;
import com.example.projetopoo.base.Direcao;
import com.example.projetopoo.entidades.itens.Ataque;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class Ilza extends Personagem {

    private Image IMGIlza;
    private Image IMGIlzaArco;
    private Image IMGIlzaAtacando;
    private Image IMGIlzaGelo;

    private boolean comArco = false;
    private boolean atacandoArco = false;
    private boolean atacandoGelo = false;

    private static final int DANO_FLECHA = 10;
    private static final int DANO_GELO = 10; //vai deixar o bixu lento ??

    private long ultimoTiro = 0;
    private static final long INTERVALO_TIRO = 1000;

    // Altura dos sprites
    private static final int frameW = 128;
    private static final int frameH = 128;

    private static final double VELOCIDADE_GELO = 6;
    private static final int QUADROS = 9;
    private static final double duracaoCiclo = 1.0;

    private static final int QUADROS_ARCO = 6;
    private static final int QUADROS_GELO = 9;
    private static final int FRAME_GELO_W = 128;
    private static final int FRAME_GELO_H = 128;
    private static final long DURACAO_QUADRO_ATAQUE = 90_000_000L;

    private int quadroAtaque = 0;
    private long ultimaTrocaAtaque = 0;

    private final AnimacaoSprite andar = new AnimacaoSprite(QUADROS, duracaoCiclo);
    private Direcao direcao = Direcao.BAIXO;

    public Ilza(
            double x, double y, double velx, double vely,
            double largura, double altura,
            double alturaTela, double larguraTela,
            int vida, int vidaMaxima, Image IMGIlza
    ) {
        super(
                x, y, velx, vely,
                largura, altura,
                alturaTela, larguraTela,
                vida, vidaMaxima,
                QUADROS, duracaoCiclo
        );

        this.IMGIlza = IMGIlza;
    }

    public enum ModoAtaque {
        NORMAL, ARCO, GELO
    }

    private ModoAtaque modoAtaque = ModoAtaque.NORMAL;


    public void atualizarAnimacao(boolean andando) {
        if (atacandoArco || atacandoGelo) {
            andar.atualizar(false);

            long agora = System.nanoTime();

            while (agora - ultimaTrocaAtaque >= DURACAO_QUADRO_ATAQUE) {
                ultimaTrocaAtaque += DURACAO_QUADRO_ATAQUE;
                quadroAtaque++;

                int totalQuadros = atacandoArco
                        ? QUADROS_ARCO : QUADROS_GELO;

                if (quadroAtaque >= totalQuadros) {
                    quadroAtaque = 0;
                    atacandoArco = false;
                    atacandoGelo = false;
                    break;
                }
            }
        } else {
            andar.atualizar(andando);
        }
    }

    @Override
    public void mover(Direcao direcao) {
        switch (direcao) {
            case DIREITA:
                setX(getX() + getVelx());
                break;
            case ESQUERDA:
                setX(getX() - getVelx());
                break;
            case CIMA:
                setY(getY() - getVely());
                break;
            case BAIXO:
                setY(getY() + getVely());
                break;
        }
    }

    @Override
    public void verificarBorda() {
        super.verificarBorda();
    }

    @Override
    public void desenhar(GraphicsContext g) {
        Image imagemAtual;

        int linha = 2;
        int larguraQuadro = frameW;
        int alturaQuadro = frameH;
        int quadroAtual = andar.getQuadro();

        double tam = frameW * 2;
        double dx = getX() - (tam - getLargura()) / 2;
        double dy = getY() - (tam - getAltura()) / 2;

        if (direcao == Direcao.ESQUERDA) linha = 1;
        else if (direcao == Direcao.CIMA) linha = 0;
        else if (direcao == Direcao.DIREITA) linha = 3;

        if (modoAtaque == ModoAtaque.ARCO) {
            imagemAtual = IMGIlzaArco;

            if (atacandoArco) {
                imagemAtual = IMGIlzaAtacando;
                quadroAtual = quadroAtaque;
            }

        } else if (modoAtaque == ModoAtaque.GELO) {
            imagemAtual = IMGIlza;

            if (atacandoGelo) {
                imagemAtual = IMGIlzaGelo;
                larguraQuadro = FRAME_GELO_W;
                alturaQuadro = FRAME_GELO_H;
                quadroAtual = quadroAtaque;
            }

        } else {
            imagemAtual = IMGIlza;
        }

        if (imagemAtual == null) return;

        double sx = quadroAtual * larguraQuadro;
        double sy = linha * alturaQuadro;

        g.drawImage(imagemAtual,
                sx, sy, larguraQuadro, alturaQuadro,
                dx, dy, tam, tam);
    }

    @Override
    public Ataque disparar() {
        if (modoAtaque != ModoAtaque.GELO && modoAtaque != ModoAtaque.ARCO) return null;

        long agora = System.currentTimeMillis();

        if (agora - ultimoTiro < INTERVALO_TIRO) return null;

        ultimoTiro = agora;

        double tam = getLargura() / 6;
        double velx = 0, vely = 0;

        double x = getX() + getLargura() / 2 - tam / 2;
        double y = getY() + getAltura() / 2 - tam / 2;

        switch (direcao) {
            case CIMA:
                vely = -VELOCIDADE_GELO;
                y = getY() - tam;
                break;

            case BAIXO:
                vely = VELOCIDADE_GELO;
                y = getY() + getAltura();
                break;

            case ESQUERDA:
                velx = -VELOCIDADE_GELO;
                x = getX() - tam;
                break;

            case DIREITA:
                velx = VELOCIDADE_GELO;
                x = getX() + getLargura();
                break;
        }

        if (modoAtaque == ModoAtaque.ARCO) {
            iniciarAtaqueArco();
        } else {
            iniciarAtaqueGelo();
        }

        return new Ataque(
                x, y, velx, vely, tam, tam,
                getAlturaTela(), getLarguraTela(),
                modoAtaque == ModoAtaque.ARCO ? DANO_FLECHA : DANO_GELO, false
        );
    }

    public void trocarAtaque() {
        switch (modoAtaque) {
            case NORMAL:
                modoAtaque = ModoAtaque.ARCO;
                break;

            case ARCO:
                modoAtaque = ModoAtaque.GELO;
                break;

            case GELO:
                modoAtaque = ModoAtaque.NORMAL;
                break;
        }

        comArco = modoAtaque == ModoAtaque.ARCO;
        atacandoArco = false;
        atacandoGelo = false;
        quadroAtaque = 0;
    }

    public void iniciarAtaqueArco() {
        if (modoAtaque != ModoAtaque.ARCO || atacandoArco) return;

        atacandoArco = true;
        atacandoGelo = false;
        quadroAtaque = 0;
        ultimaTrocaAtaque = System.nanoTime();
    }

    public void iniciarAtaqueGelo() {
        if (modoAtaque != ModoAtaque.GELO || atacandoGelo) return;

        atacandoGelo = true;
        atacandoArco = false;
        quadroAtaque = 0;
        ultimaTrocaAtaque = System.nanoTime();
    }

    public ModoAtaque getModoAtaque() {
        return modoAtaque;
    }

    public boolean isComArco() {
        return modoAtaque == ModoAtaque.ARCO;
    }

    public void setComArco(boolean comArco) {
        this.comArco = comArco;
        modoAtaque = comArco
                ? ModoAtaque.ARCO : ModoAtaque.NORMAL;
    }

    public void setIMGIlzaArco(Image IMGIlzaArco) {
        this.IMGIlzaArco = IMGIlzaArco;
    }

    public void setIMGIlzaAtacando(Image IMGIlzaAtacando) {
        this.IMGIlzaAtacando = IMGIlzaAtacando;
    }

    public void setIMGIlzaGelo(Image IMGIlzaGelo) {
        this.IMGIlzaGelo = IMGIlzaGelo;
    }

    public boolean isAtacandoArco() {
        return atacandoArco;
    }

    public void setAtacandoArco(boolean atacandoArco) {
        if (atacandoArco) {
            iniciarAtaqueArco();
        } else {
            this.atacandoArco = false;
            quadroAtaque = 0;
        }
    }

    public boolean isAtacandoGelo() {
        return atacandoGelo;
    }

    public Direcao getDirecao() {
        return direcao;
    }

    public void setDirecao(Direcao direcao) {
        this.direcao = direcao;
    }
}