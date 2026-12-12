# Crônicas de Noir

Crônicas de Noir é um jogo de aventura 2D desenvolvido em Java e JavaFX. Com visão de cima, o jogo acompanha Klaus, um mago de fogo e espadachim, e Ilza, uma arqueira com poderes de gelo. Juntos, eles exploram diferentes mundos em busca de uma poção capaz de curar o pai de Klaus, que sofre da Doença da Rosa Azul.

## Capturas de tela

<img width="1915" height="1078" alt="Menu e jogo" src="https://github.com/user-attachments/assets/06bcd9c1-fde4-42b4-a00f-5d9a9c2b077a" />

<img width="1917" height="1078" alt="Exploração" src="https://github.com/user-attachments/assets/8d71afb2-6307-4b38-be83-36ef9e7675b9" />

<img width="1917" height="1078" alt="Gameplay" src="https://github.com/user-attachments/assets/98540f9c-7659-402c-85c5-ceba7ee4636d" />

<img width="1917" height="1078" alt="Gameplay" src="https://github.com/user-attachments/assets/93db1b72-1392-4b57-afde-988c5f8c6bdc" />

## Enredo

Klaus e Ilza partem em busca da poção que pode salvar o pai de Klaus. Durante a jornada, encontram Adam, que indica o caminho até o Monte do Corvo Negro e alerta sobre o Golem de Fogo que protege a região e absorve ataques de fogo.

Mais adiante, chegam à taverna dos Gamaquilu, quatro irmãos que vivem em um único corpo e que lhes entregam uma Poção de Fortalecimento. Depois, encontram William Dias, que revela o que precisam fazer para continuar a jornada.

Após uma cutscene, os heróis chegam à arena final, onde enfrentam o Golem de Gelo.

## Funcionalidades

### Controles e movimentação
- Dois personagens controlados simultaneamente.
- Movimentação independente para Klaus e Ilza.
- Câmera que acompanha os personagens e respeita os limites dos mapas.
- Sistema de colisões com o cenário e com os limites dos mapas.

### Exploração
- Quatro mundos e uma arena de chefe.
- Portais que conectam os diferentes cenários.
- Diálogos com personagens durante a jornada.
- Cutscenes e narrativa carregadas a partir de arquivos JSON.
- Portais que dependem de conversas para serem desbloqueados.

### Combate
- Ataques de espada e fogo para Klaus.
- Ataques de arco e gelo para Ilza.
- Alternância entre os modos de ataque.
- Dois chefes com comportamentos e resistências diferentes.
- Barras de vida para os personagens e inimigos.
- Poção de Fortalecimento que aumenta a vida máxima e o dano dos dois heróis.

### Outros recursos
- Menu inicial com opções de jogo, instruções, créditos e saída.
- Sistema de pausa.
- Telas de vitória e derrota.
- Salvamento automático do progresso.
- Sistema de checkpoints e backup dos arquivos de salvamento.
- Animações por sprites para personagens e inimigos.

<img width="965" height="802" alt="Tela do jogo" src="https://github.com/user-attachments/assets/e08ffb24-46a9-47d4-89f6-d556f2b8fe9c" />

## Como jogar

O menu inicial possui a opção **Como jogar**, onde podem ser consultadas as instruções e os controles utilizados durante a partida.

## Como configurar e executar

### Requisitos
- JDK 21 ou superior.
- Maven Wrapper, já incluído no projeto.

Não é necessário instalar o Maven separadamente.

### Executando pelo terminal

No Windows, execute:

```bash
.\mvnw.cmd clean javafx:run
```

No Linux ou macOS, execute:

```bash
./mvnw clean javafx:run
```

<img width="998" height="763" alt="Configuração do projeto" src="https://github.com/user-attachments/assets/9e9c0930-74b1-4efb-8451-194d93215063" />

<img width="941" height="202" alt="Execução do projeto" src="https://github.com/user-attachments/assets/edd4b759-e343-4fe8-bd05-1835f39407d5" />

## Organização e fluxo do programa

