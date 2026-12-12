package com.example.projetopoo.telas;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;


public class BotaoPausa {
    private static final double TAMANHO = 80;
    private static final double MARGEM = 20;

    private final Image icone;

    public BotaoPausa() {
        java.io.InputStream entrada = getClass().getResourceAsStream("/imagens/pausar.png");
        if (entrada == null) {
            throw new IllegalArgumentException("Imagem não encontrada: /imagens/pausar.png");
        }
        this.icone = new Image(entrada);
    }

    public void desenhar(GraphicsContext g, double largura) {
        g.drawImage(icone, largura - TAMANHO - MARGEM, MARGEM, TAMANHO, TAMANHO);
    }

    public boolean foiClicado(double x, double y, double largura) {
        double bx = largura - TAMANHO - MARGEM;
        return x >= bx && x <= bx + TAMANHO && y >= MARGEM && y <= MARGEM + TAMANHO;
    }
}
