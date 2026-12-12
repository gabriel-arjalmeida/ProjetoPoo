package com.example.projetopoo.mundo;

import com.example.projetopoo.base.Direcao;
import com.example.projetopoo.base.Movivel;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;


public class Cena extends Movivel {
    private Image mapa;

    public Cena(double x, double y, double velx, double vely, double largura, double altura, double alturaTela, double larguraTela, Image mapa) {
        super(x, y, velx, vely, largura, altura, alturaTela, larguraTela);
        this.mapa = mapa;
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

    public void setMapa(Image mapa) {
        this.mapa = mapa;
    }

    @Override
    public void mover(Direcao direcao) {
        super.mover(direcao);
    }

    @Override
    public void verificarBorda() {
        super.verificarBorda();
    }

    @Override
    public void desenhar(GraphicsContext g) {
        g.drawImage(mapa,getX(),getY());
    }
}
