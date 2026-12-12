package com.example.projetopoo.mundo;

import com.example.projetopoo.base.Direcao;
import com.example.projetopoo.base.Movivel;
import javafx.scene.canvas.GraphicsContext;

public class HitBox extends Movivel {
    public HitBox(double x, double y, double velx, double vely, double largura, double altura, double alturaTela, double larguraTela) {
        super(x, y, velx, vely, largura, altura, alturaTela, larguraTela);
    }


    public void desenhar(GraphicsContext g, double offsetX, double offsetY) {

        g.strokeRect(getX() + offsetX, getY() + offsetY, getLargura(), getAltura());
    }

    @Override
    public void verificarBorda() {
        super.verificarBorda();
    }

    @Override
    public void mover(Direcao direcao) {
        super.mover(direcao);
    }
    public boolean colide(double outroX, double outroY,
                          double outraLargura, double outraAltura) {
        return getX() < outroX + outraLargura && getX() + getLargura() > outroX
                && getY() < outroY + outraAltura  && getY() + getAltura()  > outroY;
    }
}
