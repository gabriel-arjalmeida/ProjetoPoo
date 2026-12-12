
package com.example.projetopoo.entidades.npcs;

import com.example.projetopoo.base.AnimacaoSprite;
import com.example.projetopoo.base.Direcao;
import com.example.projetopoo.base.Movivel;
import com.example.projetopoo.mundo.Cena;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class William extends Movivel {

    private Image IMGWilliam;
    private static final int FRAME_W = 64;
    private static final int FRAME_H = 64;
    private static final int QUADROS = 2;

    private final AnimacaoSprite respirar = new AnimacaoSprite(QUADROS, 1.0);

    public William(double x, double y, double velx, double vely,
                   double largura, double altura,
                   double alturaTela, double larguraTela, Image IMGWilliam) {

        super(x, y, velx, vely, largura, altura, alturaTela, larguraTela);
        this.IMGWilliam = IMGWilliam;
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

    public void atualizarAnimacao() {
        respirar.atualizar(true);
    }

    @Override
    public void desenhar(GraphicsContext g) {
        if (IMGWilliam == null) {
            return;
        }

        int linha = 2;
        int quadro = respirar.getQuadro();

        double sx = quadro * FRAME_W;
        double sy = linha * FRAME_H;

        g.drawImage(IMGWilliam, sx, sy, FRAME_W, FRAME_H,
                getX(), getY(), getLargura(), getAltura());
    }

    public void acompanharCena(double ax, double ay, double cx, double cy, Cena cena) {
        setX(ax + (cena.getX() - cx));
        setY(ay + (cena.getY() - cy));
    }

    public void desenharAviso(GraphicsContext g) {
        String msg = "Aperte E para falar com o William";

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
