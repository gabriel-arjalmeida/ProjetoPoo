package com.example.projetopoo;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;

import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public class GolemDeFogo extends Golem{

    private static final double TAMANHO = 320;
    private static final double VELOCIDADE = 0.7;
    //private static final Color COR = Color.black;

    public GolemDeFogo(double mundoX, double mundoY, double alturaTela, double larguraTela) {
        super(mundoX, mundoY, VELOCIDADE, VELOCIDADE, TAMANHO, TAMANHO, alturaTela, larguraTela, 100, 100);
    }


    private static final double[][] RACHADURAS = {
            {0.40, 0.28, 0.20, 0.22},   // peito e n me pergunte pq desses numeros
    };



    @Override
    public void mover(Direcao direcao) {
    }

    @Override
    public void receberAtaque(TipoAtaque ataque) {

        if (isDerrotado()) return;

        if (ataque == TipoAtaque.FOGO){
            System.out.println("O golem engoliu o fogo! ");
        }

        setVida(Math.max(getVida() - ataque.getDano(), 0));// pra vida n ficar negativa
        System.out.println("Golem vida: " + getVida() + "/" + getVidaMaxima());

        if (getVida() == 0){
            derrotar();
            System.out.println("O morreu pae! ");
        }
    }


    public void desenhar(GraphicsContext g) {
        if (isDerrotado()) return;   // quando cai, simplesmente some

        g.setFill(Color.CYAN);
        g.fillRect(getX(), getY(), getLargura(), getAltura());
    }
    public void desenharAviso(GraphicsContext g) {
        g.save();   // guarda fonte, alinhamento e baseline

        // Texto
        g.setFill(Color.WHITE);
        g.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        //poisiciona o texto ao centro da tela
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);

        g.fillText("Ataques do tipo Fogo não funcionam contra o Golem de Fogo!",
                800, 90);

        g.restore();  // devolve o estado como estava

    }

}
