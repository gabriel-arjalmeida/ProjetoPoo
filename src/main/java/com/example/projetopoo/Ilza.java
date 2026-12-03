package com.example.projetopoo;

import ClassesJogo.Entidades;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Ilza extends Entidades {
    public Ilza(double x, double y, double velx, double vely, double largura, double altura, double alturaTela, double larguraTela, int vida, int vidaMaxima) {
        super(x, y, velx, vely, largura, altura, alturaTela, larguraTela, vida, vidaMaxima);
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

    @Override
    public void mover(Direcao direcao) {

        if (direcao == Direcao.ESQUERDA) setX(getX() - getVelx());
        if (direcao == Direcao.DIREITA)  setX(getX() + getVelx());
        if (direcao == Direcao.CIMA)     setY(getY() - getVely());
        if (direcao == Direcao.BAIXO)    setY(getY() + getVely());
    }


    @Override
    public void desenhar(GraphicsContext g) {
        g.setFill(Color.PINK);
        g.fillRect((int)getX(), (int)getY(), getLargura(), getAltura());

    }

}
