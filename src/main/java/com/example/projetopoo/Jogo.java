package com.example.projetopoo;

import ClassesJogo.Entidades;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import ClassesJogo.Pocao;
import ClassesJogo.PocaoVida;
import java.util.ArrayList;

public class Jogo {

    private int largura;
    private int altura;
    private boolean cima, baixo, esquerda, direita;

    private Golem golem;
    private Klaus klaus;
    private Ilza ilza;
    private Cena cenario;
    private Adam adam;
    private Gamaquilu gamaquilu;
    private William william;
    private Mundo mundoBoss;
    //objetos de dialogo
    private Dialogo dialogoAdam;
    private Dialogo dialogoGamaquilu;
    private Dialogo dialogoWilliam;
    //
    private Image IMGKlaus;
    private Image IMGAdam;
    private Image IMGWlliam;
    private Image klausDialogo;
    private Image ilzaDialogo;
    private Image adamDialogo;
    private Image gamaquiluDialogo;
    private Image williamDialogo;

    private boolean conversando = false;
    private boolean ePressionado = false;
    private boolean conversouAdam = false;
    private boolean conversouGamaquilu = false;
    private boolean iniciarCutscene = false;
    private boolean qPressionado = false;

    private ArrayList<ObjetoJogo> objetos = new ArrayList<>();
    private ArrayList<Entidades> personagens = new ArrayList<>();

    private ArrayList<Pocao> inventario = new ArrayList<>();
    private ArrayList<Mundo> mundos = new ArrayList<>();
    private Mundo mundo;
    private Camera camera;
    private int numeroMundo = 1;
    private boolean portalLiberado = true;
    private static final double ADAM_MAPA_X = 1500, ADAM_MAPA_Y = 871;
    private static final double WILLIAM_MAPA_X = 1726, WILLIAM_MAPA_Y = 697;;

    private Dialogo dialogoAtual;


    private boolean espacoPressionado = false;
    private ArrayList<Ataque> ataques = new ArrayList<>();



