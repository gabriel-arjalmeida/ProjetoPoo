package com.example.projetopoo.entidades;

import ClassesJogo.Entidades;
import com.example.projetopoo.base.Direcao;
import com.example.projetopoo.entidades.itens.Ataque;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class Klaus extends Personagem {
    private Image IMGKlaus;
    private Image IMGKlausEspada;
    private Image IMGKlausAtacando;
    private Image IMGKlausFogo;

    private boolean comEspada = false;
    private boolean atacandoEspada = false;
    private boolean atacandoFogo = false;

    private static final int DANO_ESPADA = 10;
    private static final int DANO_FOGO = 10;

    private long ultimoTiro = 0;
    private static final long INTERVALO_TIRO = 1000;   // milissegundos

    //Altura aprites
    //foi mudado a altura dos sprites, de 64x64 para 128x128, pois os sprites da espada sao de 128x128
    private static final int frameW = 128;//era 64
    private static final int frameH = 128;//era 64

    private static final double VELOCIDADE_FOGO = 6;
    private static final int QUADROS = 9;//era 8
    private static final double duracaoCiclo = 1.0;

    private static final int QUADROS_ESPADA = 6;
    private static final int QUADROS_FOGO = 9;
    private static final int FRAME_FOGO_W = 128;
    private static final int FRAME_FOGO_H = 128;
    private static final long DURACAO_QUADRO_ATAQUE = 90_000_000L;

    private int quadroAtaque = 0;
    private long ultimaTrocaAtaque = 0;

    // 0 = baixo, 1 = cima, 2 = esquerda, 3 = direita
    //private final AnimacaoSprite andar = new AnimacaoSprite(QUADROS, duracaoCiclo);
    //private Direcao direcao = Direcao.BAIXO; //Padrao

    public Klaus(
            double x, double y, double velx, double vely, double largura, double altura,
            double alturaTela, double larguraTela, int vida, int vidaMaxima, Image IMGKlaus
    ) {

        super(
                x, y, velx, vely,
                largura, altura,
                alturaTela, larguraTela,
                vida, vidaMaxima,
                QUADROS, duracaoCiclo
        );
        this.IMGKlaus = IMGKlaus;
    }

    public enum ModoAtaque {
        NORMAL, ESPADA, FOGO
    }

    private ModoAtaque modoAtaque = ModoAtaque.NORMAL;

    @Override
    public double getX() {
        return super.getX();
    }

    @Override
    public void setX(double x) {
        super.setX(x);
    }

    @Override
    public double getY() {
        return super.getY();
    }

    @Override
    public void setY(double y) {
        super.setY(y);
    }

    @Override
    public double getVelx() {
        return super.getVelx();
    }

    @Override
    public void setVelx(double velx) {
        super.setVelx(velx);
    }

    @Override
    public double getVely() {
        return super.getVely();
    }

    @Override
    public void setVely(double vely) {
        super.setVely(vely);
    }

    @Override
    public double getLargura() {
        return super.getLargura();
    }

    @Override
    public void setLargura(double largura) {
        super.setLargura(largura);
    }

    @Override
    public double getAltura() {
        return super.getAltura();
    }

    @Override
    public void setAltura(double altura) {
        super.setAltura(altura);
    }

    public Direcao getDirecao() {
        return direcao;
    }

    public void setDirecao(Direcao direcao) {
        this.direcao = direcao;
    }

    public int getDanoEspada() { return DANO_ESPADA; }

    public int getDanoFogo()   { return DANO_FOGO; }


    //Chame uma vez por frame, dizendo se o Klaus realmente se moveu.

    public void atualizarAnimacao(boolean andando) {
        if (atacandoEspada || atacandoFogo) {
            andar.atualizar(false);

            long agora = System.nanoTime();

            while (agora - ultimaTrocaAtaque >= DURACAO_QUADRO_ATAQUE) {
                ultimaTrocaAtaque += DURACAO_QUADRO_ATAQUE;
                quadroAtaque++;

                int totalQuadros = atacandoEspada ? QUADROS_ESPADA : QUADROS_FOGO;

                if (quadroAtaque >= totalQuadros) {
                    quadroAtaque = 0;
                    atacandoEspada = false;
                    atacandoFogo = false;
                    break;
                }
            }
        } else {
            andar.atualizar(andando);
        }
    }

    @Override
    public void mover(Direcao direcao) {
        switch(direcao) {
            case DIREITA:
                setX(getX()+getVelx());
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

   /* @Override
    public void desenhar(GraphicsContext g) {
        Image imagemAtual;
        int linha = 2;
        if (direcao == Direcao.CIMA) linha = 0;
        else if (direcao == Direcao.ESQUERDA) linha = 1;
        else if (direcao == Direcao.DIREITA) linha = 3;
        //Nao precisa de baixo pq e o padrao

        double sx = andar.getQuadro() * frameW; // onde recortar na folha

        double sy = linha * frameH;
        if (comEspada == true) {
            imagemAtual = IMGKlausEspada;
        } else {
            imagemAtual = IMGKlaus;
        }

        g.drawImage(imagemAtual, sx, sy, frameW, frameH,
                getX(), getY(), getLargura(), getAltura());
    }*/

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
        //Nao precisa de baixo pq e o padrao

        if (modoAtaque == ModoAtaque.ESPADA) {
            imagemAtual = IMGKlausEspada;

            if (atacandoEspada) {
                imagemAtual = IMGKlausAtacando;
                quadroAtual = quadroAtaque;
            }
        } else if (modoAtaque == ModoAtaque.FOGO) {
            imagemAtual = IMGKlaus;

            if (atacandoFogo) {
                imagemAtual = IMGKlausFogo;
                larguraQuadro = FRAME_FOGO_W;
                alturaQuadro = FRAME_FOGO_H;
                quadroAtual = quadroAtaque;
            }
        } else {
            imagemAtual = IMGKlaus;
        }

        if (imagemAtual == null) {
            return;
        }

        double sx = quadroAtual * larguraQuadro;
        double sy = linha * alturaQuadro;

        g.drawImage(imagemAtual, sx, sy, larguraQuadro, alturaQuadro,
                dx, dy, tam, tam);
    }

    @Override
    public Ataque disparar() {
        if (modoAtaque != ModoAtaque.FOGO) return null; // ele só lança fogo se estiver no modo certo

        long agora = System.currentTimeMillis();
        if (agora - ultimoTiro < INTERVALO_TIRO) return null;   // ainda recarregando
        ultimoTiro = agora;                               // agora sim: o tiro vai sair

        double tam = getLargura() / 6;
        double velx = 0, vely = 0;

        // começa no centro do Klaus; o switch empurra para a borda certa
        double x = getX() + getLargura() / 2 - tam / 2;
        double y = getY() + getAltura() / 2 - tam / 2;

        switch (direcao) {
            case CIMA:
                vely = -VELOCIDADE_FOGO;
                y = getY() - tam;
                break;
            case BAIXO:
                vely = VELOCIDADE_FOGO;
                y = getY() + getAltura();
                break;
            case ESQUERDA:
                velx = -VELOCIDADE_FOGO;
                x = getX() - tam;
                break;
            case DIREITA:
                velx = VELOCIDADE_FOGO;
                x = getX() + getLargura();
                break;
        }

        iniciarAtaqueFogo();

        return new Ataque(x, y, velx, vely, tam, tam, getAlturaTela(), getLarguraTela(), DANO_FOGO, true);
    }


    // klaus começa com fogo, e troca para espada

    public void trocarAtaque() {
        switch (modoAtaque) {
            case NORMAL:
                modoAtaque = ModoAtaque.ESPADA;
                break;
            case ESPADA:
                modoAtaque = ModoAtaque.FOGO;
                break;
            case FOGO:
                modoAtaque = ModoAtaque.NORMAL;
                break;
        }

        comEspada = modoAtaque == ModoAtaque.ESPADA;
        atacandoEspada = false;
        atacandoFogo = false;
        quadroAtaque = 0;
    }

    public boolean iniciarAtaqueEspada() {
        if (modoAtaque != ModoAtaque.ESPADA || atacandoEspada) {
            return false;
        }
        atacandoEspada = true;
        atacandoFogo = false;
        quadroAtaque = 0;
        ultimaTrocaAtaque = System.nanoTime();
        return true;
    }

    public void iniciarAtaqueFogo() {
        if (modoAtaque != ModoAtaque.FOGO || atacandoFogo) {
            return;
        }

        atacandoFogo = true;
        atacandoEspada = false;
        quadroAtaque = 0;
        ultimaTrocaAtaque = System.nanoTime();
    }

    public ModoAtaque getModoAtaque() {
        return modoAtaque;
    }

    public boolean isComEspada() {
        return modoAtaque == ModoAtaque.ESPADA;
    }

    public void setComEspada(boolean comEspada) {
        this.comEspada = comEspada;
        modoAtaque = comEspada ? ModoAtaque.ESPADA : ModoAtaque.NORMAL;
    }

    public void setIMGKlausEspada(Image IMGKlausEspada) {
        this.IMGKlausEspada = IMGKlausEspada;
    }

    public void setIMGKlausAtacando(Image IMGKlausAtacando) {
        this.IMGKlausAtacando = IMGKlausAtacando;
    }

    public void setIMGKlausFogo(Image IMGKlausFogo) {
        this.IMGKlausFogo = IMGKlausFogo;
    }

    public boolean isAtacandoEspada() {
        return atacandoEspada;
    }

    public void setAtacandoEspada(boolean atacandoEspada) {
        if (atacandoEspada) {
            iniciarAtaqueEspada();
        } else {
            this.atacandoEspada = false;
            quadroAtaque = 0;
        }
    }

    public boolean isAtacandoFogo() {
        return atacandoFogo;
    }

    @Override
    public void aumentarVidaMaxima(double quantidade) {
        super.aumentarVidaMaxima(quantidade);
    }
}