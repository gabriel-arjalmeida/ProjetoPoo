package com.example.projetopoo;

import javafx.application.Platform;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.ArrayList;
public class Menu {
    private  Image imagemMenu;
    private ArrayList<BotaoMenu> botoes = new ArrayList<>();
    private int selecionado = 0;
    private boolean mostrandoCreditos = false;
    private Image imagemCreditos;

    public Menu(Image imagemMenu, Runnable aoJogar,Image imagemCreditos) {
        this.imagemMenu = carregarImagem("/imagens/MenuFoto.png");
        this.imagemCreditos = carregarImagem("/imagens/creditos.png");

        botoes.add(new BotaoMenu(778, 686, 365, 80, aoJogar));                       // Jogar
        botoes.add(new BotaoMenu(778, 788, 365, 80, () -> mostrandoCreditos = true));
        //Plataform é uma classe que permite controlar janelas JavaFX,
        //metodo exit, cancela a operação

        botoes.add(new BotaoMenu(778, 888, 365, 80, () -> Platform.exit()));          // Sair

        botoes.get(0).setSelecionado(true);   // o primeiro já começa destacado
    }

    // ---------- desenho ----------
    public void desenhar(GraphicsContext g, double largura, double altura) {
        if (mostrandoCreditos) {
            g.drawImage(imagemCreditos, 0, 0, largura, altura);
            return;
        }
        g.drawImage(imagemMenu, 0, 0, largura, altura);

        // os botões estão em pixels da imagem original, então converte para a tela
        double escalaX = largura / imagemMenu.getWidth();
        double escalaY = altura / imagemMenu.getHeight();
        for (BotaoMenu b : botoes) {
            b.desenharDestaque(g, escalaX, escalaY);
        }
    }

    public void mouseMovido(double x, double y, double largura, double altura){
        if(mostrandoCreditos) return;

        double cliqueX = x * imagemMenu.getWidth() / largura;
        double cliqueY = y * imagemMenu.getHeight() / altura;
        for (int i = 0; i < botoes.size(); i++) {
            if (botoes.get(i).contem(cliqueX, cliqueY)) {
                selecionar(i);
                return;
            }
        }
    }
    public void mouseClicado(double x, double y, double largura, double altura) {
        if (mostrandoCreditos) {
            mostrandoCreditos = false;   // clicar em qualquer lugar volta
            return;
        }
        double px = x * imagemMenu.getWidth() / largura;
        double py = y * imagemMenu.getHeight() / altura;
        for (BotaoMenu b : botoes) {
            if (b.contem(px, py)) {
                b.executar();
                return;
            }
        }
    }

    private void selecionar(int novo) {
        // o % com o + size evita índice negativo: do primeiro volta ao último
        novo = (novo + botoes.size()) % botoes.size();
        botoes.get(selecionado).setSelecionado(false);
        selecionado = novo;
        botoes.get(selecionado).setSelecionado(true);
    }

    private Image carregarImagem(String caminho) {
        java.io.InputStream entrada = getClass().getResourceAsStream(caminho);
        if (entrada == null) {
            throw new IllegalArgumentException("Imagem não encontrada: " + caminho);
        }
        Image imagem = new Image(entrada);
        if (imagem.isError()) {
            throw new IllegalArgumentException("Erro ao carregar imagem: " + caminho, imagem.getException());
        }
        return imagem;
    }

}