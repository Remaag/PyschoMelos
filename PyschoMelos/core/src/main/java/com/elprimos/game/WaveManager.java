package com.elprimos.game;

import java.util.List;
import java.util.Random;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.MathUtils;
// Importamos as classes de inimigos
import com.elprimos.game.Enemy.Zumbilinha;
import com.elprimos.game.Enemy.zeGoteira; // Importado
import com.elprimos.game.Enemy.cogusmelo; // Importado

public class WaveManager {
    private float worldWidth;
    private float groundY;
    private float enemySpriteWidth; 
    private float enemySpriteHeight; 
    
    private int currentWave = 0;
    private int enemiesToSpawn = 7;
    private int enemiesSpawned = 0;
    
    private float spawnTimer = 0f;
    private final float SPAWN_INTERVAL = 1.0f; 
    
    private boolean roundActive = false;
    private boolean spawnComplete = false;
    private Random random;

    // Construtor
    public WaveManager(float worldWidth, float groundY, float enemySpriteWidth, float enemySpriteHeight) {
        this.worldWidth = worldWidth;
        this.groundY = groundY;
        this.enemySpriteWidth = enemySpriteWidth;
        this.enemySpriteHeight = enemySpriteHeight;
        this.random = new Random();
    }

    public void update(float deltaTime, List<Creature> activeEnemies) {
        if (!roundActive) {
            return;
        }
        
        if (!spawnComplete && enemiesSpawned < enemiesToSpawn) {
            spawnTimer += deltaTime;
            if (spawnTimer >= SPAWN_INTERVAL) {
                spawnEnemy(activeEnemies);
                spawnTimer = 0f;
            }
        }
        
        if (enemiesSpawned >= enemiesToSpawn) {
            spawnComplete = true;
        }
    }

    public void startNextWave() {
        enemiesToSpawn += (currentWave * 2); // Quantidade total de mobs aumenta
        currentWave++; // Aumenta a rodada ANTES de calcular o spawn
        enemiesSpawned = 0;
        roundActive = true;
        spawnComplete = false;
        Gdx.app.log("WaveManager", "Starting Wave " + currentWave + " with " + enemiesToSpawn + " enemies.");
    }
    
    public void setRoundComplete() {
        roundActive = false;
        Gdx.app.log("WaveManager", "Wave " + (currentWave) + " completed!");
    }

    private void spawnEnemy(List<Creature> activeEnemies) {
        
        float enemyCollisionWidth = enemySpriteWidth * 0.7f;
        float enemyCollisionHeight = enemySpriteHeight; 
        
        float spawnX;
        if (random.nextBoolean()) {
            spawnX = 0 - enemyCollisionWidth; 
        } else {
            spawnX = worldWidth; 
        }
        
        // Determina o tipo de inimigo a ser gerado
        Creature newEnemy = selectEnemyType(spawnX, groundY, enemyCollisionWidth, enemyCollisionHeight);
        
        if (newEnemy != null) {
            activeEnemies.add(newEnemy);
            enemiesSpawned++;
        }
    }
    
    private Creature selectEnemyType(float x, float y, float w, float h) {
        // --- CÁLCULO DE CHANCES DE SPAWN PROGRESSIVO ---
        
        // 1. Chance BASE para Zumbilinha (100% no Round 1)
        float zumbilinhaChance = 100f; 
        
        // 2. Chance para zeGoteira (Começa no Round 2)
        float zeGoteiraChance = 0f;
        if (currentWave >= 2) {
            // Chance aumenta 5% a cada rodada após a rodada 1
            zeGoteiraChance = Math.min(40f, (currentWave - 1) * 5f); 
        }

        // 3. Chance para cogusmelo (Começa no Round 3)
        float cogusmeloChance = 0f;
        if (currentWave >= 3) {
            // Chance aumenta 3% a cada rodada após a rodada 2
            cogusmeloChance = Math.min(30f, (currentWave - 2) * 3f); 
        }
        
        // 4. Ajusta a chance do Zumbilinha para acomodar os especiais
        zumbilinhaChance = Math.max(0f, 100f - zeGoteiraChance - cogusmeloChance);

        // 5. Soma total das chances para o rolar do dado
        float totalChance = zumbilinhaChance + zeGoteiraChance + cogusmeloChance;
        float diceRoll = random.nextFloat() * totalChance; // Rola o dado (ex: de 0 a 100)

        // 6. Seleção do Inimigo
        if (diceRoll < zumbilinhaChance) {
            // Se o valor sorteado cair na faixa do Zumbilinha
            return new Zumbilinha(x, y, w, h);
        } else if (diceRoll < zumbilinhaChance + zeGoteiraChance) {
            // Se o valor sorteado cair na faixa do zeGoteira
            return new zeGoteira(x, y, w, h);
        } else {
            // Se o valor sorteado cair na faixa do cogusmelo (o restante)
            return new cogusmelo(x, y, w, h);
        }
    }

    // Getters
    public int getCurrentWave() {
        return currentWave;
    }
    
    public boolean isRoundActive() {
        return roundActive;
    }
    
    public boolean isSpawnComplete() {
        return spawnComplete;
    }
}