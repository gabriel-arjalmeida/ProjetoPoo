package com.example.projetopoo;


import com.google.gson.Gson;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Dialogo {

    private static final double ALTURA_CAIXA = 0.40;
    private Image caixaAdam, caixaKlaus, caixaIlza;

    private static final double TEXTO_X = 0.32;   // começa à direita do rosto
    private static final double TEXTO_Y = 0.50;   // primeira linha abaixo da plaquinha do nome
    private static final double TEXTO_L = 0.62;   // largura da área do texto

    private static class Fala {
        String nome;
        String texto;
    }

    private static class ArquivoDialogo {
        List<Fala> falas;
    }

    private final List<Fala> falas = new ArrayList<>();
    private int indice = 0;
    private boolean terminou = false;

    public static Dialogo carregar(String caminho) {
        InputStream entrada = Dialogo.class.getResourceAsStream(caminho);
        if (entrada == null) {
            throw new IllegalArgumentException("Arquivo não encontrado: " + caminho);
        }
        try (InputStreamReader leitor = new InputStreamReader(entrada, StandardCharsets.UTF_8)) {
            ArquivoDialogo arquivo = new Gson().fromJson(leitor, ArquivoDialogo.class);
            if (arquivo == null || arquivo.falas == null || arquivo.falas.isEmpty()) {
                throw new IllegalArgumentException("O arquivo " + caminho + " não possui falas!");
            }
            Dialogo dialogo = new Dialogo();
            dialogo.falas.addAll(arquivo.falas);
            return dialogo;
        } catch (IOException e) {
            throw new RuntimeException("Erro ao carregar " + caminho, e);
        }
    }

    public void reiniciar() {
        indice = 0;
        terminou = false;
    }

    public void avancar() {
        if (terminou) return;
        if (indice < falas.size() - 1) indice++;
        else terminou = true;
    }

    public boolean terminou() {
        return terminou;
    }

    public void desenhar(GraphicsContext g, double larguraIgnorada, double alturaIgnorada) {
        if (terminou || falas.isEmpty()) return;
        double largura = g.getCanvas().getWidth();
        double altura  = g.getCanvas().getHeight();

        Fala fala = falas.get(indice);

        Image caixaDialogo;
        if (fala.nome.equals("ADAM")) {
            caixaDialogo = caixaAdam;
        } else if (fala.nome.equals("KLAUS")) {
            caixaDialogo = caixaKlaus;
        } else {
            caixaDialogo = caixaIlza;
        }

        // caixa ocupa a faixa inferior da tela, na largura toda
        double caixaDialogoLargura = largura;
        double caixaDialogoAltura = altura * ALTURA_CAIXA;
        double x = 0;
        double y = altura - caixaDialogoAltura;

        g.drawImage(caixaDialogo, x, y, caixaDialogoLargura, caixaDialogoAltura);

        // texto
        Font fonteTexto = Font.font("Monospaced", 21);
        List<String> linhas = quebrarTexto(fala.texto, fonteTexto, caixaDialogoLargura * TEXTO_L);
        g.setFont(fonteTexto);
        g.setFill(Color.web("#3b2410"));
        double posicaoY = y + caixaDialogoAltura * TEXTO_Y;
        for (String linha : linhas) {
            g.fillText(linha, x + caixaDialogoLargura * TEXTO_X, posicaoY);
            posicaoY += 31;
        }

        // aviso
        String aviso = "E - CONTINUAR";
        Font fonteAviso = Font.font("Monospaced", FontWeight.BOLD, 16);
        Text medida = new Text(aviso);
        medida.setFont(fonteAviso);
        g.setFont(fonteAviso);
        g.setFill(Color.web("#7a4a1e"));
        g.fillText(aviso, x + caixaDialogoLargura - medida.getLayoutBounds().getWidth() - 120,
                y + caixaDialogoAltura * 0.90);
    }

    private List<String> quebrarTexto(String texto, Font fonte, double larguraMaxima) {
        List<String> linhas = new ArrayList<>();
        String linhaAtual = "";
        for (String palavra : texto.split(" ")) {
            //veririfca se a linha atual esta vazia, senao, usa o conteudo de palabra, caso constrito junta a linha atual a um espaço e palavra
            String teste = linhaAtual.isEmpty() ? palavra : linhaAtual + " " + palavra;
            Text medida = new Text(teste);
            medida.setFont(fonte);
            //pega as medidas do texto e sua largura, e ve se ele passou a largura maxima
            //como, tambem, verifica se o conteudo da linha atual é vazio
            if (medida.getLayoutBounds().getWidth() > larguraMaxima && !linhaAtual.isEmpty()) {
                linhas.add(linhaAtual);
                //começa uma nova linha com a palavra lida
                linhaAtual = palavra;
            } else {
                //se nao, a linha atual recebera teste
                linhaAtual = teste;
            }
        }
        //verifica se ainda há linha atual, se sim, adiciona na lista linhas
        //retorna a lista
        if (!linhaAtual.isEmpty()) linhas.add(linhaAtual);
        return linhas;
    }
    public Dialogo comCaixas(Image adam, Image klaus, Image ilza) {
        caixaAdam  = adam;
        caixaKlaus = klaus;
        caixaIlza  = ilza;
        return this;
    }
}
