package com.example.projetopoo.jogo;

import ClassesJogo.Entidades;
import com.example.projetopoo.base.Direcao;
import com.example.projetopoo.base.Movivel;
import com.example.projetopoo.base.ObjetoJogo;
import com.example.projetopoo.entidades.Ilza;
import com.example.projetopoo.entidades.Klaus;
import com.example.projetopoo.entidades.Personagem;
import com.example.projetopoo.entidades.golems.Golem;
import com.example.projetopoo.entidades.golems.GolemDeFogo;
import com.example.projetopoo.entidades.golems.GolemDeGelo;
import com.example.projetopoo.entidades.itens.Ataque;
import com.example.projetopoo.entidades.npcs.Adam;
import com.example.projetopoo.entidades.npcs.Gamaquilu;
import com.example.projetopoo.entidades.npcs.William;
import com.example.projetopoo.mundo.*;
import com.example.projetopoo.persistencia.Salvamento;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import com.example.projetopoo.audio.GerenciadorAudio;

import ClassesJogo.Pocao;

import java.util.ArrayList;

public class Jogo {

    private int largura;
    private int altura;
    private boolean cima, baixo, esquerda, direita;

    private Golem golem;
    private Golem golemGelo; // golem da area do Boss (mundo 5)
    private Klaus klaus;
    private Ilza ilza;
    private boolean cimaIlza, baixoIlza, esquerdaIlza, direitaIlza;
    private boolean rPressionado = false;
    private boolean espacoIlzaPressionado = false;
    private boolean MPressionado = false;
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
    private Image IMGIlza;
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
    private boolean williamAtivo = false;

    private ArrayList<ObjetoJogo> objetos = new ArrayList<>();
    private ArrayList<Entidades> personagens = new ArrayList<>();

    private ArrayList<Pocao> inventario = new ArrayList<>();
    private boolean pocaoRecebida = false;  // Gamaquilu já entregou a poção
    private boolean pocaoUsada = false;     // o buff já foi aplicado
    private String mensagem = null;         // aviso rápido no topo da tela
    private int mensagemFrames = 0;
    private ArrayList<Mundo> mundos = new ArrayList<>();
    private Mundo mundo;
    private Camera camera;
    private int numeroMundo = 1;
    private static final double VIDA_INICIAL = 150;
    private boolean portalLiberado = true;

    // último checkpoint (entrada do mundo atual), guardado em memória e no arquivo
    private int cpMundo = 1;
    private double cpX = 890, cpY = 560;
    private Direcao cpDirecao = Direcao.BAIXO;
    private static final double ADAM_MAPA_X = 1500, ADAM_MAPA_Y = 871;
    private static final double WILLIAM_MAPA_X = 1726, WILLIAM_MAPA_Y = 697;;

    private Dialogo dialogoAtual;

    private GerenciadorAudio audio;

    private ArrayList<Ataque> ataques = new ArrayList<>();

    public int getNumeroMundo() {
        return numeroMundo;
    }

    public void setAudio(GerenciadorAudio audio) {
        this.audio = audio;
    }

