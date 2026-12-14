# Ghost Soul 1.0 (Forge 1.8.9)

## Obter o JAR
1. Crie um repositório no GitHub e envie o CONTEÚDO desta pasta (incluindo `.github`).
2. Abra a aba **Actions**, escolha o workflow `build` (ele roda a cada push).
3. Ao terminar, baixe o artifact **GhostSoul-1.0** e extraia `ghostsoul-1.0.jar`.

Compilação local: JDK 8 + JDK 17 e Gradle 8.8. Com o Gradle rodando no 17: `gradle build`.
A saída fica em `build/libs/`.

## Instalar
Instale o Forge 1.8.9 (11.15.1.2318) e copie o JAR para `.minecraft/mods`.
Para combate, coloque o MESMO JAR na pasta `mods` de um servidor Forge 1.8.9.
Em um jogo de um jogador ou LAN, o servidor integrado já conta.

Em Opções > Controles > Ghost Soul, defina as 4 teclas (começam sem tecla).

## Modos
| | Servidor com o mod | Servidor sem o mod |
|---|---|---|
| Voo livre e noclip | sim | sim (só visual) |
| Alma invisível aos outros | sim | sim |
| Combate | validado pelo servidor | desativado |
| Bloqueio de ações do corpo | cliente e servidor | só cliente |
| Retorno ao sofrer dano | sim | sim (detectado no cliente) |

Um servidor Spigot/Paper precisaria de um plugin próprio que implemente o canal
`ghostsoul` e o handshake; isso não está incluído.

Freecam costuma ser proibida em servidores públicos. Para desligar o modo local,
use `allowLocalMode=false` em `config/ghostsoul.cfg`.

## Como funciona o combate
O cliente envia posição/direção da alma e o id do alvo. O servidor confere sessão,
distância corpo-alma, alcance de 3 blocos, mira, linha de visão e intervalo, e usa o
ataque vanilla. O dano só existe se o servidor aplicar.
O 1.8.9 não tem barra de cooldown (surgiu no 1.9); valem a invulnerabilidade vanilla
do alvo e `attackIntervalTicks` (padrão 10).

## Limitações
- A alma só vê chunks que o servidor enviou em volta do corpo (limite padrão: 64 blocos).
- Dentro de blocos podem surgir falhas visuais de renderização.
- O corpo continua sujeito à física (empurrões, água); dano ou deslocamento de mais de
  4 blocos encerra a separação.
- Só é possível ativar no chão, fora de veículos e fora do modo espectador.
- A alma ataca apenas jogadores.

## Configuração (`config/ghostsoul.cfg`)
`enabled`, `allowCombat`, `maxDistance`, `attackIntervalTicks`, `allowLocalMode`,
`defaultSpeed`. Vale após reiniciar.
