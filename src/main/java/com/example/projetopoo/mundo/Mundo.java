
package com.example.projetopoo.mundo;

import com.example.projetopoo.base.Direcao;
import com.google.gson.Gson;
import javafx.scene.image.Image;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Mundo {

    private static class HitBoxDados {
        double x, y, largura, altura;
    }

    private static class PortalDados {
        double x, y, largura, altura, spawnX, spawnY;
        int destino;
        Direcao direcaodoSpawn;
    }

    private static class Dados {
        String mapa;
        double largura, altura;
        List<HitBoxDados> hitboxes;
        List<PortalDados> portais;
    }

    private Image mapa;
    private double largura, altura;
    private final List<HitBox> hitboxes = new ArrayList<>();
    private final List<Portal> portais = new ArrayList<>();

    public static Mundo carregar(String caminhoJson) {
        InputStream entrada = Mundo.class.getResourceAsStream(caminhoJson);

        if (entrada == null) {
            throw new IllegalArgumentException("Arquivo não encontrado: " + caminhoJson);
        }

        try (InputStreamReader leitor = new InputStreamReader(entrada, StandardCharsets.UTF_8)) {

            Dados d = new Gson().fromJson(leitor, Dados.class);

            Mundo m = new Mundo();
            m.largura = d.largura;
            m.altura = d.altura;

            InputStream img = Mundo.class.getResourceAsStream(d.mapa);

            if (img == null) {
                throw new IllegalArgumentException("Imagem não encontrada: " + d.mapa);
            }

            m.mapa = new Image(img);

            if (m.mapa.getWidth() != d.largura || m.mapa.getHeight() != d.altura) {
                System.out.println("Aviso: " + d.mapa + " tem " + m.mapa.getWidth() + "x"
                        + m.mapa.getHeight() + " mas o JSON diz " + d.largura + "x" + d.altura);
            }

            if (d.hitboxes != null) {
                for (HitBoxDados h : d.hitboxes) {
                    m.hitboxes.add(new HitBox(
                            h.x, h.y, 0, 0,
                            h.largura, h.altura, 0, 0
                    ));
                }
            }

            if (d.portais != null) {
                for (PortalDados p : d.portais) {
                    m.portais.add(new Portal(
                            p.x, p.y, p.largura, p.altura,
                            p.destino, p.spawnX, p.spawnY, p.direcaodoSpawn
                    ));
                }
            }

            return m;

        } catch (IOException e) {
            throw new RuntimeException("Erro ao carregar " + caminhoJson, e);
        }
    }

    public Image getMapa() {
        return mapa;
    }

    public double getLargura() {
        return largura;
    }

    public double getAltura() {
        return altura;
    }

    public List<HitBox> getHitboxes() {
        return hitboxes;
    }

    public List<Portal> getPortais() {
        return portais;
    }
}