    public void inicializar(int largura, int altura){
        //inicializar variaveis e objetos
        this.altura = altura;
        this.largura = largura;
        try{
            klausDialogo = new Image(getClass().getResourceAsStream("/imagens/KlausDialogo.png"));
            adamDialogo = new Image(getClass().getResourceAsStream("/imagens/AdamDialogo.png"));
            ilzaDialogo = new Image(getClass().getResourceAsStream("/imagens/IlzaDialogo.png"));
            gamaquiluDialogo = new Image(getClass().getResourceAsStream("/imagens/GamaquiluDialogo.png"));
            williamDialogo = new Image(getClass().getResourceAsStream("/imagens/WilliamDialogo.png"));
            IMGAdam = new Image(getClass().getResourceAsStream("/imagens/Adam_animations/standard/idle.png"));
            IMGWlliam = new Image(getClass().getResourceAsStream("/imagens/William_animations/standard/idle.png"));


        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        //ilza = new Ilza(50,50,1.2,1.2,20,20);

        try {
            IMGKlaus = new Image(getClass().getResourceAsStream("/imagens/Klaus_animations/standard/walk_fogo_128.png"));

        }catch(Exception k){
            System.out.println(k.getMessage());
        }
        //carregando mundos

        mundos.add(Mundo.carregar("/imagens/mundo1.json"));
        mundos.add(Mundo.carregar("/imagens/mundo2.json"));
        mundos.add(Mundo.carregar("/imagens/mundo3.json"));
        mundos.add(Mundo.carregar("/imagens/mundo4.json"));
        mundoBoss = Mundo.carregar("/imagens/Boss.json");

        mundo = mundos.get(0);
        camera = new Camera(mundo.getLargura(), mundo.getAltura());
        camera.setTamanhoTela(largura,altura);

        cenario = new Cena(0, 0, 1.4, 1.4, mundo.getLargura(), mundo.getAltura(),
                altura, largura, mundo.getMapa());
        klaus = new Klaus(890,560,6,3,128,128,altura,largura,30,100,IMGKlaus);
        posicionarKlaus(890, 560);
        personagens.add(klaus);

        adam = new Adam(ADAM_MAPA_X,ADAM_MAPA_Y,1.4,1.4,128,128,altura,largura,IMGAdam);

            william = new William(1726, 697, 1.4, 1.4, 128, 128, altura, largura, IMGWlliam);


        gamaquilu = new Gamaquilu(1415,431,1.4,1.4,200,200,altura,largura);

        golem = new GolemDeFogo(800, 750, altura, largura);

        dialogoAdam = Dialogo.carregar("/imagens/FalasCena2.json")
                .comCaixa("ADAM", adamDialogo)
                .comCaixa("KLAUS", klausDialogo)
                .comCaixa("ILZA", ilzaDialogo);

        dialogoGamaquilu = Dialogo.carregar("/imagens/FalasTaverna.json")
                .comCaixa("KLAUS", klausDialogo)
                .comCaixa("ILZA", ilzaDialogo)
                .comCaixa("GAMAQUILU", gamaquiluDialogo);
        dialogoWilliam = Dialogo.carregar("/imagens/FalasWilliam.json").comCaixa("KLAUS", klausDialogo)
                .comCaixa("ILZA", ilzaDialogo)
                .comCaixa("WILLIAM", williamDialogo);

        try {
            klaus.setIMGKlausEspada(new Image(getClass().getResourceAsStream("/imagens/Klaus_animations/custom/walkSword.png")));

            klaus.setIMGKlausAtacando(new Image(getClass().getResourceAsStream("/imagens/Klaus_animations/custom/slash_128.png")));

            klaus.setIMGKlausFogo(new Image(getClass().getResourceAsStream("/imagens/Klaus_animations/standard/spellcast.png")));
        } catch (Exception k) {
            System.out.println(k.getMessage());
        }

        /*
         Adiciona klaus e cenario em objetos.
        */
        objetos.add(cenario);
        objetos.add(klaus);
        objetos.add(adam);

        //objetos.add(ilza);


        /*
        Adiciona itens ao inventario
         */

        inventario.add(new PocaoVida());

    }


    public void atualizar() {

        // Guarda as posições antes de mover
        double kx = klaus.getX(), ky = klaus.getY();
        double cx = cenario.getX(), cy = cenario.getY();

    // Guarda a posição inicial de Adam
        double ax = adam.getX(), ay = adam.getY();

        //guarda a posição inicial do william antonio dias
        double wx = william.getX(), wy = william.getY();

        if (direita) {
            klaus.mover(Direcao.DIREITA);
            klaus.setDirecao(Direcao.DIREITA);

        } else if (esquerda) {
            klaus.mover(Direcao.ESQUERDA);
            klaus.setDirecao(Direcao.ESQUERDA);

        } else if (cima) {
            klaus.mover(Direcao.CIMA);
            klaus.setDirecao(Direcao.CIMA);

        } else if (baixo) {
            klaus.mover(Direcao.BAIXO);
            klaus.setDirecao(Direcao.BAIXO);
        }

    // Atualiza a câmera para manter Klaus centralizado
        double mundoX = klaus.getX() - cenario.getX();
        double mundoY = klaus.getY() - cenario.getY();

        camera.seguir(mundoX, mundoY, klaus.getLargura(), klaus.getAltura());

    // Aplica o deslocamento da câmera
        cenario.setX(camera.getX());
        cenario.setY(camera.getY());

        klaus.setX(mundoX + camera.getX());
        klaus.setY(mundoY + camera.getY());

    // Só anima se Klaus ou a cena realmente se moveram
        boolean andou = klaus.getX() != kx || klaus.getY() != ky
                || cenario.getX() != cx || cenario.getY() != cy;

        klaus.atualizarAnimacao(andou);
        adam.atualizarAnimacao();
        william.atualizarAnimacao();

    // Se houve colisão, desfaz o movimento
        if (colide()) {
            klaus.setX(kx);
            klaus.setY(ky);

            cenario.setX(cx);
            cenario.setY(cy);
        }

    // Adam acompanha o deslocamento final da cena
        if (numeroMundo == 1) {
            adam.acompanharCena(ax, ay, cx, cy, cenario);
        }
        if (numeroMundo == 2) {
            // centro do Klaus em coordenadas do MUNDO
            double alvoX = klaus.getX() + klaus.getLargura() / 2 - cenario.getX();
            double alvoY = klaus.getY() + klaus.getAltura() / 2 - cenario.getY();

            boolean andou2 = golem.perseguir(alvoX, alvoY);
            golem.acompanharCena(cenario);
            golem.atualizarAnimacao(andou2);
        }
        if (numeroMundo == 4){
            gamaquilu.acompanharCena(cenario);
        }
        if(numeroMundo == 3){
            william.acompanharCena(wx, wy, cx, cy, cenario);
        }

        if (portaisAbertos())  {
            Portal ativado = null;
            for (Portal p : mundo.getPortais()) {
                if (tocandoPortal(p)) {
                    ativado = p;
                    break;
                }
            }
            if (ativado == null) {
                portalLiberado = true;
            } else if (portalLiberado) {
                portalLiberado = false;
                entrarNoMundo(ativado.getDestino(), ativado.getSpawnX(), ativado.getSpawnY(), ativado.getDirecaodoSpawn());
            }
        }

        for (Ataque a : ataques) {
            a.atualizar();
        }
        if (numeroMundo == 2) {
            for (int i = ataques.size() - 1; i >= 0; i--) {
                Ataque a = ataques.get(i);
                if (golem.getVida() > 0
                        && a.colide(golem.getX(), golem.getY(), golem.getLargura(), golem.getAltura())) {

                    golem.receberAtaque(a.getTipo());
                    if (golem.getVida() == 0) golem.derrotar();
                    ataques.remove(i);        // o tiro some ao acertar
                }
            }

        }
        //remove os ataques se eles sairem da tela
        ataques.removeIf(Ataque::saiuDaTela);
    }
    public void desenhar(GraphicsContext g){

        /*
        Desenha a lista objetos(Klaus e cenario)
         */
        for (ObjetoJogo o : objetos){
            o.desenhar(g);
        }

        for (Ataque a : ataques) {
            a.desenhar(g);

            if(a.getTipo() == TipoAtaque.FOGO &&
                    golem instanceof GolemDeFogo
                    && numeroMundo == 2){
                ((GolemDeFogo) golem).desenharAviso(g);

            }

        }

        if(numeroMundo==3 && conversouGamaquilu){
            william.desenhar(g);
        }

        if (conversando) {
            dialogoAtual.desenhar(g, largura, altura);
        } else if (numeroMundo == 1 && estaPerto(adam, klaus, 150)) {
            adam.desenharAviso(g);
        } else if (numeroMundo == 4 && estaPerto(gamaquilu, klaus, 450)) {
            gamaquilu.desenharAviso(g);
        }else if (numeroMundo == 3 && estaPerto(william, klaus, 150)) {
            william.desenharAviso(g);
        }

    }


    private void usarPocao(int posicao){

        if (posicao < 0 || posicao >= inventario.size()) return;

        Pocao p = inventario.get(posicao);

        System.out.println(p.getNome());
        p.usar(klaus);
        mostrarStatus();
    }

    private void mostrarStatus(){
        // Serve somente para verificar a vida
        System.out.println("Vida: " + klaus.getVida());
    }

    public void teclaPressionada(KeyEvent e) {

        // durante a conversa, só o E funciona: passa para a próxima fala
        if (conversando) {
            if (e.getCode() == KeyCode.E && !ePressionado) {
                ePressionado = true;
                dialogoAtual.avancar();
                if (dialogoAtual.terminou()) {
                    if (dialogoAtual == dialogoWilliam) {
                        System.out.println("CONVERSA COM WILLIAM ACABOU!");
                        iniciarCutscene = true;
                    }

                    conversando = false;
                    dialogoAtual = null;
                }
            }
            return;
        }


        if (e.getCode() == KeyCode.W) cima = true;
        if (e.getCode() == KeyCode.S) baixo = true;
        if (e.getCode() == KeyCode.A) esquerda = true;
        if (e.getCode() == KeyCode.D) direita = true;

        if (e.getCode() == KeyCode.DIGIT1) usarPocao(0);
        if (e.getCode() == KeyCode.I) mostrarStatus();

        if (e.getCode() == KeyCode.E && numeroMundo == 1 && estaPerto(adam, klaus, 150)) {
            ePressionado = true;
            iniciarConversa(dialogoAdam);
            conversouAdam = true;
            return;
        }
        if (e.getCode() == KeyCode.E && numeroMundo == 4 && estaPerto(gamaquilu, klaus, 450)) {
            ePressionado = true;
            iniciarConversa(dialogoGamaquilu);
            conversouGamaquilu = true;
            return;
        }
        if (e.getCode() == KeyCode.E  && estaPerto(william, klaus, 150)) {
            ePressionado = true;
            iniciarConversa(dialogoWilliam);
            return;
        }

            if (e.getCode() == KeyCode.SPACE && !espacoPressionado) {
                espacoPressionado = true;

                switch (klaus.getModoAtaque()) {
                    case ESPADA:
                        klaus.iniciarAtaqueEspada();
                        break;
                    case FOGO:
                        atirar();
                        break;
                    case NORMAL:
                        break;
                }
            }

            if (e.getCode() == KeyCode.Q && !qPressionado) {
                qPressionado = true;
                klaus.trocarAtaque();
            }

        }


    public void teclaLiberada(KeyEvent e) {
        if (e.getCode() == KeyCode.W) cima = false;
        if (e.getCode() == KeyCode.S) baixo = false;
        if (e.getCode() == KeyCode.A) esquerda = false;
        if (e.getCode() == KeyCode.D) direita = false;

        if (e.getCode() == KeyCode.E) ePressionado = false;

        if (e.getCode() == KeyCode.SPACE) espacoPressionado = false;
        if (e.getCode() == KeyCode.Q) qPressionado = false;
    }

    public void atualizarDimensoes(double largura, double altura) {
        this.largura = (int) largura;
        this.altura = (int) altura;

        cenario.setLarguraTela(largura);
        cenario.setAlturaTela(altura);
        klaus.setLarguraTela(largura);
        klaus.setAlturaTela(altura);

        camera.setTamanhoTela(largura, altura);
    }

    public void iniciarBoss() {
        numeroMundo = 5;
        mundo = mundoBoss;

        cima = false;
        baixo = false;
        esquerda = false;
        direita = false;

        conversando = false;
        dialogoAtual = null;

        objetos.clear();
        objetos.add(cenario);
        objetos.add(klaus);

        ataques.clear();

        cenario.setMapa(mundoBoss.getMapa());
        cenario.setLargura(mundoBoss.getLargura());
        cenario.setAltura(mundoBoss.getAltura());

        camera = new Camera(mundoBoss.getLargura(), mundoBoss.getAltura());
        camera.setTamanhoTela(largura, altura);

        double spawnX = (mundoBoss.getLargura() - klaus.getLargura()) / 2;
        double spawnY = mundoBoss.getAltura() - klaus.getAltura() - 70;

        posicionarKlaus(spawnX, spawnY);

        klaus.setDirecao(Direcao.BAIXO);
    }

    public void atualizarBoss() {
        atualizar();
    }

    public void desenharBoss(GraphicsContext g) {
        desenhar(g);
    }

    public boolean usarInicioCutscene(){
        if (iniciarCutscene) {
            iniciarCutscene = false;
            return true;
        }
        return false;
    }

    private boolean colide() {
        // Hitbox só dos pés do Klaus para n bugar o sprite com as hitbox
        double pesX = klaus.getX() + klaus.getLargura() * 0.30;
        double pesY = klaus.getY() + klaus.getAltura()  * 0.78;
        double pesLargura = klaus.getLargura() * 0.40;
        double pesAltura  = klaus.getAltura()  * 0.20;

        double mundoX = pesX - cenario.getX();
        double mundoY = pesY - cenario.getY();

        if (mundoX < 0 || mundoY < 0 || mundoX + pesLargura > mundo.getLargura() || mundoY + pesAltura > mundo.getAltura()) {
            return true;
        }

        for (HitBox h : mundo.getHitboxes()) {
            if (h.colide(mundoX, mundoY, pesLargura, pesAltura)) {
                return true;
            }
        }
        if (!portaisAbertos()) {
            for (Portal p : mundo.getPortais()) {
                if (p.colide(mundoX, mundoY, pesLargura, pesAltura)) {
                    return true;
                }
            }
        }
        return false;
    }
    private boolean estaPerto(Movivel a, Movivel b, double distancia) {
        double ax = a.getX() + a.getLargura() / 2;
        double ay = a.getY() + a.getAltura() / 2;
        double bx = b.getX() + b.getLargura() / 2;
        double by = b.getY() + b.getAltura() / 2;
        return Math.hypot(ax - bx, ay - by) <= distancia;
    }
    private void iniciarConversa(Dialogo d) {
        cima = baixo = esquerda = direita = false;
        d.reiniciar();            // volta para a primeira fala
        dialogoAtual = d;
        conversando = true;
    }

    private boolean tocandoPortal(Portal p) {
        // mesma caixa dos pés do colide()
        double pesX = klaus.getX() + klaus.getLargura() * 0.30 - cenario.getX();
        double pesY = klaus.getY() + klaus.getAltura()  * 0.78 - cenario.getY();
        return p.colide(pesX, pesY, klaus.getLargura() * 0.40, klaus.getAltura() * 0.20);
    }

    private void entrarNoMundo(int numero, double spawnX, double spawnY, Direcao direcaodoSpawn) {
        if (numero < 1 || numero > mundos.size()) {
            System.out.println("O mundo " + numero + " ainda não existe");
            return;
        }
        numeroMundo = numero;
        mundo = mundos.get(numero - 1);

        camera = new Camera(mundo.getLargura(), mundo.getAltura());
        camera.setTamanhoTela(largura, altura);

        cenario.setMapa(mundo.getMapa());
        cenario.setLargura(mundo.getLargura());
        cenario.setAltura(mundo.getAltura());

        if (numero != 1) {
            objetos.remove(adam);
        } else if (!objetos.contains(adam)) {
            objetos.add(adam);
        }

        if (numero == 2){
            if (!objetos.contains(golem)) objetos.add(1, golem);
        } else {
            objetos.remove(golem);
        }

        posicionarKlaus(spawnX, spawnY);
        klaus.setDirecao(direcaodoSpawn != null ? direcaodoSpawn : Direcao.BAIXO);

        if (numero == 1) {
            adam.setX(ADAM_MAPA_X + cenario.getX());
            adam.setY(ADAM_MAPA_Y + cenario.getY());
        }

        if (numero == 2) {
            golem.acompanharCena(cenario);
        }
        //guarda as posições do willliam ao entrar no mundo
        if (numero == 3) {
            william.setX(WILLIAM_MAPA_X + cenario.getX());
            william.setY(WILLIAM_MAPA_Y + cenario.getY());

        }


        ataques.clear();
    }

    // coloca o Klaus numa posição do mapa, com a cena ajustada para ele aparecer na tela
    private void posicionarKlaus(double mx, double my) {
        camera.seguir(mx, my, klaus.getLargura(), klaus.getAltura());

        cenario.setX(camera.getX());
        cenario.setY(camera.getY());
        klaus.setX(mx + camera.getX());
        klaus.setY(my + camera.getY());
    }
    private void atirar() {
        //talvez mudar pois n é so o klaus que ataca
        Ataque tiro = klaus.atear();
        if (tiro != null) {          // null = recarregando ou com a espada
            ataques.add(tiro);
        }
    }
    private boolean portaisAbertos() {
        switch (numeroMundo) {
            case 1:  return conversouAdam;
            case 4:  return conversouGamaquilu;

            default: return true;
        }
    }




}