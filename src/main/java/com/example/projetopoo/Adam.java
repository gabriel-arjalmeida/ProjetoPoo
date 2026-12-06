package com.example.projetopoo;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class Adam extends Movivel{
    public Adam(double x, double y, double velx, double vely, double largura, double altura, double alturaTela, double larguraTela) {
        super(x, y, velx, vely, largura, altura, alturaTela, larguraTela);
    }

    @Override
    public void desenhar(GraphicsContext g) {
        g.setFill(Color.GREEN);
        g.fillRect(getX(),getY(),getLargura(),getAltura());
    }

    @Override
    public void verificarBorda() {
        super.verificarBorda();
    }

    @Override
    public void mover(Direcao direcao)  {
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

    public void desenharAviso(GraphicsContext g) {
        String msg = "Aperte E para falar com o Adam";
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
    }
