package com.example.projetopoo;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

/**
 * Persistência do progresso em JSON.
 *
 * Robustez:
 *  - o arquivo fica na pasta do usuário, então não depende de onde o programa foi aberto;
 *  - grava primeiro num arquivo temporário e só depois troca pelo definitivo
 *    (se o programa cair no meio da gravação, o save antigo continua intacto);
 *  - guarda uma cópia de segurança (.bak) do último save válido;
 *  - ao carregar, valida os dados e, se o principal estiver corrompido, usa o backup.
 */
public class Salvamento {
    private static final Path PASTA = Paths.get(System.getProperty("user.home"), ".cronicas-de-noir");
    private static final Path ARQUIVO = PASTA.resolve("salvamento.json");
    private static final Path TEMPORARIO = PASTA.resolve("salvamento.json.tmp");
    private static final Path BACKUP = PASTA.resolve("salvamento.json.bak");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static class Dados {
        public int mundo;
        public double spawnX;
        public double spawnY;
        public String direcao;
        public double vidaKlaus;
        public double vidaIlza;
        public boolean conversouAdam;
        public boolean conversouGamaquilu;
        public boolean pocaoRecebida;
        public boolean pocaoUsada;
    }

    public static synchronized boolean salvar(Dados dados) {
        if (!valido(dados)) return false;
        try {
            Files.createDirectories(PASTA);
            byte[] bytes = GSON.toJson(dados).getBytes(StandardCharsets.UTF_8);
            Files.write(TEMPORARIO, bytes,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE, StandardOpenOption.SYNC);

            // só vira backup se o save atual estiver bom
            if (ler(ARQUIVO) != null) {
                Files.copy(ARQUIVO, BACKUP, StandardCopyOption.REPLACE_EXISTING);
            }
            trocar(TEMPORARIO, ARQUIVO);
            return true;
        } catch (IOException e) {
            System.out.println("Não foi possível salvar: " + e.getMessage());
            return false;
        }
    }

    public static synchronized Dados carregar() {
        Dados d = ler(ARQUIVO);
        if (d == null) d = ler(BACKUP);
        return d;
    }

    public static boolean existe() {
        return carregar() != null;
    }

    public static synchronized void apagar() {
        try {
            Files.deleteIfExists(ARQUIVO);
            Files.deleteIfExists(BACKUP);
            Files.deleteIfExists(TEMPORARIO);
        } catch (IOException e) {
            System.out.println("Não foi possível apagar o save: " + e.getMessage());
        }
    }

    private static void trocar(Path origem, Path destino) throws IOException {
        try {
            Files.move(origem, destino, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(origem, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static Dados ler(Path caminho) {
        try {
            if (!Files.exists(caminho)) return null;
            String json = new String(Files.readAllBytes(caminho), StandardCharsets.UTF_8);
            Dados d = GSON.fromJson(json, Dados.class);
            return valido(d) ? d : null;
        } catch (IOException | JsonParseException e) {
            return null; // arquivo ilegível ou corrompido
        }
    }

    private static boolean valido(Dados d) {
        if (d == null) return false;
        if (d.mundo < 1 || d.mundo > 5) return false;
        if (!Double.isFinite(d.spawnX) || !Double.isFinite(d.spawnY)) return false;
        if (!Double.isFinite(d.vidaKlaus) || !Double.isFinite(d.vidaIlza)) return false;
        if (d.direcao == null) return false;
        try {
            Direcao.valueOf(d.direcao);
        } catch (IllegalArgumentException e) {
            return false;
        }
        return true;
    }
}
