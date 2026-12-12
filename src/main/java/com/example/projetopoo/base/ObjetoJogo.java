package com.example.projetopoo.base;

import javafx.scene.canvas.GraphicsContext;

public abstract class ObjetoJogo {
    private double x,y;
    private double velx,vely;
    private double largura,altura;

    public ObjetoJogo(double x, double y, double velx, double vely, double largura, double altura) {
        this.x = x;
        this.y = y;
        this.velx = velx;
        this.vely = vely;
        this.largura = largura;
        this.altura = altura;
    }

    public ObjetoJogo(double x, double altura, double largura, double y) {
        this.x = x;
        this.altura = altura;
        this.largura = largura;
        this.y = y;
    }

    public ObjetoJogo() {

    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getVelx() {
        return velx;
    }

    public void setVelx(double velx) {
        this.velx = velx;
    }

    public double getVely() {
        return vely;
    }

    public void setVely(double vely) {
        this.vely = vely;
    }

    public double getLargura() {
        return largura;
    }

    public void setLargura(double largura) {
        this.largura = largura;
    }

    public double getAltura() {
        return altura;
    }

    public void setAltura(double altura) {
        this.altura = altura;
    }

    public abstract void mover(Direcao direcao);

    public abstract void desenhar(GraphicsContext g);

}
