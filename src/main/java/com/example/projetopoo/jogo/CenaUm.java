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
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CenaUm {

    private List<Fala> falas;
    private Map<String, Image> imagens = new HashMap<>();
    private int etapa = 0;
    private boolean terminou = false;
    private long inicioZoom = 0;
    private boolean zoomIniciado = false;

    private static class ArquivoFalas {
        List<Fala> falas;
    }

    private static class Fala {
        String imagem;
        String nome;
        String texto;
        boolean zoom;
    }

    public CenaUm() {
        carregarFalas();
        carregarImagens();
    }

    private void carregarFalas() {
        InputStream entrada = getClass().getResourceAsStream("/imagens/dialogos/falas.json");
        if (entrada == null) {
            throw new IllegalArgumentException("Arquivo falas.json não encontrado!");
        }
        try (InputStreamReader leitor = new InputStreamReader(entrada, StandardCharsets.UTF_8)) {
            Gson gson = new Gson();
            ArquivoFalas arquivo = gson.fromJson(leitor, ArquivoFalas.class);
            if (arquivo == null || arquivo.falas == null || arquivo.falas.isEmpty()) {
                throw new IllegalArgumentException("O arquivo JSON não possui falas!");
            }
            falas = arquivo.falas;
        } catch (IOException e) {
            throw new RuntimeException("Erro ao carregar as falas!", e);
        }
    }

    private void carregarImagens() {
        for (Fala fala : falas) {
            if (fala.imagem == null || fala.imagem.trim().isEmpty()) {
                throw new IllegalArgumentException("Uma fala está sem imagem!");
            }
            if (!imagens.containsKey(fala.imagem)) {
                String caminho = "/" + fala.imagem;
                try (InputStream entrada = getClass().getResourceAsStream(caminho)) {
                    if (entrada == null) {
                        throw new IllegalArgumentException("Imagem não encontrada: " + caminho);
                    }
                    Image imagem = new Image(entrada);
                    if (imagem.isError()) {
                        throw new IllegalArgumentException("Erro ao carregar imagem: " + caminho, imagem.getException());
                    }
                    imagens.put(fala.imagem, imagem);
                } catch (IOException e) {
                    throw new RuntimeException("Erro ao abrir imagem: " + caminho, e);
                }
            }
        }
    }

    public void avancar() {
        if (terminou) {
            return;
        }
        if (etapa < falas.size() - 1) {
            boolean zoomAnterior = falas.get(etapa).zoom;
            etapa++;
            if (falas.get(etapa).zoom && !zoomAnterior) {
                zoomIniciado = false;
            }
        } else {
            terminou = true;
        }
    }

    public boolean terminou() {
        return terminou;
    }

    public void desenhar(GraphicsContext g, double largura, double altura, long agora) {
        if (terminou) {
            return;
        }
        Fala fala = falas.get(etapa);
        Image imagem = imagens.get(fala.imagem);
        if (fala.zoom) {
            desenharCenaFinal(g, imagem, largura, altura, agora);
        } else {
            desenharImagem(g, imagem, largura, altura);
        }
        desenharDialogo(g, largura, altura, fala.nome, fala.texto);
    }

    private void desenharImagem(GraphicsContext g, Image imagem, double largura, double altura) {
        g.setFill(Color.BLACK);
        g.fillRect(0, 0, largura, altura);
        double escala = Math.max(largura / imagem.getWidth(), altura / imagem.getHeight());
        double larguraImagem = imagem.getWidth() * escala;
        double alturaImagem = imagem.getHeight() * escala;
        double x = (largura - larguraImagem) / 2;
        double y = (altura - alturaImagem) / 2;
        g.setImageSmoothing(false);
        g.drawImage(imagem, x, y, larguraImagem, alturaImagem);
        g.setFill(Color.rgb(0, 0, 0, 0.18));
        g.fillRect(0, 0, largura, altura);
    }

    private void desenharCenaFinal(GraphicsContext g, Image imagem, double largura, double altura, long agora) {
        g.setFill(Color.BLACK);
        g.fillRect(0, 0, largura, altura);
        if (!zoomIniciado) {
            inicioZoom = agora;
            zoomIniciado = true;
        }
        double tempo = (agora - inicioZoom) / 1_000_000_000.0;
        double zoom = 1.0 + Math.min(0.18, tempo * 0.05);
        double escala = Math.max(largura / imagem.getWidth(), altura / imagem.getHeight());
        escala *= zoom;
        double larguraImagem = imagem.getWidth() * escala;
        double alturaImagem = imagem.getHeight() * escala;
        double x = (largura - larguraImagem) / 2;
        double y = (altura - alturaImagem) / 2;
        g.setImageSmoothing(false);
        g.drawImage(imagem, x, y, larguraImagem, alturaImagem);
        g.setFill(Color.rgb(0, 0, 0, 0.25));
        g.fillRect(0, 0, largura, altura);
    }

    private void desenharDialogo(GraphicsContext g, double largura, double altura, String nome, String fala) {
        double margem = 55;
        double caixaLargura = largura - margem * 2;
        Font fonteTexto = Font.font("Monospaced", 21);
        List<String> linhas = quebrarTexto(fala, fonteTexto, caixaLargura - 80);
        double caixaAltura = Math.min(altura - 40, Math.max(235, 130 + linhas.size() * 31));
        double x = margem;
        double y = altura - caixaAltura - 25;
        g.setFill(Color.rgb(0, 0, 0, 0.97));
        g.fillRect(x, y, caixaLargura, caixaAltura);
        g.setStroke(Color.rgb(170, 170, 170, 0.8));
        g.setLineWidth(3);
        g.strokeRect(x, y, caixaLargura, caixaAltura);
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
        String aviso = "ENTER - CONTINUAR";
        g.setFont(Font.font("Monospaced", FontWeight.BOLD, 16));
        g.setFill(Color.LIGHTGRAY);
        Text medidaAviso = new Text(aviso);
        medidaAviso.setFont(g.getFont());
        double larguraAviso = medidaAviso.getLayoutBounds().getWidth();
        g.fillText(aviso, x + caixaLargura - larguraAviso - 30, y + caixaAltura - 15);
    }

    private List<String> quebrarTexto(String texto, Font fonte, double larguraMaxima) {
        List<String> linhas = new ArrayList<>();
        String linhaAtual = "";
        String[] palavras = texto.split(" ");
        for (String palavra : palavras) {
            String teste;
            if (linhaAtual.isEmpty()) {
                teste = palavra;
            } else {
                teste = linhaAtual + " " + palavra;
            }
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