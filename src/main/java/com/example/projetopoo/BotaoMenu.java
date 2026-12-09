package com.example.projetopoo;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class BotaoMenu {

    // Área do botão, em pixels da imagem original (não da tela!)
    private final double x;
    private final double y;
    private final double largura;
    private final double altura;

    // O que fazer ao clicar. Runnable = "um pedaço de código para rodar depois".
    private final Runnable acao;

    private boolean selecionado = false;

    // a cao sera passada no construtor, pois acao é uma instancia da interface runnable
    // que pode ser escrita como uma função lambda
    //runnable é uma interface funcional(so possui um metodo), run, que executa a ação que iremos botar

    public BotaoMenu(double x, double y, double largura, double altura, Runnable acao) {
        this.x = x;
        this.y = y;
        this.largura = largura;
        this.altura = altura;
        this.acao = acao;
    }

    // verifica se o x e o y do mouse estao dentro do botao
    public boolean estaDentro(double xClique, double yClique) {
        return xClique >= x && xClique <= x + largura
                && yClique >= y && yClique <= y + altura;
    }

    // Roda a ação do botão (se existir)
    public void executar() {
        if (acao != null) {
            acao.run();
        }
    }

    // Desenha a borda de destaque por cima da imagem, só se estiver selecionado.
    // escalaX = larguraDaTela / larguraDaImagem (idem para escalaY).
    // Ela converte o retângulo "da imagem" para o "da tela".
    public void desenharDestaque(GraphicsContext g, double escalaX, double escalaY) {
        if (!selecionado) return;

        double telaX = x * escalaX;
        double telaY = y * escalaY;
        double telaLargura = largura * escalaX;
        double telaAltura = altura * escalaY;

        // brilho leve dentro do botão
        g.setFill(Color.rgb(255, 215, 0, 0.15));
        g.fillRect(telaX, telaY, telaLargura, telaAltura);

        // borda branca
        g.setStroke(Color.WHITE);
        g.setLineWidth(4);
        g.strokeRect(telaX, telaY, telaLargura, telaAltura);
    }

    public boolean isSelecionado() {
        return selecionado;
    }

    public void setSelecionado(boolean selecionado) {
        this.selecionado = selecionado;
    }
}