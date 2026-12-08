package com.example.projetopoo;

import ClassesJogo.Entidades;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class Klaus extends Entidades {
    private Image IMGKlaus;
    private boolean comEspada = false;
    private long ultimoTiro = 0;
    private static final long INTERVALO_TIRO = 1000;   // milissegundos

    //Altura aprites
    private static final int frameW = 64;
    private static final int frameH = 64;

    private static final double VELOCIDADE_FOGO = 6;
    private static final int QUADROS = 8;
    private static final double duracaoCiclo = 1.0;


    // 0 = baixo, 1 = cima, 2 = esquerda, 3 = direita
    private final AnimacaoSprite andar = new AnimacaoSprite(QUADROS, duracaoCiclo);
    private Direcao direcao = Direcao.BAIXO; //Padrao

    public Klaus(
            double x, double y, double velx, double vely, double largura, double altura,
            double alturaTela, double larguraTela, int vida, int vidaMaxima, Image IMGKlaus
    ) {

        super(x, y, velx, vely, largura, altura, alturaTela, larguraTela, vida, vidaMaxima);
        this.IMGKlaus = IMGKlaus;
    }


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

    //Chame uma vez por frame, dizendo se o Klaus realmente se moveu.

    public void atualizarAnimacao(boolean andando) {
        andar.atualizar(andando);
    }

    @Override
    public void mover(Direcao direcao) {
        super.moverPersonagem(direcao);
    }

    @Override
    public void verificarBorda() {
        super.verificarBorda();
    }

    @Override
    public void desenhar(GraphicsContext g) {
        int linha = 2;
        if (direcao == Direcao.CIMA) linha = 0;
        else if (direcao == Direcao.ESQUERDA) linha = 1;
        else if (direcao == Direcao.DIREITA) linha = 3;
        //Nao precisa de baixo pq e o padrao

        double sx = andar.getQuadro() * frameW; // onde recortar na folha

        double sy = linha * frameH;

        g.drawImage(IMGKlaus, sx, sy, frameW, frameH,
                getX(), getY(), getLargura(), getAltura());
    }




    public Ataque atear() {
        if (comEspada) return null;                       // espada não atira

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

        return new Ataque(x, y, velx, vely, tam, tam,
                getAlturaTela(), getLarguraTela(), TipoAtaque.FOGO);
    }
}
