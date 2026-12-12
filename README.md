Crônicas de Noir Jogo de aventura 2D em Java + JavaFX, com visão de cima, em que dois heróis jogados ao mesmo tempo, Klaus (mago de fogo e espadachim) e Ilza (arqueira com poder de gelo), percorrem vários mundos em busca da poção capaz de curar o pai de Klaus, doente da Doença da Rosa Azul. No caminho conversam com personagens, atravessam portais, enfrentam o Golem de Fogo e, por fim, o Golem de Gelo na arena do chefe.


Capturas de tela
<img width="1915" height="1078" alt="Captura de tela 2026-12-11 233302" src="https://github.com/user-attachments/assets/06bcd9c1-fde4-42b4-a00f-5d9a9c2b077a" />
<img width="1917" height="1078" alt="Captura de tela 2026-12-11 233410" src="https://github.com/user-attachments/assets/8d71afb2-6307-4b38-be83-36ef9e7675b9" />
<img width="1917" height="1078" alt="Captura de tela 2026-12-11 233325" src="https://github.com/user-attachments/assets/98540f9c-7659-402c-85c5-ceba7ee4636d" />
<img width="1917" height="1078" alt="Captura de tela 2026-12-11 233313" src="https://github.com/user-attachments/assets/93db1b72-1392-4b57-afde-988c5f8c6bdc" />

Integrantes
Gabriel de Araújo Alemida
Aquílles Freires da Silva
Luana de Almeida Barboza
Maria Alice de Medeiros Costa



Enredo

Klaus e Ilza partem para encontrar a poção que pode salvar o pai de Klaus. Na floresta encontram Adam, que indica o caminho até o Monte do Corvo Negro e avisa que o Golem de Fogo que guarda a região absorve fogo. Depois chegam à taverna dos Gamaquilu, quatro irmãos que vivem em um único corpo, que lhes entregam uma Poção de Fortalecimento. Em seguida encontram William Dias, que revela o que precisam fazer. Após uma cutscene, a jornada termina na arena do chefe, contra o Golem de Gelo.

Funcionalidades
Menu inicial com Jogar (continua o jogo salvo, se existir), Como jogar, Créditos e Sair, com destaque ao passar o mouse. Havendo save, a tecla N começa um novo jogo.
Cena de introdução narrada e cutscene antes do chefe, ambas lidas de arquivos JSON.
Dois heróis controlados ao mesmo tempo, cada um com seu conjunto de teclas.
Quatro mundos e uma arena de chefe, ligados por portais e com mapas de 3000×2000 px.
Câmera que segue o Klaus e para nas bordas do mapa.
Colisões com o cenário (hitboxes em JSON) e com os limites do mapa.
Diálogos com caixas de fala personalizadas para Adam, Gamaquilu e William.
Portais bloqueados até a conversa: no mundo 1, só abrem depois de falar com Adam; no mundo 4, depois de falar com os Gamaquilu.
Combate com modos de ataque alternáveis:
Klaus: normal → espada → fogo.
Ilza: normal → arco → gelo.
Tiros têm 1 segundo de recarga; todos causam 10 de dano base.
Fogo amigo: ataques de um herói também ferem o outro.
Dois chefes com comportamentos diferentes:
Golem de Fogo (100 de vida): persegue os heróis, ataca de perto (10 de dano) e absorve o dano de fogo, então é preciso usar espada, flecha ou gelo.
Golem de Gelo (200 de vida): guarda a arena final; derrotá-lo leva à vitória.
Barras de vida de Klaus, Ilza e do golem em combate (150 de vida para cada herói).
Poção de Fortalecimento: entregue pelos Gamaquilu, usada com T, aumenta em +20% a vida máxima e o dano dos dois heróis.
Pausa pelo botão no canto superior direito da tela (o jogo congela e o progresso é salvo).
Tela de fim de jogo (quando Klaus ou Ilza morre): Tentar novamente volta ao início da fase atual com a vida cheia; ou Sair.
Tela de vitória com acesso aos créditos.
Salvamento automático do progresso em JSON, com backup e proteção contra arquivo corrompido (veja Persistência de dados).
Animação por sprites para os personagens e para os golems.

<img width="965" height="802" alt="image" src="https://github.com/user-attachments/assets/e08ffb24-46a9-47d4-89f6-d556f2b8fe9c" />

Como configurar e executar
Requisitos
JDK 21 ou superior.
Maven: o projeto inclui o Maven Wrapper (mvnw / mvnw.cmd), então não é preciso instalar o Maven.
IntelliJ IDEA (opcional, só para rodar pelo código-fonte).

<img width="998" height="763" alt="image" src="https://github.com/user-attachments/assets/9e9c0930-74b1-4efb-8451-194d93215063" />
<img width="941" height="202" alt="image" src="https://github.com/user-attachments/assets/edd4b759-e343-4fe8-bd05-1835f39407d5" />

Fluxo do programa
RunAplication chama Application.launch(MainAplication.class).
MainAplication cria o canvas e as telas, e um AnimationTimer atualiza e desenha o que o estado atual pede: MENU → CENA → JOGO → CUTSCENE → BOSS, com os estados PAUSA, GAME_OVER e VITORIA.
No jogo, Jogo trata teclado, movimento, colisões, câmera, portais, diálogos, ataques, poção e vida.
Cada mundo é descrito por um JSON (imagem, tamanho, hitboxes e portais) lido por Mundo com Gson.
Ao entrar em um mundo, o jogo registra um checkpoint e salva o progresso.

<img width="692" height="728" alt="image" src="https://github.com/user-attachments/assets/1bd3f8b8-2f19-46fc-8bb0-47b934743fae" />

Decisões de orientação a objetos
Abstração: ObjetoJogo, Entidades, Personagem e Golem definem o que é comum e deixam o restante para as subclasses.
Herança: ObjetoJogo → Movivel → Entidades → Personagem → Klaus/Ilza, Entidades → Golem → GolemDeFogo/GolemDeGelo e HitBox → Ataque.
Polimorfismo: Jogo trabalha com Golem sem saber qual chefe é. receberDano() é implementado por cada golem, e receberDanoDeFogo() é sobrescrito no GolemDeFogo para absorver o fogo. O método atirar(Personagem) funciona para Klaus e Ilza.
Encapsulamento: atributos privados com getters/setters; curar() impede a vida de passar do máximo, e Salvamento valida os dados antes de gravar ou usar.
Composição: Jogo delega a Mundo, Camera, Dialogo, Ataque, Pocao e Salvamento; MainAplication delega às telas (Menu, GameOver, Vitoria).
Enum: Direcao evita valores soltos para direção.
Dados fora do código: mapas, hitboxes, portais e falas ficam em JSON, lidos com Gson.


<img width="935" height="427" alt="image" src="https://github.com/user-attachments/assets/ad895e7f-e64f-4a7c-b95c-011800b64ee8" />

Quando salva: ao entrar em um novo mundo, ao pausar, ao receber e usar a poção e ao fechar o jogo.

Como grava: escreve primeiro em um arquivo temporário e só então troca pelo definitivo, mantendo uma cópia .bak do último save válido. Ao carregar, se o arquivo principal estiver corrompido, usa o backup. Se o JSON for inválido (mundo fora de 1–5, números inválidos ou direção desconhecida), ele é ignorado.
Onde fica: ~/.cronicas-de-noir/salvamento.json (pasta do usuário), então funciona independentemente de onde o JAR é executado.
Tecnologias
Java 21
JavaFX 21.0.6 (javafx-controls, javafx-fxml)
Gson 2.10.1
Maven (com Maven Wrapper)
Scene Builder









