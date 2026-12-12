package com.example.projetopoo.jogo;

import com.google.gson.Gson;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Cutscene {

    private List<Fala> falas = new ArrayList<>();
    private List<Image> imagens = new ArrayList<>();

    private int etapa = 0;

    private boolean terminou = false;
    private boolean iniciando = true;
    private boolean transicionando = false;

    private long inicioTransicao;

    private static final double DURACAO_TRANSICAO = 1.2;

    private static class ArquivoFalas {
        List<Fala> falas;
    }

    private static class Fala {
        String imagem;
        String nome;
        String texto;
    }

    public Cutscene() {
        carregarJSON();
        carregarImagens();

        inicioTransicao = System.nanoTime();
    }

    private void carregarJSON() {

        InputStream entrada = getClass().getResourceAsStream("/imagens/FalasCutscene.json");

        if (entrada == null) {
            throw new RuntimeException("Não foi possível encontrar FalasCutscene.json");
        }

        try (InputStreamReader leitor = new InputStreamReader(entrada, StandardCharsets.UTF_8)) {

            Gson gson = new Gson();

            ArquivoFalas arquivo = gson.fromJson(leitor, ArquivoFalas.class);

            if (arquivo == null || arquivo.falas == null || arquivo.falas.isEmpty()) {
                throw new RuntimeException("O JSON da cutscene está vazio.");
            }

            falas = arquivo.falas;

        } catch (Exception e) {
            throw new RuntimeException("Erro ao carregar o JSON da cutscene.", e);
        }
    }

    private void carregarImagens() {

        for (Fala fala : falas) {

            if (fala.imagem == null || fala.imagem.trim().isEmpty()) {
                throw new RuntimeException("Uma fala da cutscene está sem imagem.");
            }

            String caminho = "/" + fala.imagem;
            InputStream entrada = getClass().getResourceAsStream(caminho);

            if (entrada == null) {
                throw new RuntimeException("Imagem não encontrada: " + caminho);
            }

            Image imagem = new Image(entrada);

            if (imagem.isError()) {
                throw new RuntimeException("Erro ao carregar imagem: " + caminho, imagem.getException());
            }
            imagens.add(imagem);
            System.out.println("Imagem carregada: " + caminho);
        }
    }

    public void avancar() {

        if (terminou || transicionando || iniciando) {
            return;
        }

        if (etapa < falas.size() - 1) {

            etapa++;
            transicionando = true;
            inicioTransicao = System.nanoTime();

        } else {
            terminou = true;
        }
    }

    public boolean terminou() {
        return terminou;
    }

    public void atualizar(long agora) {

        if (terminou) {
            return;
        }
        // tudo isso para pegar a transição bem bonitinha
        double tempo = (agora - inicioTransicao) / 1_000_000_000.0;

        if (tempo >= DURACAO_TRANSICAO) {
            if (iniciando) {
                iniciando = false;
            }
            if (transicionando) {
                transicionando = false;
            }
        }
    }

    public void desenhar(GraphicsContext g, double largura, double altura, long agora) {

        if (terminou) {
            return;
        }

        atualizar(agora);
        System.out.println("Desenhando cutscene - etapa: " + etapa);

        double tempo = (agora - inicioTransicao) / 1_000_000_000.0;

        double progresso = Math.min(1.0, tempo / DURACAO_TRANSICAO);

        g.setFill(Color.BLACK);
        g.fillRect(0, 0, largura, altura);
        Image imagemAtual = imagens.get(etapa);

        if (iniciando) {
            desenharImagem(g, imagemAtual, largura, altura, progresso);

        } else if (transicionando && etapa > 0) {
            Image imagemAnterior = imagens.get(etapa - 1);
            desenharImagem(g, imagemAnterior, largura, altura, 1.0 - progresso);
            desenharImagem(g, imagemAtual, largura, altura, progresso);

        } else {
            desenharImagem(g, imagemAtual, largura, altura, 1.0);
        }

        Fala falaAtual = falas.get(etapa);

        desenharNarracao(g, largura, altura, falaAtual.nome, falaAtual.texto);

        if (iniciando || transicionando) {
            g.setFill(Color.rgb(0, 0, 0, 1.0 - progresso));
            g.fillRect(0, 0, largura, altura);
        }
    }

    private void desenharImagem(GraphicsContext g, Image imagem, double largura, double altura, double opacidade) {

        if (imagem == null) {
            return;
        }

        double escala = Math.max(largura / imagem.getWidth(), altura / imagem.getHeight());

        double larguraImagem = imagem.getWidth() * escala;
        double alturaImagem = imagem.getHeight() * escala;

        double x = (largura - larguraImagem) / 2;
        double y = (altura - alturaImagem) / 2;

        g.save();
        g.setGlobalAlpha(Math.max(0, Math.min(1, opacidade)));
        g.drawImage(imagem, x, y, larguraImagem, alturaImagem);
        g.restore();
    }

    private void desenharNarracao(GraphicsContext g, double largura, double altura, String nome, String texto) {

        double margem = 55;
        double caixaLargura = largura - margem * 2;

        Font fonteTexto = Font.font("Monospaced", 21);

        List<String> linhas = quebrarTexto(texto, fonteTexto, caixaLargura - 80);

        double caixaAltura = Math.max(190, 125 + linhas.size() * 31);

        double x = margem;
        double y = altura - caixaAltura - 25;

        g.setFill(Color.rgb(0, 0, 0, 0.94));
        g.fillRoundRect(x, y, caixaLargura, caixaAltura, 12, 12);

        g.setStroke(Color.rgb(170, 170, 170, 0.85));
        g.setLineWidth(3);

        g.strokeRoundRect(x, y, caixaLargura, caixaAltura, 12, 12);
        g.setFont(Font.font("Monospaced", FontWeight.BOLD, 27));

        g.setFill(Color.rgb(235, 200, 130));
        g.fillText(nome, x + 35, y + 43);

        g.setFont(fonteTexto);
        g.setFill(Color.WHITE);

        double posicaoY = y + 88;

        for (String linha : linhas) {
            g.fillText(linha, x + 35, posicaoY);
            posicaoY += 31;
        }

        String aviso = transicionando || iniciando ? "" : "ENTER - CONTINUAR";

        g.setFont(Font.font("Monospaced", FontWeight.BOLD, 15));
        g.setFill(Color.LIGHTGRAY);

        Text medida = new Text(aviso);
        medida.setFont(g.getFont());

        double larguraAviso = medida.getLayoutBounds().getWidth();
        g.fillText(aviso, x + caixaLargura - larguraAviso - 30, y + caixaAltura - 15);
    }

    private List<String> quebrarTexto(String texto, Font fonte, double larguraMaxima) {
        List<String> linhas = new ArrayList<>();

        if (texto == null || texto.trim().isEmpty()) {
            return linhas;
        }

        String linhaAtual = "";
        String[] palavras = texto.split("\\s+");

        for (String palavra : palavras) {
            String teste = linhaAtual.isEmpty() ? palavra : linhaAtual + " " + palavra;

            Text medida = new Text(teste);
            medida.setFont(fonte);

            double larguraTexto = medida.getLayoutBounds().getWidth();

            if (larguraTexto > larguraMaxima && !linhaAtual.isEmpty()) {
                linhas.add(linhaAtual);
                linhaAtual = palavra;

            } else {
                linhaAtual = teste;
            }
        }

        if (!linhaAtual.isEmpty()) {
            linhas.add(linhaAtual);
        }

        return linhas;
    }
}