    public void inicializar(int largura, int altura){
        //inicializar variaveis e objetos
        this.altura = altura;
        this.largura = largura;
        try{
            klausDialogo = new Image(getClass().getResourceAsStream("/imagens/dialogos/KlausDialogo.png"));
            adamDialogo = new Image(getClass().getResourceAsStream("/imagens/dialogos/AdamDialogo.png"));
            ilzaDialogo = new Image(getClass().getResourceAsStream("/imagens/dialogos/IlzaDialogo.png"));
            gamaquiluDialogo = new Image(getClass().getResourceAsStream("/imagens/dialogos/GamaquiluDialogo.png"));
            williamDialogo = new Image(getClass().getResourceAsStream("/imagens/dialogos/WilliamDialogo.png"));
            IMGAdam = new Image(getClass().getResourceAsStream("/imagens/animations/Adam_animations/standard/idle.png"));
            IMGWlliam = new Image(getClass().getResourceAsStream("/imagens/animations/William_animations/standard/idle.png"));


        } catch (Exception e) {
            System.out.println(
                    e.getMessage()
            );
        }

        //ilza = new Ilza(50,50,1.2,1.2,20,20);

        try {
            IMGKlaus = new Image(getClass().getResourceAsStream("/imagens/animations/Klaus_animations/standard/walk_fogo_128.png"));
            IMGIlza = new Image(getClass().getResourceAsStream("/imagens/animations/Ilza-animations/custom/walk_128.png"));
        }catch(Exception k){
            System.out.println(k.getMessage());
        }
        //carregando mundos
        try {
            mundos.add(Mundo.carregar("/imagens/mapas/mundo1.json"));
            mundos.add(Mundo.carregar("/imagens/mapas/mundo2.json"));
            mundos.add(Mundo.carregar("/imagens/mapas/mundo3.json"));
            mundos.add(Mundo.carregar("/imagens/mapas/mundo4.json"));
            mundoBoss = Mundo.carregar("/imagens/mapas/Boss.json");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        mundo = mundos.get(0);
        camera = new Camera(mundo.getLargura(), mundo.getAltura());
        camera.setTamanhoTela(largura,altura);

        cenario = new Cena(0, 0, 1.4, 1.4, mundo.getLargura(), mundo.getAltura(),
                altura, largura, mundo.getMapa());
        klaus = new Klaus(890,560,6,3,128,128,altura,largura,150,150,IMGKlaus);
        //ilza sera instanciada com as animações do klaus
        ilza = new Ilza(
                1050, 560,
                6, 3,
                128, 128,
                altura, largura,
                150, 150,
                IMGIlza
        );

        posicionarPersonagens(890, 560);
        personagens.add(klaus);
        definirCheckpoint(1, 890, 560, Direcao.BAIXO); // só em memória: não apaga um save existente


        adam = new Adam(ADAM_MAPA_X,ADAM_MAPA_Y,1.4,1.4,128,128,altura,largura,IMGAdam);

        william = new William(1726, 697, 1.4, 1.4, 128, 128, altura, largura, IMGWlliam);


        gamaquilu = new Gamaquilu(1415,431,1.4,1.4,200,200,altura,largura);

        golem = new GolemDeFogo(800, 750, altura, largura);
        golemGelo = new GolemDeGelo(1340, 600, altura, largura); // area do Boss (coordenadas do MUNDO)
        try {
            dialogoAdam = Dialogo.carregar("/imagens/dialogos/FalasCena2.json")
                    .comCaixa("ADAM", adamDialogo)
                    .comCaixa("KLAUS", klausDialogo)
                    .comCaixa("ILZA", ilzaDialogo);

            dialogoGamaquilu = Dialogo.carregar("/imagens/dialogos/FalasTaverna.json")
                    .comCaixa("KLAUS", klausDialogo)
                    .comCaixa("ILZA", ilzaDialogo)
                    .comCaixa("GAMAQUILU", gamaquiluDialogo);
            dialogoWilliam = Dialogo.carregar("/imagens/dialogos/FalasWilliam.json").comCaixa("KLAUS", klausDialogo)
                    .comCaixa("ILZA", ilzaDialogo)
                    .comCaixa("WILLIAM", williamDialogo);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        try {
            klaus.setIMGKlausEspada(new Image(getClass().getResourceAsStream("/imagens/animations/Klaus_animations/custom/walkSword.png")));

            klaus.setIMGKlausAtacando(new Image(getClass().getResourceAsStream("/imagens/animations/Klaus_animations/custom/slash_128.png")));

            klaus.setIMGKlausFogo(new Image(getClass().getResourceAsStream("/imagens/animations/Klaus_animations/standard/walk_fogo_128.png")));
            //
            ilza.setIMGIlzaArco(new Image(getClass().getResourceAsStream("/imagens/animations/Ilza-animations/standard/walk_128_arco.png")));



            ilza.setIMGIlzaAtacando(new Image(getClass().getResourceAsStream("/imagens/animations/Ilza-animations/standard/shoot.png")));



            ilza.setIMGIlzaGelo((new Image(getClass().getResourceAsStream("/imagens/animations/Ilza-animations/standard/spellcast.png"))));



        } catch (Exception k) {
            System.out.println(k.getMessage());
        }

        /*
         Adiciona klaus e cenario em objetos.
        */
        objetos.add(cenario);
        objetos.add(klaus);
        objetos.add(adam);
        objetos.add(ilza);

        //objetos.add(ilza);


        /*
        Adiciona itens ao inventario
         */



    }


    public void atualizar() {
        if (mensagemFrames > 0) mensagemFrames--;

        // Guarda as posições antes de mover
        double kx = klaus.getX(), ky = klaus.getY();
        double cx = cenario.getX(), cy = cenario.getY();


        // Guarda a posição inicial de Adam
        double ax = adam.getX(), ay = adam.getY();

        //guarda a posição inicial do william antonio dias
        double wx = william.getX(), wy = william.getY();
        // Guarda a posição inicial da Ilza
        double ix = ilza.getX(), iy = ilza.getY();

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

        //verifica as colisoes do klaus
        if (colide(klaus)) {
            klaus.setX(kx);
            klaus.setY(ky);
        }

// Movimentação da Ilza pelas setas
        if (direitaIlza) {
            ilza.mover(Direcao.DIREITA);
            ilza.setDirecao(Direcao.DIREITA);

        } else if (esquerdaIlza) {
            ilza.mover(Direcao.ESQUERDA);
            ilza.setDirecao(Direcao.ESQUERDA);

        } else if (cimaIlza) {
            ilza.mover(Direcao.CIMA);
            ilza.setDirecao(Direcao.CIMA);

        } else if (baixoIlza) {
            ilza.mover(Direcao.BAIXO);
            ilza.setDirecao(Direcao.BAIXO);
        }
        // Verifica colisão da Ilza
        if (colide(ilza)) {
            ilza.setX(ix);
            ilza.setY(iy);
        }
        // Guarda se os personagens realmente se moveram
        boolean andouKlaus = klaus.getX() != kx || klaus.getY() != ky;
        boolean andouIlza = ilza.getX() != ix || ilza.getY() != iy;

        if (audio != null) {
            if (andouKlaus || andouIlza) {
                if (numeroMundo == 1 || numeroMundo == 3) {
                    audio.tocarEfeitoContinuo("passosGrama");
                    audio.pararEfeitoContinuo("passosPedra");
                    audio.pararEfeitoContinuo("passosMadeira");
                    audio.pararEfeitoContinuo("passosNeve");

                } else if (numeroMundo == 2) {
                    audio.tocarEfeitoContinuo("passosPedra");
                    audio.pararEfeitoContinuo("passosGrama");
                    audio.pararEfeitoContinuo("passosMadeira");
                    audio.pararEfeitoContinuo("passosNeve");

                } else if (numeroMundo == 4) {
                    audio.tocarEfeitoContinuo("passosMadeira");
                    audio.pararEfeitoContinuo("passosGrama");
                    audio.pararEfeitoContinuo("passosPedra");
                    audio.pararEfeitoContinuo("passosNeve");

                } else if (numeroMundo == 5) {
                    audio.tocarEfeitoContinuo("passosNeve");
                    audio.pararEfeitoContinuo("passosGrama");
                    audio.pararEfeitoContinuo("passosPedra");
                    audio.pararEfeitoContinuo("passosMadeira");
                } else {
                    audio.pararEfeitoContinuo("passosGrama");
                    audio.pararEfeitoContinuo("passosPedra");
                    audio.pararEfeitoContinuo("passosMadeira");
                    audio.pararEfeitoContinuo("passosNeve");
                }
            } else {
                audio.pararEfeitoContinuo("passosGrama");
                audio.pararEfeitoContinuo("passosPedra");
                audio.pararEfeitoContinuo("passosMadeira");
                audio.pararEfeitoContinuo("passosNeve");
            }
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

        // Ilza acompanha o deslocamento da câmera
        ilza.setX(ilza.getX() + camera.getX() - cx);
        ilza.setY(ilza.getY() + camera.getY() - cy);
        // Só anima se Klaus ou a cena realmente se moveram
        boolean andou = klaus.getX() != kx || klaus.getY() != ky
                || cenario.getX() != cx || cenario.getY() != cy;

        klaus.atualizarAnimacao(andouKlaus);
        ilza.atualizarAnimacao(andouIlza);
        adam.atualizarAnimacao();
        william.atualizarAnimacao();



        // Adam acompanha o deslocamento final da cena
        if (numeroMundo == 1) {
            adam.acompanharCena(ax, ay, cx, cy, cenario);
        }
        Golem golemDoMundo = golemAtual();
        if (golemDoMundo != null) {
            // centro do Klaus em coordenadas do MUNDO
            double alvoX = klaus.getX() + klaus.getLargura() / 2 - cenario.getX();
            double alvoY = klaus.getY() + klaus.getAltura() / 2 - cenario.getY();

            boolean andou2 = golemDoMundo.perseguir(alvoX, alvoY);

            double ilzaX = ilza.getX() + ilza.getLargura() / 2 - cenario.getX();
            double ilzaY = ilza.getY() + ilza.getAltura() / 2 - cenario.getY();

            boolean klausNoAlcance = golemDoMundo.noAlcance(alvoX, alvoY);
            boolean ilzaNoAlcance = golemDoMundo.noAlcance(ilzaX, ilzaY);

            if (golemDoMundo.podeIniciarAtaque() && (klausNoAlcance || ilzaNoAlcance)) {
                golemDoMundo.iniciarAtaque();
            }
            if (golemDoMundo.impactou()) {
                if (klausNoAlcance) {
                    int vidaAntes = (int) klaus.getVida();

                    golemDoMundo.atacar(klaus);

                    if (klaus.getVida() < vidaAntes && audio != null) {
                        audio.tocarEfeito("klausFerido");
                    }
                }

                if (ilzaNoAlcance) {
                    int vidaAntes = (int) ilza.getVida();

                    golemDoMundo.atacar(ilza);

                    if (ilza.getVida() < vidaAntes && audio != null) {
                        audio.tocarEfeito("ilzaFerida");
                    }
                }
            }

            golemDoMundo.acompanharCena(cenario);
            golemDoMundo.atualizarAnimacao(andou2 || golemDoMundo.isAtacando());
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
                if (tocandoPortal(p,klaus)|| tocandoPortal(p, ilza)) {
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
        if (golemDoMundo != null) {
            for (int i = ataques.size() - 1; i >= 0; i--) {
                Ataque a = ataques.get(i);
                if (golemDoMundo.getVida() > 0
                        && a.colide(
                        golemDoMundo.getX(),
                        golemDoMundo.getY(),
                        golemDoMundo.getLargura(),
                        golemDoMundo.getAltura())) {

                    int vidaAntes = (int) golemDoMundo.getVida();

                    a.aplicarEm(golemDoMundo);

                    if (golemDoMundo.getVida() < vidaAntes && audio != null) {
                        audio.tocarEfeito("golemFerido");
                    }

                    if (golemDoMundo.getVida() == 0) {
                        golemDoMundo.derrotar();
                    }

                    ataques.remove(i);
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

        desenharBarraDeVida(g, klaus, 30);
        desenharBarraDeVida(g, ilza, 30);
        Golem golemDaTela = golemAtual();
        if (golemDaTela != null && !golemDaTela.isDerrotado()) {
            desenharBarraDeVida(g, golemDaTela, 30);
        }

        for (Ataque a : ataques) {
            a.desenhar(g);

            if(a.isFogo() &&
                    golem instanceof GolemDeFogo
                    && numeroMundo == 2){
                ((GolemDeFogo) golem).desenharAviso(g);

            }

        }

        if (numeroMundo == 3 && williamAtivo) {
            william.desenhar(g);
        }

        if (conversando) {
            dialogoAtual.desenhar(g, largura, altura);
        } else if (numeroMundo == 1 &&
                (estaPerto(adam, klaus, 150) || estaPerto(adam, ilza, 150))) {
            adam.desenharAviso(g);

        } else if (numeroMundo == 4 &&
                (estaPerto(gamaquilu, klaus, 450) || estaPerto(gamaquilu, ilza, 450))) {
            gamaquilu.desenharAviso(g);

        } else if (numeroMundo == 3 && williamAtivo &&
                (estaPerto(william, klaus, 150) || estaPerto(william, ilza, 150))) {
            william.desenharAviso(g);
        }

        desenharAvisosPocao(g);
    }


    // basta um dos dois morrer para dar game over
    public boolean fimDeJogo() {
        return klaus.getVida() <= 0 || ilza.getVida() <= 0;
    }

    public boolean venceu() {
        return numeroMundo == 5 && golemGelo.derrotadoHa(2_000_000_000L);
    }

    public boolean estaNoBoss() {
        return numeroMundo == 5;
    }

    private void definirCheckpoint(int mundoSalvo, double spawnX, double spawnY, Direcao direcaoSpawn) {
        cpMundo = mundoSalvo;
        cpX = spawnX;
        cpY = spawnY;
        cpDirecao = direcaoSpawn != null ? direcaoSpawn : Direcao.BAIXO;
    }

    private void salvarCheckpoint(int mundoSalvo, double spawnX, double spawnY, Direcao direcaoSpawn) {
        definirCheckpoint(mundoSalvo, spawnX, spawnY, direcaoSpawn);
        persistir();
    }

    // monta os dados a partir do estado atual do jogo
    private Salvamento.Dados dadosAtuais() {
        Salvamento.Dados d = new Salvamento.Dados();
        d.mundo = cpMundo;
        d.spawnX = cpX;
        d.spawnY = cpY;
        d.direcao = cpDirecao.name();
        // quem está morto volta com a vida cheia, então nunca gravamos vida 0
        d.vidaKlaus = klaus.getVida() <= 0 ? klaus.getVidaMaxima() : klaus.getVida();
        d.vidaIlza = ilza.getVida() <= 0 ? ilza.getVidaMaxima() : ilza.getVida();
        d.conversouAdam = conversouAdam;
        d.conversouGamaquilu = conversouGamaquilu;
        d.pocaoRecebida = pocaoRecebida;
        d.pocaoUsada = pocaoUsada;
        return d;
    }

    //grava o processo do arquivo
    public void persistir() {
        Salvamento.salvar(dadosAtuais());
    }

    //carrega o save do arquivo
    public boolean continuarDoSalvamento() {
        Salvamento.Dados d = Salvamento.carregar();
        if (d == null) return false;
        restaurar(d, true);
        return true;
    }


    //demais de morrer, volta pro inicio da fase
    public void reiniciarNoCheckpoint() {
        restaurar(dadosAtuais(), false);
    }

    private void restaurar(Salvamento.Dados d, boolean usarVidaSalva) {
        soltarTeclas();
        portalLiberado = false;
        ataques.clear();
        conversando = false;
        dialogoAtual = null;
        conversouAdam |= d.conversouAdam;
        conversouGamaquilu |= d.conversouGamaquilu;

        Direcao dir = Direcao.valueOf(d.direcao);

        if (d.mundo == 5) {
            objetos.remove(golemGelo);
            golemGelo = new GolemDeGelo(1340, 600, altura, largura);
            iniciarBoss();
        } else {
            if (d.mundo == 2) {
                objetos.remove(golem);
                golem = new GolemDeFogo(800, 750, altura, largura);
            }
            entrarNoMundo(d.mundo, d.spawnX, d.spawnY, dir);
        }

        // poção: ao abrir um save, devolve a poção (ou o buff já usado) antes de acertar as vidas
        if (d.pocaoRecebida && !pocaoRecebida) {
            pocaoRecebida = true;
            if (!d.pocaoUsada) inventario.add(criarPocao());
        }
        if (d.pocaoUsada && !pocaoUsada) {
            pocaoUsada = true;
            criarPocao().usar(klaus, ilza);
        }

        klaus.setVida(vidaRestaurada(usarVidaSalva, d.vidaKlaus, klaus));
        ilza.setVida(vidaRestaurada(usarVidaSalva, d.vidaIlza, ilza));
        persistir();
    }

    // sem save (ou depois do game over): vida cheia, já contando o bônus da poção
    private double vidaRestaurada(boolean usarVidaSalva, double salva, Personagem p) {
        return (usarVidaSalva && salva > 0) ? Math.min(salva, p.getVidaMaxima()) : p.getVidaMaxima();
    }

    //solta as teclas apos reinicias

    public void soltarTeclas() {
        cima = baixo = esquerda = direita = false;
        cimaIlza = baixoIlza = esquerdaIlza = direitaIlza = false;

        ePressionado = false;
        rPressionado = false;
        espacoIlzaPressionado = false;
        qPressionado = false;
        MPressionado = false;
    }


    private void desenharBarraDeVida(GraphicsContext g, Entidades e, double margemTopo) {
        double larguraBarra = Math.min(e.getLargura(), 120);
        double alturaBarra = 10;
        double x = e.getX() + (e.getLargura() - larguraBarra) / 2;
        double y = e.getY() - margemTopo;
        double proporcao = Math.max(0, Math.min(1, e.getVida() / e.getVidaMaxima()));

        g.save();
        g.setFill(Color.DARKRED);
        g.fillRect(x, y, larguraBarra, alturaBarra);
        g.setFill(Color.LIMEGREEN);
        g.fillRect(x, y, larguraBarra * proporcao, alturaBarra);
        g.setStroke(Color.BLACK);
        g.strokeRect(x, y, larguraBarra, alturaBarra);
        g.setFill(Color.WHITE);
        g.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        g.setTextAlign(TextAlignment.CENTER);
        g.fillText((int) e.getVida() + "/" + (int) e.getVidaMaxima(), x + larguraBarra / 2, y - 4);
        g.restore();
    }

    private Pocao criarPocao() {
        return new Pocao("Poção de Fortalecimento", "Aumenta a vida e o dano de Klaus e Ilza");
    }

    // o Gamaquilu entrega a poção no fim da primeira conversa
    private void receberPocao() {
        if (pocaoRecebida) return;
        pocaoRecebida = true;
        inventario.add(criarPocao());
        mostrarMensagem("Gamaquilu te deu uma poção! Aperte T para usar");
        persistir();
    }

    // T: usa a poção, e os dois ganham vida máxima e dano
    private void usarPocao(int posicao) {
        if (posicao < 0 || posicao >= inventario.size()) return;

        Pocao p = inventario.remove(posicao);
        p.usar(klaus, ilza);

        if (audio != null) {
            audio.tocarEfeito("pocao");
        }

        pocaoUsada = true;
        mostrarMensagem("Poção usada! Vida e dano de Klaus e Ilza aumentaram");
        persistir();
    }

    private void mostrarMensagem(String texto) {
        mensagem = texto;
        mensagemFrames = 300; // ~5 segundos a 60 fps; só conta com o jogo rodando (não avança no pause)
    }

    private void desenharAvisosPocao(GraphicsContext g) {
        g.save();
        g.setTextAlign(TextAlignment.CENTER);

        if (mensagemFrames > 0 && mensagem != null) {
            g.setFont(Font.font("Arial", FontWeight.BOLD, 26));
            double w = mensagem.length() * 14 + 40;
            double x = largura / 2.0 - w / 2;
            g.setFill(Color.rgb(0, 0, 0, 0.8));
            g.fillRoundRect(x, 30, w, 50, 14, 14);
            g.setStroke(Color.rgb(235, 200, 130));
            g.setLineWidth(2);
            g.strokeRoundRect(x, 30, w, 50, 14, 14);
            g.setFill(Color.WHITE);
            g.fillText(mensagem, largura / 2.0, 64);
        }

        if (!inventario.isEmpty()) {
            Pocao p = inventario.get(0);

            // ícone da poção no canto superior esquerdo (posição na tela)
            p.setX(20);
            p.setY(20);
            p.desenhar(g);

            // a caixa com a dica fica ao lado do ícone
            double caixaX = 20 + p.getLargura() + 10;
            g.setFont(Font.font("Arial", FontWeight.BOLD, 20));
            String dica = "[T] Usar " + p.getNome();
            g.setFill(Color.rgb(0, 0, 0, 0.8));
            g.fillRoundRect(caixaX, 24, dica.length() * 11 + 30, 40, 12, 12);
            g.setFill(Color.WHITE);
            g.setTextAlign(TextAlignment.LEFT);
            g.fillText(dica, caixaX + 15, 51);
        }
        g.restore();
    }

    private void mostrarStatus(){
        // Serve somente para verificar a vida
        System.out.println("Vida: " + klaus.getVida());
    }


    public void teclaPressionada(KeyEvent e) {

        // Durante a conversa, só o E funciona
        if (conversando) {
            if (e.getCode() == KeyCode.E && !ePressionado) {
                ePressionado = true;
                dialogoAtual.avancar();

                if (dialogoAtual.terminou()) {
                    if (dialogoAtual == dialogoWilliam) {
                        iniciarCutscene = true;
                    }

                    if (dialogoAtual == dialogoGamaquilu) {
                        receberPocao();
                    }

                    conversando = false;
                    dialogoAtual = null;
                }
            }
            return;
        }

        // Movimentação do Klaus
        if (e.getCode() == KeyCode.W) cima = true;
        if (e.getCode() == KeyCode.S) baixo = true;
        if (e.getCode() == KeyCode.A) esquerda = true;
        if (e.getCode() == KeyCode.D) direita = true;

        // Movimentação da Ilza
        if (e.getCode() == KeyCode.UP) cimaIlza = true;
        if (e.getCode() == KeyCode.DOWN) baixoIlza = true;
        if (e.getCode() == KeyCode.LEFT) esquerdaIlza = true;
        if (e.getCode() == KeyCode.RIGHT) direitaIlza = true;

        if (e.getCode() == KeyCode.T) usarPocao(0);
        if (e.getCode() == KeyCode.I) mostrarStatus();

        // Conversa com Adam
        if (e.getCode() == KeyCode.E && numeroMundo == 1 &&
                (estaPerto(adam, klaus, 150) || estaPerto(adam, ilza, 150))) {
            ePressionado = true;
            iniciarConversa(dialogoAdam);
            conversouAdam = true;
            persistir();
            return;
        }

        // Conversa com Gamaquilu
        if (e.getCode() == KeyCode.E && numeroMundo == 4 &&
                (estaPerto(gamaquilu, klaus, 450) || estaPerto(gamaquilu, ilza, 450))) {
            ePressionado = true;
            iniciarConversa(dialogoGamaquilu);
            conversouGamaquilu = true;
            persistir();
            return;
        }

        // Conversa com William
        if (e.getCode() == KeyCode.E && numeroMundo == 3 && williamAtivo &&
                (estaPerto(william, klaus, 150) || estaPerto(william, ilza, 150))) {
            ePressionado = true;
            iniciarConversa(dialogoWilliam);
            return;
        }

        // Ataque do Klaus: R
        if (e.getCode() == KeyCode.R && !rPressionado) {
            rPressionado = true;

            switch (klaus.getModoAtaque()) {
                case ESPADA:
                    if (klaus.iniciarAtaqueEspada()) {
                        if (audio != null) {
                            audio.tocarEfeito("espada");
                        }

                        golpearComEspada();
                    }
                    break;

                case FOGO:
                    atirar(klaus);
                    break;

                case NORMAL:
                    break;
            }
        }

        // Ataque da Ilza: ESPAÇO
        if (e.getCode() == KeyCode.SPACE && !espacoIlzaPressionado) {
            espacoIlzaPressionado = true;

            switch (ilza.getModoAtaque()) {
                case ARCO:
                case GELO:
                    atirar(ilza);
                    break;

                case NORMAL:
                    break;
            }
        }

        // Trocar poder da Ilza
        if (e.getCode() == KeyCode.M && !MPressionado) {
            MPressionado = true;
            ilza.trocarAtaque();

            if (audio != null) {
                audio.tocarEfeito("estado");
            }
        }

        // Trocar poder do Klaus
        if (e.getCode() == KeyCode.Q && !qPressionado) {
            qPressionado = true;
            klaus.trocarAtaque();

            if (audio != null) {
                audio.tocarEfeito("estado");
            }
        }
    }


    private void golpearComEspada() {
        Golem alvo = golemAtual();

        // area da espada na frente do Klaus em coordenadas de TELA e nao de MUNDO
        double cx = klaus.getX() + klaus.getLargura() / 2;
        double cy = klaus.getY() + klaus.getAltura() / 2;
        double alcance = 110;
        double meia = 60;

        double x, y, w, h;
        switch (klaus.getDirecao()) {
            case DIREITA:
                x = cx;           y = cy - meia;    w = alcance;     h = meia * 2; break;
            case ESQUERDA:
                x = cx - alcance; y = cy - meia;    w = alcance;     h = meia * 2; break;
            case CIMA:
                x = cx - meia;    y = cy - alcance; w = meia * 2;    h = alcance;  break;
            default:
                x = cx - meia;    y = cy;           w = meia * 2;    h = alcance;  break;
        }

        // o golem usa coordenadas do MUNDO ent n precisa do deslocamento da camera
        if (alvo != null && !alvo.isDerrotado()
                && alvo.foiAtingido(
                x - cenario.getX(),
                y - cenario.getY(),
                w,
                h)) {

            int vidaAntes = (int) alvo.getVida();

            alvo.receberDano(klaus.getDanoEspada());

            if (alvo.getVida() < vidaAntes && audio != null) {
                audio.tocarEfeito("golemFerido");
            }

            if (alvo.getVida() == 0) {
                alvo.derrotar();
            }
        }
    }



    public void teclaLiberada(KeyEvent e) {
        if (e.getCode() == KeyCode.W) cima = false;
        if (e.getCode() == KeyCode.S) baixo = false;
        if (e.getCode() == KeyCode.A) esquerda = false;
        if (e.getCode() == KeyCode.D) direita = false;

        if (e.getCode() == KeyCode.E) ePressionado = false;

        // Liberar ataque dos personagens
        if (e.getCode() == KeyCode.R) rPressionado = false;
        if (e.getCode() == KeyCode.SPACE) espacoIlzaPressionado = false;

        // Movimentação da Ilza
        if (e.getCode() == KeyCode.UP) cimaIlza = false;
        if (e.getCode() == KeyCode.DOWN) baixoIlza = false;
        if (e.getCode() == KeyCode.LEFT) esquerdaIlza = false;
        if (e.getCode() == KeyCode.RIGHT) direitaIlza = false;

        if (e.getCode() == KeyCode.Q) qPressionado = false;
        if (e.getCode() == KeyCode.M) MPressionado = false;
    }


    public void atualizarDimensoes(double largura, double altura) {
        this.largura = (int) largura;
        this.altura = (int) altura;

        cenario.setLarguraTela(largura);
        cenario.setAlturaTela(altura);
        klaus.setLarguraTela(largura);
        klaus.setAlturaTela(altura);
        ilza.setLarguraTela(largura);
        ilza.setAlturaTela(altura);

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
        objetos.add(ilza);

        ataques.clear();

        cenario.setMapa(mundoBoss.getMapa());
        cenario.setLargura(mundoBoss.getLargura());
        cenario.setAltura(mundoBoss.getAltura());

        camera = new Camera(mundoBoss.getLargura(), mundoBoss.getAltura());
        camera.setTamanhoTela(largura, altura);

        double spawnX = (mundoBoss.getLargura() - klaus.getLargura()) / 2;
        double spawnY = mundoBoss.getAltura() - klaus.getAltura() - 70;

        posicionarPersonagens(spawnX, spawnY);

        // golem de gelo da arena: entra na lista logo depois do cenario (desenha atras do Klaus)
        objetos.add(1, golemGelo);
        golemGelo.acompanharCena(cenario);

        klaus.setDirecao(Direcao.BAIXO);
        salvarCheckpoint(5, spawnX, spawnY, Direcao.BAIXO);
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


    private boolean colide(Personagem personagem) {

        // Hitbox apenas dos pés do personagem
        double pesX = personagem.getX() + personagem.getLargura() * 0.30;
        double pesY = personagem.getY() + personagem.getAltura() * 0.78;
        double pesLargura = personagem.getLargura() * 0.40;
        double pesAltura = personagem.getAltura() * 0.20;

        double mundoX = pesX - cenario.getX();
        double mundoY = pesY - cenario.getY();

        // Verifica se saiu dos limites do mapa
        if (mundoX < 0 || mundoY < 0 ||
                mundoX + pesLargura > mundo.getLargura() ||
                mundoY + pesAltura > mundo.getAltura()) {
            return true;
        }

        // Verifica colisão com obstáculos
        for (HitBox h : mundo.getHitboxes()) {
            if (h.colide(mundoX, mundoY, pesLargura, pesAltura)) {
                return true;
            }
        }

        // Verifica colisão com portais
        if (!portaisAbertos()) {
            for (Portal p : mundo.getPortais()) {
                if (p.colide(mundoX, mundoY, pesLargura, pesAltura)) {
                    return true;
                }
            }
        }

        return false;
    }
    //verifica se esta perto do npc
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

    private boolean tocandoPortal(Portal p, Personagem personagem) {
        // agr recebe as cosias de quaqluer personagem
        double pesX = personagem.getX()
                + personagem.getLargura() * 0.30 - cenario.getX();

        double pesY = personagem.getY()
                + personagem.getAltura() * 0.78 - cenario.getY();

        return p.colide(
                pesX,
                pesY,
                personagem.getLargura() * 0.40,
                personagem.getAltura() * 0.20
        );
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

        posicionarPersonagens(spawnX, spawnY);

        klaus.setDirecao(direcaodoSpawn != null ? direcaodoSpawn : Direcao.BAIXO);
        ilza.setDirecao(direcaodoSpawn != null ? direcaodoSpawn : Direcao.BAIXO);
        if (numero == 1) {
            adam.setX(ADAM_MAPA_X + cenario.getX());
            adam.setY(ADAM_MAPA_Y + cenario.getY());
        }

        if (numero == 2) {
            golem.acompanharCena(cenario);
        }

        // William só aparece na segunda passagem pelo mundo 3
        if (numero == 3) {
            william.setX(WILLIAM_MAPA_X + cenario.getX());
            william.setY(WILLIAM_MAPA_Y + cenario.getY());

            williamAtivo = conversouGamaquilu;
        } else {
            williamAtivo = false;
        }


        salvarCheckpoint(numero, spawnX, spawnY, direcaodoSpawn);
        ataques.clear();
    }

    // coloca o Klause ilza numa posição do mapa, com a cena ajustada para ele aparecer na tela
    private void posicionarPersonagens(double mx, double my) {
        camera.seguir(mx, my, klaus.getLargura(), klaus.getAltura());

        cenario.setX(camera.getX());
        cenario.setY(camera.getY());
        klaus.setX(mx + camera.getX());
        klaus.setY(my + camera.getY());

        ilza.setX(klaus.getX() + 100);
        ilza.setY(klaus.getY());

        ilza.setDirecao(klaus.getDirecao());
    }
    private void atirar(Personagem personagem) {
        Ataque tiro = personagem.disparar();

        if (tiro == null) return;

        tiro.setDono(personagem);
        ataques.add(tiro);

        if (audio == null) return;

        if (personagem == ilza) {
            if (ilza.getModoAtaque() == Ilza.ModoAtaque.ARCO) {
                audio.tocarEfeito("flecha");
            } else if (ilza.getModoAtaque() == Ilza.ModoAtaque.GELO) {
                audio.tocarEfeito("gelo");
            }
        } else if (personagem == klaus) {
            audio.tocarEfeito("fogo");
        }
    }
    // golem que esta ativo no mundo atual: fogo no mundo 2, gelo na area do Boss
    private Golem golemAtual() {
        if (numeroMundo == 2) return golem;
        if (numeroMundo == 5) return golemGelo;
        return null;
    }
    private boolean portaisAbertos() {
        switch (numeroMundo) {
            case 1:  return conversouAdam;
            case 2:  return golem.isDerrotado();
            case 4:  return conversouGamaquilu;

            default: return true;
        }
    }
}