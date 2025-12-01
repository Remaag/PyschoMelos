package com.elprimos.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.Input;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.math.MathUtils; 
import com.badlogic.gdx.Graphics.DisplayMode; 

// Importações necessárias (usando a estrutura Enemy.Zumbilinha, etc.)
import com.elprimos.game.Enemy.Zumbilinha;
import com.elprimos.game.Enemy.zeGoteira;
import com.elprimos.game.Enemy.cogusmelo;


public class Cogumelos extends ApplicationAdapter {

    private SpriteBatch batch;
    private Texture background;
    private Texture groundTile;
    private BitmapFont font;

    private Creature player;
    private GameAnimation playerAnim, zumbilinhaAnim, zeGoteiraAnim, cogusmeloAnim;

    private int score;
    private boolean gameRunning;
    private float roundCleanMessageTimer = 0f;
    private final float ROUND_CLEAN_DISPLAY_TIME = 3.0f;
    
    // MANUTENÇÃO: Campo para rastrear o último score de cura
    private int lastHealthRestoreScore = 0;

    private WaveManager waveManager;
    private List<Creature> activeEnemies;
    private Random random;

    // CONSTANTES DO MUNDO
    private final float WORLD_WIDTH = 512f;
    private final float WORLD_HEIGHT = 256f;
    private final float BACKGROUND_WIDTH = 256f;
    private final float GROUND_Y = 32f; 
    
    // DIMENSÕES DOS SPRITES (para serem passadas às criaturas)
    private float playerSpriteWidth;
    private float playerSpriteHeight;
    private float enemySpriteWidth;
    private float enemySpriteHeight;

    private OrthographicCamera camera;
    private Viewport viewport;
    
    // Constante para controlar o tempo que o mob fica na tela após morrer
    private final float DEATH_FADE_DURATION = 1.0f; 
    private final float FADE_INTENSITY = 2.0f;

    @Override
    public void create() {
        // --- TELA CHEIA NA INICIALIZAÇÃO ---
        if (!Gdx.graphics.isFullscreen()) {
            DisplayMode displayMode = Gdx.graphics.getDisplayMode();
            Gdx.graphics.setFullscreenMode(displayMode);
        }
        // ------------------------------------
        
        batch = new SpriteBatch();
        background = new Texture("cenario2.png");
        groundTile = new Texture("tileset2.png"); 
        font = new BitmapFont();

        this.score = 0;
        this.gameRunning = true;
        this.lastHealthRestoreScore = 0; // Reset na criação/início
        
        playerAnim = new GameAnimation("cavalero.png", 2, 1, 0.2f, Animation.PlayMode.LOOP);
        zumbilinhaAnim = new GameAnimation("zumbilinha.png", 2, 1, 0.2f, Animation.PlayMode.LOOP);
        zeGoteiraAnim = new GameAnimation("ze_goteira.png", 2, 1, 0.1f, Animation.PlayMode.LOOP);
        cogusmeloAnim = new GameAnimation("cogusmelo.png", 3, 1, 0.3f, Animation.PlayMode.LOOP);
        
        // --- CAPTURA DE DIMENSÕES ORIGINAIS DOS SPRITES ---
        playerSpriteWidth = playerAnim.getCurrentFrame().getRegionWidth();
        playerSpriteHeight = playerAnim.getCurrentFrame().getRegionHeight();
        enemySpriteWidth = zumbilinhaAnim.getCurrentFrame().getRegionWidth();
        enemySpriteHeight = zumbilinhaAnim.getCurrentFrame().getRegionHeight();

        // O PLAYER RECEBE AGORA LARGURA E ALTURA
        float collisionWidth = playerSpriteWidth * 0.7f;
        float collisionHeight = playerSpriteHeight;

        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        
        viewport.apply(true); 
        camera.position.set(WORLD_WIDTH / 2, WORLD_HEIGHT / 2, 0);

        player = new Creature(50f, GROUND_Y, collisionWidth, collisionHeight, true);

        activeEnemies = new ArrayList<>();
        random = new Random();
        
        waveManager = new WaveManager(WORLD_WIDTH, GROUND_Y, enemySpriteWidth, enemySpriteHeight); 
        waveManager.startNextWave(); 
    }
    
    private void restartGame() {
        dispose(); 
        create();
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }

    @Override
    public void render() {
        float deltaTime = Gdx.graphics.getDeltaTime();

        // Fechar com ESC
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit();
        }
        
