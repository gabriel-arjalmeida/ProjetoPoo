package com.example.projetopoo.jogo;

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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Dialogo {
    private static final double LARGURA_CAIXA = 0.65;
    private final Map<String, Image> caixas = new HashMap<>();

    private static final double TEXTO_X = 0.32;
    private static final double TEXTO_Y = 0.50;
    private static final double TEXTO_L = 0.62;

    // o Gamaquilu é mais largo, então o texto dele começa mais à direita
    private static final double GAMA_TEXTO_X = 0.54;
    private static final double GAMA_TEXTO_L = 0.40;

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

        try (InputStreamReader leitor = new InputStreamReader(
                entrada, StandardCharsets.UTF_8)) {

            ArquivoDialogo arquivo = new Gson().fromJson(leitor, ArquivoDialogo.class);

            if (arquivo == null || arquivo.falas == null || arquivo.falas.isEmpty()) {
                throw new IllegalArgumentException(
                        "O arquivo " + caminho + " não possui falas!");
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

        if (indice < falas.size() - 1) {
            indice++;
        } else {
            terminou = true;
        }
    }

    public boolean terminou() {
        return terminou;
    }

    public void desenhar(GraphicsContext g, double larguraIgnorada,
                         double alturaIgnorada) {

        if (terminou || falas.isEmpty()) return;

        double largura = g.getCanvas().getWidth();
        double altura = g.getCanvas().getHeight();

        Fala fala = falas.get(indice);

        Image caixaDialogo = caixas.get(fala.nome);
        if (caixaDialogo == null) return;

        boolean gama = "Gamaquilu".equalsIgnoreCase(fala.nome);
        double textoX = gama ? GAMA_TEXTO_X : TEXTO_X;
        double textoL = gama ? GAMA_TEXTO_L : TEXTO_L;

        double caixaDialogoLargura = largura * LARGURA_CAIXA;
        double proporcao = caixaDialogo.getHeight() / caixaDialogo.getWidth();
        double caixaDialogoAltura = caixaDialogoLargura * proporcao;

        double x = (largura - caixaDialogoLargura) / 2;
        double y = altura - caixaDialogoAltura;

        g.drawImage(caixaDialogo, x, y, caixaDialogoLargura, caixaDialogoAltura);

        Font fonteTexto = Font.font("Monospaced", 19);

        List<String> linhas = quebrarTexto(fala.texto, fonteTexto, caixaDialogoLargura * textoL);

        g.setFont(fonteTexto);
        g.setFill(Color.web("#3b2410"));

        double posicaoY = y + caixaDialogoAltura * TEXTO_Y;

        for (String linha : linhas) {
            g.fillText(linha, x + caixaDialogoLargura * textoX, posicaoY);
            //espaçamento entre linhas
            posicaoY += 27;
        }

        String aviso = "E - CONTINUAR";

        Font fonteAviso = Font.font("Monospaced", FontWeight.BOLD, 15);

        Text medida = new Text(aviso);
        medida.setFont(fonteAviso);

        g.setFont(fonteAviso);
        g.setFill(Color.web("#7a4a1e"));

        g.fillText(aviso, x + caixaDialogoLargura - medida.getLayoutBounds().getWidth() - 100, y + caixaDialogoAltura * 0.90);
    }

    private List<String> quebrarTexto(String texto, Font fonte, double larguraMaxima) {

        List<String> linhas = new ArrayList<>();
        String linhaAtual = "";

        for (String palavra : texto.split(" ")) {
            String teste = linhaAtual.isEmpty()
                    ? palavra
                    : linhaAtual + " " + palavra;
            Text medida = new Text(teste);
            medida.setFont(fonte);
            if (medida.getLayoutBounds().getWidth() > larguraMaxima && !linhaAtual.isEmpty()) { //largura do texto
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

    public Dialogo comCaixa(String nome, Image caixa) {
        caixas.put(nome, caixa);
        return this;   // devolve o próprio Dialogo, para encadear várias chamadas
    }
}