package com.example.projetopoo;

import javafx.application.Platform;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;

import java.util.ArrayList;

public class Menu {
    private final Image imagemMenu;
    private final Image imagemCreditos;
    private final ArrayList<BotaoMenu> botoes = new ArrayList<>();
    private int selecionado = 0;
    private boolean mostrandoCreditos = false;

    // As imagens sao carregadas dentro do menu, e a ção é passada dentro dos botoes
    public Menu(Runnable aoJogar) {
        this.imagemMenu = carregarImagem("/imagens/MenuFoto.png");
        this.imagemCreditos = carregarImagem("/imagens/creditos.png");

        botoes.add(new BotaoMenu(778, 686, 365, 80, aoJogar));                          // Jogar
        botoes.add(new BotaoMenu(778, 788, 365, 80, () -> mostrandoCreditos = true));   // Créditos
        botoes.add(new BotaoMenu(778, 888, 365, 80, () -> Platform.exit()));            // Sair
        //Plataform é uma classe que interage com o JavaFx, o metodo exit serve para parar a aplicação
        botoes.get(0).setSelecionado(true);   // o primeiro já começa destacado
    }

    private Image carregarImagem(String caminho) {
        //imagem do mundo é carregada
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


    public void desenhar(GraphicsContext g, double largura, double altura) {
        //se o botao creditos estiver ativo, mostra a imagem com creditos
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

    // interações com o mouse

    public void mouseMovido(double x, double y, double largura, double altura){
        if(mostrandoCreditos) return;



        double cliqueX = x * imagemMenu.getWidth() / largura;
        double cliqueY = y * imagemMenu.getHeight() / altura;
        for (int i = 0; i < botoes.size(); i++) {
            if (botoes.get(i).estaDentro(cliqueX, cliqueY)) {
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
        double cliquex = x * imagemMenu.getWidth() / largura;
        double cliquey = y * imagemMenu.getHeight() / altura;
        for (BotaoMenu b : botoes) {
            if (b.estaDentro(cliquex, cliquey)) {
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
}