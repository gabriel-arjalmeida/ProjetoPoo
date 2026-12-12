package com.example.projetopoo;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Salvamento {
    private static final Path ARQUIVO = Paths.get("salvamento.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static class Dados {
        public int mundo;
        public double spawnX;
        public double spawnY;
        public String direcao;
        public double vidaKlaus;
        public double vidaIlza;
    }

    public static void salvar(Dados dados) {
        try {
            Files.write(ARQUIVO, GSON.toJson(dados).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            System.out.println("Não foi possível salvar: " + e.getMessage());
        }
    }

    public static Dados carregar() {
        try {
            String json = new String(Files.readAllBytes(ARQUIVO), StandardCharsets.UTF_8);
            return GSON.fromJson(json, Dados.class);
        } catch (IOException e) {
            return null;
        }
    }
}