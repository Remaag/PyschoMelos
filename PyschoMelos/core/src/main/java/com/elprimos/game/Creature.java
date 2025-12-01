package com.elprimos.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.MathUtils;

public class Creature {
    private float x, y;
    private float width; 
    private float height; 
    private boolean isPlayer;
    private boolean isFacingRight;
    private float moveSpeed = 100f; 
    private float targetX;
    
    // VARIÁVEIS DE PULO E GRAVIDADE
    private float verticalSpeed = 0f;
    private final float GRAVITY = -500f; 
    private final float JUMP_VELOCITY = 220f; 
    private final float GROUND_Y = 32f; 
    
    // Combate e Status
    private int currentHealth;
    private int maxHealth = 100;
    private int defense = 0;
    private float attackTimer = 0f;
    private final float ATTACK_COOLDOWN = 1.0f; 
    private Weapon weapon; 
    private float flashTimer = 0f;
    private final float FLASH_DURATION = 0.1f;
    private boolean isAlive = true;
    private float timeSinceDeath = 0f;
    private boolean wasScored = false;

    // Construtor
    public Creature(float x, float y, float width, float height, boolean isPlayer) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.isPlayer = isPlayer;
        this.isFacingRight = true;
        
        if (isPlayer) {
            // CONSTRUTOR WEAPON CORRIGIDO (5 ARGUMENTOS)
            this.weapon = new Weapon("espada.png", 2, 1, 10f, 0.2f);
            this.maxHealth = 100;
            this.currentHealth = 100;
        }
    }

    public void update(float deltaTime, float screenWidth) {
        if (!isAlive) {
            timeSinceDeath += deltaTime;
            return;
        }

        if (attackTimer > 0) {
            attackTimer -= deltaTime;
        }
        
        if (flashTimer > 0) {
            flashTimer -= deltaTime;
        }

        if (isPlayer) {
            handlePlayerInput(deltaTime);
            handleMovementPhysics(deltaTime); 
            if (weapon != null) {
                weapon.update(deltaTime); 
            }
        } else {
            handleEnemyMovement(deltaTime);
        }
        
        // Clampa a posição horizontal (limita ao mundo)
        x = MathUtils.clamp(x, 0f, 512f - width);
    }
    
    // Lógica de Pulo e Gravidade
    private void handleMovementPhysics(float deltaTime) {
        // Aplica Gravidade
        verticalSpeed += GRAVITY * deltaTime;
        y += verticalSpeed * deltaTime;
        
        // Colisão com o Chão
        if (y < GROUND_Y) {
            y = GROUND_Y;
            verticalSpeed = 0;
        }
    }

    private void handlePlayerInput(float deltaTime) {
        float newX = x;
        
        // Movimento Horizontal
        if (Gdx.input.isKeyPressed(Input.Keys.A)) {
            newX -= moveSpeed * deltaTime;
            isFacingRight = false;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D)) {
            newX += moveSpeed * deltaTime;
            isFacingRight = true;
        }
        
        x = newX; 
        
        // Pulo no SPACE
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && y <= GROUND_Y) {
            verticalSpeed = JUMP_VELOCITY;
        }
        
        // Ataque no J
        if (Gdx.input.isKeyJustPressed(Input.Keys.J) && weapon != null) {
            weapon.attack();
        }
    }
    
    private void handleEnemyMovement(float deltaTime) {
        if (Math.abs(targetX - x) > 10f) { 
            if (targetX > x) {
                x += moveSpeed * deltaTime;
                isFacingRight = true;
            } else {
                x -= moveSpeed * deltaTime;
                isFacingRight = false;
            }
        }
    }
    
    // =======================================================
    // MÉTODOS DE CONFIGURAÇÃO E COMBATE
    // =======================================================

    // Setter usado por Cogumelos.java para a cura de score (mantido)
    public void setCurrentHealth(int newHealth) {
        this.currentHealth = MathUtils.clamp(newHealth, 0, maxHealth); 
    }
    
    public void setMaxHealth(int maxHealth) {
        this.maxHealth = maxHealth;
        this.currentHealth = maxHealth;
    }
    
    public void setSpeed(float moveSpeed) {
        this.moveSpeed = moveSpeed;
    }
    
    public void setDefense(int defense) {
        this.defense = defense;
    }
    
    public void takeDamage(int damage) {
        if (!isAlive) return;
        
        int actualDamage = Math.max(0, damage - defense);
        currentHealth -= actualDamage;
        flashTimer = FLASH_DURATION;

        if (currentHealth <= 0) {
            currentHealth = 0;
            isAlive = false;
        }
    }
    
    public void resetAttackTimer() {
        this.attackTimer = ATTACK_COOLDOWN; 
    }
    
    // =======================================================
    // GETTERS
    // =======================================================
    
    public float getX() { return x; }
    public float getY() { return y; }
    public float getWidth() { return width; }
    public float getHeight() { return height; }
    public boolean isFacingRight() { return isFacingRight; }
    public Weapon getWeapon() { return weapon; }
    public boolean hasWeapon() { return weapon != null; }
    
    public int getCurrentHealth() { return currentHealth; } 
    
    public float getAttackTimer() { return attackTimer; } 
    public float getFlashTimer() { return flashTimer; }
    public boolean isAlive() { return isAlive; }
    public float getTimeSinceDeath() { return timeSinceDeath; }
    public boolean getWasScored() { return wasScored; }
    
    // Setters Auxiliares
    public void setX(float x) { this.x = x; }
    public void setTargetX(float targetX) { this.targetX = targetX; }
    public void setWasScored(boolean wasScored) { this.wasScored = wasScored; }
}