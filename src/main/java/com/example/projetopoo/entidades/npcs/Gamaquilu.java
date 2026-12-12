package com.example.projetopoo.entidades.npcs;

import com.example.projetopoo.base.Direcao;
import com.example.projetopoo.base.Movivel;
import com.example.projetopoo.mundo.Cena;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class Gamaquilu extends Movivel {
    private final double mundoX;
    private final double mundoY;


    public Gamaquilu(double x, double y, double velx, double vely, double largura, double altura, double alturaTela, double larguraTela) {
        super(x, y, velx, vely, largura, altura, alturaTela, larguraTela);
        this.mundoX = x;
        this.mundoY = y;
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



    public void desenharAviso(GraphicsContext g) {
        String msg = "Aperte E para falar com o Gamaquilu";

        Font fonte = Font.font("Monospaced", FontWeight.BOLD, 18);

        Text medida = new Text(msg);
        medida.setFont(fonte);

        double w = medida.getLayoutBounds().getWidth();
        double h = 34;

        double x = getX() + getLargura() / 2 - w / 2 - 12;
        double y = getY() - h - 12;

        g.setFill(Color.rgb(0, 0, 0, 0.85));
        g.fillRoundRect(x, y, w + 24, h, 12, 12);

        g.setStroke(Color.rgb(235, 200, 130));
        g.setLineWidth(2);
        g.strokeRoundRect(x, y, w + 24, h, 12, 12);

        g.setFont(fonte);
        g.setFill(Color.WHITE);
        g.fillText(msg, x + 12, y + 23);
    }
    //calcula onde o gamaquilu aparece NA TELA a partir da posição da câmera
    public void acompanharCena(Cena cena){
        setX(mundoX + cena.getX());
        setY(mundoY + cena.getY());
        //tela = mapa + deslocamento
    }

}
