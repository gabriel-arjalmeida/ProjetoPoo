package com.example.projetopoo.telas;

import javafx.application.Platform;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.ArrayList;

public class Vitoria {
    private final Image imagem;
    private final Image imagemCreditos;
    private final ArrayList<BotaoMenu> botoes = new ArrayList<>();
    private int selecionado = 0;
    private boolean mostrandoCreditos = false;

    public Vitoria() {
        this.imagem = carregarImagem("/imagens/cutscenes/vitoria.png");
        this.imagemCreditos = carregarImagem("/imagens/menu/creditos.png");

        botoes.add(new BotaoMenu(1071, 1499, 856, 150, () -> mostrandoCreditos = true));
        botoes.add(new BotaoMenu(1071, 1679, 856, 147, () -> Platform.exit()));
        botoes.get(0).setSelecionado(true);
    }

    private Image carregarImagem(String caminho) {
        java.io.InputStream entrada = getClass().getResourceAsStream(caminho);
        if (entrada == null) {
            throw new IllegalArgumentException("Imagem não encontrada: " + caminho);
        }
        Image img = new Image(entrada);
        if (img.isError()) {
            throw new IllegalArgumentException("Erro ao carregar imagem: " + caminho, img.getException());
        }
        return img;
    }

    public void desenhar(GraphicsContext g, double largura, double altura) {
        if (mostrandoCreditos) {
            g.drawImage(imagemCreditos, 0, 0, largura, altura);
            return;
        }

        g.drawImage(imagem, 0, 0, largura, altura);

        double escalaX = largura / imagem.getWidth();
        double escalaY = altura / imagem.getHeight();
        for (BotaoMenu b : botoes) {
            b.desenharDestaque(g, escalaX, escalaY);
        }
    }

    public void mouseMovido(double x, double y, double largura, double altura) {
        if (mostrandoCreditos) return;

        double cliqueX = x * imagem.getWidth() / largura;
        double cliqueY = y * imagem.getHeight() / altura;
        for (int i = 0; i < botoes.size(); i++) {
            if (botoes.get(i).estaDentro(cliqueX, cliqueY)) {
                selecionar(i);
                return;
            }
        }
    }

    public void mouseClicado(double x, double y, double largura, double altura) {
        if (mostrandoCreditos) {
            mostrandoCreditos = false;
            return;
        }

        double cliqueX = x * imagem.getWidth() / largura;
        double cliqueY = y * imagem.getHeight() / altura;
        for (BotaoMenu b : botoes) {
            if (b.estaDentro(cliqueX, cliqueY)) {
                b.executar();
                return;
            }
        }
    }

    private void selecionar(int novo) {
        novo = (novo + botoes.size()) % botoes.size();
        botoes.get(selecionado).setSelecionado(false);
        selecionado = novo;
        botoes.get(selecionado).setSelecionado(true);
    }
}