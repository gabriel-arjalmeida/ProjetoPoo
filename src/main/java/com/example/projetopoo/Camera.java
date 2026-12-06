package com.example.projetopoo;

public class Camera {
    private double x, y;                       // deslocamento do mapa (zero ou negativo)
    private double larguraTela, alturaTela;
    private final double larguraMundo, alturaMundo;

    public Camera(double larguraMundo, double alturaMundo) {
        this.larguraMundo = larguraMundo;
        this.alturaMundo = alturaMundo;
    }

    public void setTamanhoTela(double larguraTela, double alturaTela) {
        this.larguraTela = larguraTela;
        this.alturaTela = alturaTela;
    }

    // centraliza no alvo (posição do alvo no MAPA), sem passar das bordas
    public void seguir(double alvoX, double alvoY, double alvoLargura, double alvoAltura) {
        x = limitar(larguraTela / 2 - alvoLargura / 2 - alvoX,
                    Math.min(0, larguraTela - larguraMundo), 0);
        y = limitar(alturaTela / 2 - alvoAltura / 2 - alvoY,
                    Math.min(0, alturaTela - alturaMundo), 0);
    }

    public double paraTelaX(double mundoX) { return mundoX + x; }
    public double paraTelaY(double mundoY) { return mundoY + y; }

    public double getX() { return x; }
    public double getY() { return y; }

    private double limitar(double v, double min, double max) {
        return Math.max(min, Math.min(v, max));
    }
}