# Rickzz Client (Fabric 1.20.1) — v1.3

## Gerar o .jar (escolha UM jeito)

### Jeito A — sem instalar nada (GitHub)
1. Crie um repositório no GitHub e envie TODO o conteúdo desta pasta (incluindo `.github`).
2. Abra a aba **Actions** > "Gerar o mod (.jar)" > espere ficar verde.
3. Clique na execução e baixe **rickzzclient-jar** (dentro tem o `.jar`).

### Jeito B — no seu PC (IntelliJ IDEA)
1. Instale o **JDK 17** e o **IntelliJ IDEA Community**.
2. File > Open > escolha esta pasta e espere o Gradle importar (1ª vez demora).
3. Aba Gradle > Tasks > build > **build** (duplo clique).
4. O mod fica em `build/libs/rickzzclient-1.3.0.jar` (use o arquivo SEM `-sources`).

### Jeito C — terminal
`gradle wrapper --gradle-version 8.5` e depois `gradlew build` (precisa de JDK 17 e Gradle).

## Jogar
- Instale o **Fabric Loader** para 1.20.1 (launcher oficial ou Prism/MultiMC).
- Coloque o **Fabric API 0.92.2+1.20.1** e o `rickzzclient-1.3.0.jar` na pasta `mods`.
- Abra o menu com **RIGHT SHIFT** (troque em Opções > Controles > Rickzz Client).
- Teclas padrão: Zoom = C (segurar), Quebrar teia = V (segurar, com AutoClicker ligado).
- Configurações salvas em `config/rickzzclient.json`.

## Novidades da v1.2
Hotbar, efeitos de poção, Target HUD, Target Render, hitbox colorida, barra de vida em cima do inimigo,
aviso de totem, dano por hit, Fireworkey (tecla G), FPS, Visual Limpo, viewmodel com posição,
chapéus, luvas, unhas, prévia dos cosméticos no menu, fonte e ícones novos.

## Novidades da v1.3
- Prévia dos cosméticos grande, gira e arrasta (Frente / Costas / Girar), mostra o que está equipado.
- Capa fina como a do Minecraft, com estilos feitos das suas fotos.
- Aura de partículas refeita (espiral, rastro, chuva, anéis; cor personalizada).
- Target Render na frente do jogador. Barra de vida com número e leitura do placar do servidor.
- Efeitos de poção com botão "Mostrar exemplo". Target HUD também lê o placar.
- OUTROS > "HUD (aparência e espadas 3D)": foto de fundo do menu (suas 4 fotos + a Última Ceia sem fundo),
  letras do menu e do HUD, e espadas 3D com 5 modelos.
