package com.example.projetopoo;

import javafx.scene.canvas.GraphicsContext;

public class Movivel extends ObjetoJogo{
    private boolean atingiuBordaEsquerda = false;
    private boolean atingiuBordaDireita = false;
    private boolean atingiuBordaCima = false;
    private boolean atingiuBordaBaixo = false;
    private double larguraTela;
    private double alturaTela;

    public Movivel(double x, double y, double velx, double vely, double largura, double altura, double alturaTela, double larguraTela) {
        super(x, y, velx, vely, largura, altura);
        this.alturaTela = alturaTela;
        this.larguraTela = larguraTela;
    }

    public double getAlturaTela() {
        return alturaTela;
    }

    public void setAlturaTela(double alturaTela) {
        this.alturaTela = alturaTela;
    }

    public double getLarguraTela() {
        return larguraTela;
    }

    public void setLarguraTela(double larguraTela) {
        this.larguraTela = larguraTela;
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

    public void moverPersonagem(Direcao direcao) {

        if (direcao == Direcao.DIREITA &&
                getX() + getLargura() + getVelx() <= larguraTela) {
            setX(getX() + getVelx());
        }

        if (direcao == Direcao.ESQUERDA &&
                getX() - getVelx() >= 0) {
            setX(getX() - getVelx());
        }

        if (direcao == Direcao.BAIXO &&
                getY() + getAltura() + getVely() <= alturaTela) {
            setY(getY() + getVely());
        }

        if (direcao == Direcao.CIMA &&
                getY() - getVely() >= 0) {
            setY(getY() - getVely());
        }


        if (direcao == Direcao.CIMA &&
                getY() - getVely() >= 0) {

            setY(getY() - getVely());
        }
    }

    @Override
    public void mover(Direcao direcao) {
        if (direcao == Direcao.ESQUERDA &&
                getX() + getLargura() > larguraTela) {
            setX(getX() - getVelx());
        }

        if (direcao == Direcao.DIREITA &&
                getX() < 0) {
            setX(getX() + getVelx());
        }

        if (direcao == Direcao.CIMA &&
                getY() + getAltura() > alturaTela) {
            setY(getY() - getVely());
        }

        if (direcao == Direcao.BAIXO &&
                getY() < 0) {
            setY(getY() + getVely());
        }
    }

    public void verificarBorda() {

        // Borda direita do cenário
        atingiuBordaDireita = getX() + getLargura() <= larguraTela;

        // Borda esquerda do cenário
        atingiuBordaEsquerda = getX() >= 0;

        // Borda superior do cenário
        atingiuBordaCima = getY() >= 0;

        // Borda inferior do cenário
        atingiuBordaBaixo = getY() + getAltura() <= alturaTela;

    }

    @Override
    public void desenhar(GraphicsContext g) {

    }
}
