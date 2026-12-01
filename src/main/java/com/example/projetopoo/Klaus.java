package com.example.projetopoo;

import ClassesJogo.Entidades;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class Klaus extends Entidades {
    private Image IMGKlaus;
    public Klaus(double x, double y, double velx, double vely, double largura, double altura, Image IMGKlaus) {
        super(x, y, velx, vely, largura, altura);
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

    @Override
    public void mover(String direcao) {


            if (direcao.equals("esquerda")) setX(getX() - getVelx());
            if (direcao.equals("direita"))  setX(getX() + getVelx());
            if (direcao.equals("cima"))     setY(getY() - getVely());
            if (direcao.equals("baixo"))    setY(getY() + getVely());
        }


    @Override
    public void desenhar(GraphicsContext g) {
        g.drawImage(IMGKlaus, getX(), getY(), getLargura(), getAltura());
    }

}
