package com.example.projetopoo.telas;

import com.example.projetopoo.persistencia.Salvamento;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.util.ArrayList;

public class Menu {
    private final Image imagemMenu;
    private final Image imagemCreditos;
    private final Image imagemComoJogar;
    private final ArrayList<BotaoMenu> botoes = new ArrayList<>();
    private int selecionado = 0;
    private boolean mostrandoCreditos = false;
    private boolean mostrandoComoJogar = false;
    private final Runnable aoNovoJogo;
    private final boolean temSave;

    // As imagens sao carregadas dentro do menu, e a ção é passada dentro dos botoes
    public Menu(Runnable aoJogar, Runnable aoNovoJogo) {
        this.aoNovoJogo = aoNovoJogo;
        this.temSave = Salvamento.existe();
        this.imagemMenu = carregarImagem("/imagens/menu/MenuFoto.png");
        this.imagemCreditos = carregarImagem("/imagens/menu/creditos.png");
        this.imagemComoJogar = carregarImagem("/imagens/menu/ComoJogar.png");

        botoes.add(new BotaoMenu(778, 591, 383, 77, aoJogar));                          // Jogar
        botoes.add(new BotaoMenu(778, 785, 383, 77, () -> mostrandoCreditos = true));   //creditos
        botoes.add(new BotaoMenu(778, 689, 383, 77, () -> mostrandoComoJogar = true));   // como jogar
        botoes.add(new BotaoMenu(778, 877, 383, 77, () -> Platform.exit()));            // Sair
        //Plataform é uma classe que interage com o JavaFx, o metodo exit serve para parar a aplicação
        botoes.get(0).setSelecionado(true);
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
        else if (mostrandoComoJogar) {
            g.drawImage(imagemComoJogar, 0, 0, largura, altura);
            return;
        }
        g.drawImage(imagemMenu, 0, 0, largura, altura);

        // os botões estão em pixels da imagem original, então converte para a tela
        double escalaX = largura / imagemMenu.getWidth();
        double escalaY = altura / imagemMenu.getHeight();
        for (BotaoMenu b : botoes) {
            b.desenharDestaque(g, escalaX, escalaY);
        }

        if (temSave) {
            g.save();
            g.setTextAlign(TextAlignment.CENTER);
            g.setFont(Font.font("Arial", FontWeight.BOLD, 24 * altura / 1080));
            String aviso = "Jogo salvo encontrado: \"Jogar\" continua de onde parou  |  N = novo jogo";
            g.setStroke(Color.BLACK);
            g.setLineWidth(5);
            g.strokeText(aviso, largura / 2, altura * 0.975);
            g.setFill(Color.WHITE);
            g.fillText(aviso, largura / 2, altura * 0.975);
            g.restore();
        }
    }

    public void teclaPressionada(KeyEvent e) {
        if (mostrandoCreditos || mostrandoComoJogar) return;
        if (temSave && e.getCode() == KeyCode.N) {
            aoNovoJogo.run();
        }
    }

    // interações com o mouse

    public boolean mouseMovido(double x, double y, double largura, double altura) {
        if (mostrandoCreditos || mostrandoComoJogar) return false;

        double cliqueX = x * imagemMenu.getWidth() / largura;
        double cliqueY = y * imagemMenu.getHeight() / altura;

        for (int i = 0; i < botoes.size(); i++) {
            if (botoes.get(i).estaDentro(cliqueX, cliqueY)) {
                if (selecionado != i) {
                    selecionar(i);
                    return true;
                }
                return false;
            }
        }

        return false;
    }

    public boolean mouseClicado(double x, double y, double largura, double altura) {
        if (mostrandoCreditos) {
            mostrandoCreditos = false;
            return false;
        }

        if (mostrandoComoJogar) {
            mostrandoComoJogar = false;
            return false;
        }

        double cliquex = x * imagemMenu.getWidth() / largura;
        double cliquey = y * imagemMenu.getHeight() / altura;

        for (BotaoMenu b : botoes) {
            if (b.estaDentro(cliquex, cliquey)) {
                Platform.runLater(() -> {
                    PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
                    delay.setOnFinished(event -> b.executar());
                    delay.play();
                });

                return true;
            }
        }

        return false;
    }

    private void selecionar(int novo) {
        // o % com o + size evita índice negativo: do primeiro volta ao último
        novo = (novo + botoes.size()) % botoes.size();
        botoes.get(selecionado).setSelecionado(false);
        selecionado = novo;
        botoes.get(selecionado).setSelecionado(true);
    }


}