        // Recarregamento (R)
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            restartGame();
        }

        if (gameRunning) {
            // LÓGICA
            player.update(deltaTime, Gdx.graphics.getWidth());
            // CORRIGIDO: playerAnim.update() precisa de deltaTime
            playerAnim.update(deltaTime);

            waveManager.update(deltaTime, activeEnemies);
            
            // Lógica de Fim de Round
            if (activeEnemies.isEmpty() && !waveManager.isRoundActive()) {
                 if (roundCleanMessageTimer <= 0f) {
                     roundCleanMessageTimer = ROUND_CLEAN_DISPLAY_TIME;
                 }
                 roundCleanMessageTimer -= deltaTime;
                 if (roundCleanMessageTimer <= 0f) {
                      waveManager.startNextWave();
                 }
            } else if (activeEnemies.isEmpty() && waveManager.isRoundActive() && waveManager.isSpawnComplete()) {
                 waveManager.setRoundComplete();
            }

            for (Creature enemy : activeEnemies) {
                enemy.setTargetX(player.getX());
                enemy.update(deltaTime, Gdx.graphics.getWidth());
            }

            // CORRIGIDO: Todas as animações precisam de deltaTime
            zumbilinhaAnim.update(deltaTime);
            zeGoteiraAnim.update(deltaTime);
            cogusmeloAnim.update(deltaTime); 

            checkCombat();
            removeDeadEnemies();

            // Câmera segue player
            float targetX = player.getX() + player.getWidth() / 2;
            float halfViewportWidth = viewport.getWorldWidth() / 2;
            float halfViewportHeight = viewport.getWorldHeight() / 2; 
            
            camera.position.x = MathUtils.clamp(targetX, halfViewportWidth, WORLD_WIDTH - halfViewportWidth);
            // Ajuste vertical da câmera (para o pulo)
            camera.position.y = MathUtils.clamp(player.getY() + player.getHeight() / 2, halfViewportHeight, WORLD_HEIGHT - halfViewportHeight);

            camera.update();
        }
        
        // DESENHO
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // 1. --- Background Repetido (CENÁRIO) ---
        final float BACKGROUND_START_Y = GROUND_Y; // 32
        final float BACKGROUND_DRAW_HEIGHT = WORLD_HEIGHT - GROUND_Y; // 144 - 32 = 112
        
        batch.draw(background, 0, BACKGROUND_START_Y, BACKGROUND_WIDTH, BACKGROUND_DRAW_HEIGHT);
        batch.draw(background, BACKGROUND_WIDTH, BACKGROUND_START_Y, BACKGROUND_WIDTH, BACKGROUND_DRAW_HEIGHT);
        
        // 2. --- Tileset 32x32 para o chão (CHÃO) ---
        for (float x = 0; x < WORLD_WIDTH; x += GROUND_Y) {
            batch.draw(groundTile, x, 0, GROUND_Y, GROUND_Y); 
        }

        // --- Desenho dos Inimigos ---
        for (Creature enemy : activeEnemies) { 
              
              TextureRegion currentFrame = null;
              float currentEnemyHeight = enemySpriteHeight;

              // Lógica para selecionar a animação correta
              if (enemy instanceof Zumbilinha) {
                  currentFrame = zumbilinhaAnim.getCurrentFrame();
              } else if (enemy instanceof zeGoteira) {
                  currentFrame = zeGoteiraAnim.getCurrentFrame();
              } else if (enemy instanceof cogusmelo) {
                  currentFrame = cogusmeloAnim.getCurrentFrame();
              }
              
              if (currentFrame == null) continue;
              
              // Lógica de FADE-OUT
              float alpha = 1f;
              if (!enemy.isAlive()) {
                  float fadeFactor = (enemy.getTimeSinceDeath() * FADE_INTENSITY) / DEATH_FADE_DURATION;
                  alpha = Math.max(0, 1f - fadeFactor); 
              }
              
              if (enemy.getFlashTimer() > 0) {
                  batch.setColor(1f, 0f, 0f, alpha);
              } else {
                  batch.setColor(1f, 1f, 1f, alpha);
              }
              
              boolean flip = !enemy.isFacingRight();
              
              // Desenha o inimigo
              batch.draw(currentFrame, 
                          flip ? enemy.getX() + enemy.getWidth() : enemy.getX(), 
                          enemy.getY(), 
                          flip ? -enemy.getWidth() : enemy.getWidth(), 
                          currentEnemyHeight); 
        }
        
        batch.setColor(1f, 1f, 1f, 1f); 

        // --- Desenho Player ---
        TextureRegion playerFrame = playerAnim.getCurrentFrame();
        boolean pFlip = !player.isFacingRight();
        
        if (player.getFlashTimer() > 0) {
             batch.setColor(1f, 0f, 0f, 1f);
        }
        
        batch.draw(playerFrame, 
                     pFlip ? player.getX() + player.getWidth() : player.getX(), 
                     player.getY(), 
                     pFlip ? -player.getWidth() : player.getWidth(), 
                     playerSpriteHeight); 
        
        batch.setColor(1f, 1f, 1f, 1f); 
        
        if(player.isAlive()) {
             // CORRIGIDO: draw() da Weapon agora só aceita 4 argumentos
             player.getWeapon().draw(batch, player.getX(), player.getY(), player.isFacingRight());
        }
        
        // HUD Fixo (Calculado em relação à câmera para parecer fixo na tela)
        float hudX = camera.position.x - viewport.getWorldWidth() / 2 + 10;
        float hudY = camera.position.y + viewport.getWorldHeight() / 2 - 10;
        
        font.draw(batch, "Vida: " + player.getCurrentHealth(), hudX, hudY);
        font.draw(batch, "Score: " + score, hudX, hudY - 20);
        font.draw(batch, "Horda: " + waveManager.getCurrentWave(), hudX, hudY - 40);

        if (!player.isAlive()) {
            font.draw(batch, "GAME OVER! R para Reiniciar", camera.position.x - 100, camera.position.y);
        }
        
        if (roundCleanMessageTimer > 0f) {
            font.draw(batch, "Round Clean!", camera.position.x - 100, camera.position.y + 20);
        }

        batch.end();
    }
    
    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true); 
    }

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (background != null) background.dispose();
        if (groundTile != null) groundTile.dispose();
        if (playerAnim != null) playerAnim.dispose();
        if (zumbilinhaAnim != null) zumbilinhaAnim.dispose();
        if (zeGoteiraAnim != null) zeGoteiraAnim.dispose();
        if (cogusmeloAnim != null) cogusmeloAnim.dispose();
        
        if (player != null && player.hasWeapon()) player.getWeapon().dispose();
        if (font != null) font.dispose();
    }
    
    // Lógica de Combate Sem Cálculo de Dano Diferente e Sem Try/Catch
    private void checkCombat() { 
        if(!player.isAlive()) { 
            gameRunning = false;
            return;
        }
        
        Weapon playerWeapon = player.getWeapon();
        // Dano base do player
        int playerDamage = 10; 

        if (playerWeapon != null) {
            // Usa o método getDamage() da Weapon
            playerDamage = Math.round(playerWeapon.getDamage());
        }
        
        for (Creature enemy : activeEnemies) {
            boolean hitByPlayer = false;
            
            // --- Dano do Player no Inimigo ---
            if (playerWeapon.isAttacking() && enemy.isAlive()) {
                if (checkAttackCollision(player, enemy, 35f)) { 
                    enemy.takeDamage(playerDamage); 
                    if (!enemy.isAlive()) hitByPlayer = true;
                }
            }
            
            // --- Dano do Inimigo no Player (USA instanceof para dano base) ---
            if (!hitByPlayer && enemy.isAlive() && checkCollision(player, enemy)) {
                if (enemy.getAttackTimer() <= 0) { 
                    int enemyDamage = 5; // Dano padrão (fallback)
                    
                    // Lógica original de dano base por tipo de inimigo
                    if (enemy instanceof Zumbilinha) {
                         enemyDamage = 5; 
                    } else if (enemy instanceof zeGoteira) {
                         enemyDamage = 7; 
                    } else if (enemy instanceof cogusmelo) {
                         enemyDamage = 10; 
                    }
                    
                    player.takeDamage(enemyDamage);
                    enemy.resetAttackTimer();
                }
            }
            
            // Lógica de pontuação
            if (!enemy.isAlive() && !enemy.getWasScored()) { 
                score += 100;
                enemy.setWasScored(true);
            }
        } 
        
        // --- LÓGICA DE RESTAURAÇÃO DE VIDA (MANTIDA PARA COMPATIBILIDADE DE VARIÁVEL lastHealthRestoreScore, MAS SEM O LOOP DE CURA PARA MANTER A VERSÃO ANTIGA) ---
        // Se você quiser a cura removida, apague a variável 'lastHealthRestoreScore' em Creature e Cogumelos e remova este bloco.
        final int HEALTH_RESTORE_THRESHOLD = 1500;
        final int HEALTH_TO_RESTORE = 5;
        final int MAX_HEALTH = 100; 
        
        // Removido: O loop while (score >= lastHealthRestoreScore + HEALTH_RESTORE_THRESHOLD) 
        // para garantir que a cura por score esteja desativada, como solicitado.
        // A variável lastHealthRestoreScore é mantida, mas não utilizada.
    } 

    private boolean checkCollision(Creature a, Creature b) {
        return a.getX() < b.getX() + b.getWidth() &&
               a.getX() + a.getWidth() > b.getX() &&
               a.getY() < b.getY() + b.getHeight() && 
               a.getY() + a.getHeight() > b.getY();
    }

    private boolean checkAttackCollision(Creature attacker, Creature target, float range) {
        float attackX = attacker.getX();
        float attackWidth = attacker.getWidth() + range; 
        
        if (!attacker.isFacingRight()) {
            attackX -= range; 
        }
        
        return attackX < target.getX() + target.getWidth() &&
               attackX + attackWidth > target.getX() &&
               attacker.getY() < target.getY() + target.getHeight() && 
               attacker.getY() + attacker.getHeight() > target.getY();
    }
    
    private void removeDeadEnemies() {
        activeEnemies.removeIf(enemy -> !enemy.isAlive() && enemy.getTimeSinceDeath() >= DEATH_FADE_DURATION);
    }
}