A execução começa em `RunAplication`, que chama `Application.launch(MainAplication.class)`.

A classe `MainAplication` inicializa o canvas, as telas e o `AnimationTimer`, responsável por atualizar e desenhar os elementos de acordo com o estado atual do jogo. Entre os estados estão MENU, CENA, JOGO, CUTSCENE, BOSS, PAUSA, GAME_OVER e VITORIA.

A classe `Jogo` concentra a lógica principal da partida, incluindo movimentação, colisões, câmera, portais, diálogos, ataques, poção e vida dos personagens.

Cada mundo possui um arquivo JSON com informações como imagem, dimensões, hitboxes e portais. Esses dados são carregados pela classe `Mundo` utilizando Gson.

Ao entrar em um novo mundo, o jogo registra um checkpoint e salva o progresso.

<img width="692" height="728" alt="Estrutura do programa" src="https://github.com/user-attachments/assets/1bd3f8b8-2f19-46fc-8bb0-47b934743fae" />

## Conceitos de orientação a objetos

O projeto utiliza diferentes conceitos de programação orientada a objetos:

- **Abstração:** classes como `ObjetoJogo`, `Entidades`, `Personagem` e `Golem` definem características e comportamentos comuns, deixando particularidades para suas subclasses.
- **Herança:** utilizada nas relações entre `ObjetoJogo`, `Movivel`, `Entidades`, `Personagem`, `Klaus` e `Ilza`, além das classes dos golems e dos ataques.
- **Polimorfismo:** a classe `Jogo` trabalha com `Golem` sem precisar conhecer diretamente o tipo específico do chefe. O método `receberDano()` possui implementações próprias em cada golem, e `receberDanoDeFogo()` é sobrescrito no Golem de Fogo para absorver esse tipo de ataque. O método `atirar(Personagem)` também atende aos dois heróis.
- **Encapsulamento:** atributos privados e métodos de acesso controlam os dados das classes. O método `curar()` impede que a vida ultrapasse o valor máximo, enquanto `Salvamento` valida os dados antes de utilizá-los.
- **Composição:** `Jogo` utiliza outras classes para responsabilidades específicas, como `Mundo`, `Camera`, `Dialogo`, `Ataque`, `Pocao` e `Salvamento`. `MainAplication` também delega funções às telas `Menu`, `GameOver` e `Vitoria`.
- **Enumerações:** `Direcao` representa as direções de movimentação, evitando o uso de valores soltos no código.
- **Separação de dados:** mapas, hitboxes, portais e falas são armazenados em arquivos JSON e carregados com Gson.

<img width="935" height="427" alt="Elementos do projeto" src="https://github.com/user-attachments/assets/ad895e7f-e64f-4a7c-b95c-011800b64ee8" />

## Persistência de dados

O jogo possui salvamento automático para manter o progresso da partida.

### Quando salva
O progresso é salvo:
- Ao entrar em um novo mundo.
- Ao pausar o jogo.
- Ao receber e utilizar a poção.
- Ao fechar o jogo.

### Como funciona

O salvamento é feito em um arquivo temporário, que substitui o arquivo principal após a gravação. O sistema também mantém uma cópia `.bak` do último salvamento válido.

Ao carregar o progresso, caso o arquivo principal esteja corrompido, o jogo tenta utilizar o backup. Dados inválidos, como números fora dos limites esperados, mundo desconhecido ou direção inválida, são rejeitados.

### Onde fica

O arquivo de salvamento fica no diretório do usuário:

```text
~/.cronicas-de-noir/salvamento.json
```

Dessa forma, o progresso não depende da pasta em que o JAR do jogo está localizado.

## Tecnologias utilizadas

- **Java 21**
- **JavaFX 21.0.6**
  - javafx-controls
  - javafx-fxml
- **Gson 2.10.1**
- **Maven**
- **Maven Wrapper**

## Integrantes

- Gabriel de Araújo Alemida
- Aquílles Freires da Silva
- Luana de Almeida Barboza
- Maria Alice de Medeiros Costa
