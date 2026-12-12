
package com.example.projetopoo.telas;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.ArrayList;

public class BotaoPausa {

    private static final double LARGURA_IMAGEM = 1648;
    private static final double ALTURA_IMAGEM = 928;

    private final Image icone;
    private final Image imagemPausa;

    private final ArrayList<BotaoMenu> botoes = new ArrayList<>();

    // Último botão sobre o qual o mouse passou
    private int indiceMouse = -1;

    public enum Acao {
        CONTINUAR,
        COMO_JOGAR,
        MENU,
        NENHUMA
    }

    public BotaoPausa() {
        icone = carregarImagem("/imagens/menu/pausar.png");
        imagemPausa = carregarImagem("/imagens/menu/JogoPausa.png");

        // Coordenadas dos botões na imagem original
        botoes.add(new BotaoMenu(516, 411, 616, 94, null));
        botoes.add(new BotaoMenu(516, 526, 616, 94, null));
        botoes.add(new BotaoMenu(516, 641, 616, 94, null));

        botoes.get(0).setSelecionado(true);
    }

    private Image carregarImagem(String caminho) {
        java.io.InputStream entrada = getClass().getResourceAsStream(caminho);

        if (entrada == null) {
            throw new IllegalArgumentException(
                    "Imagem não encontrada: " + caminho
            );
        }

        Image imagem = new Image(entrada);

        if (imagem.isError()) {
            throw new IllegalArgumentException(
                    "Erro ao carregar imagem: " + caminho,
                    imagem.getException()
            );
        }

        return imagem;
    }

    // Ícone de pausa durante o jogo
    public void desenhar(GraphicsContext g, double largura) {
        double tamanho = 80;
        double margem = 20;

        g.drawImage(
                icone,
                largura - tamanho - margem,
                margem,
                tamanho,
                tamanho
        );
    }

    public boolean foiClicado(double x, double y, double largura) {
        double tamanho = 80;
        double margem = 20;
        double bx = largura - tamanho - margem;

        return x >= bx && x <= bx + tamanho
                && y >= margem && y <= margem + tamanho;
    }

    // Desenha o menu de pausa
    public void desenharMenuPausa(
            GraphicsContext g, double largura, double altura) {

        g.drawImage(imagemPausa, 0, 0, largura, altura);

        double escalaX = largura / LARGURA_IMAGEM;
        double escalaY = altura / ALTURA_IMAGEM;

        for (BotaoMenu b : botoes) {
            b.desenharDestaque(g, escalaX, escalaY);
        }
    }

    // Destaca a opção em que o mouse está.
    // Retorna true somente quando o mouse entra em outro botão.
    public boolean mouseMovido(
            double x, double y, double largura, double altura) {

        double cliqueX = x * LARGURA_IMAGEM / largura;
        double cliqueY = y * ALTURA_IMAGEM / altura;

        int novoIndice = -1;

        for (int i = 0; i < botoes.size(); i++) {
            if (botoes.get(i).estaDentro(cliqueX, cliqueY)) {
                novoIndice = i;
                break;
            }
        }

        // O mouse continua sobre o mesmo botão ou fora dos botões
        if (novoIndice == indiceMouse) {
            return false;
        }

        indiceMouse = novoIndice;

        if (novoIndice == -1) {
            for (BotaoMenu b : botoes) {
                b.setSelecionado(false);
            }

            return false;
        }

        selecionar(novoIndice);

        return true;
    }

    private void selecionar(int novo) {
        for (BotaoMenu b : botoes) {
            b.setSelecionado(false);
        }

        botoes.get(novo).setSelecionado(true);
    }

    // Identifica a opção clicada
    public Acao acaoClicada(
            double x, double y, double largura, double altura) {

        double cliqueX = x * LARGURA_IMAGEM / largura;
        double cliqueY = y * ALTURA_IMAGEM / altura;

        for (int i = 0; i < botoes.size(); i++) {
            if (botoes.get(i).estaDentro(cliqueX, cliqueY)) {
                return switch (i) {
                    case 0 -> Acao.CONTINUAR;
                    case 1 -> Acao.COMO_JOGAR;
                    case 2 -> Acao.MENU;
                    default -> Acao.NENHUMA;
                };
            }
        }

        return Acao.NENHUMA;
    }
}
