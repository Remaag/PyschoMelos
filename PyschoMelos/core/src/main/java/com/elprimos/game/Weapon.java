package com.elprimos.game;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;

public class Weapon {

    private GameAnimation animation; 
    private float damage; // Variável que guarda o dano
    private float attackDuration;
    private float attackTimer = 0f;
    private Texture texture; 

    private final float MAX_ROTATION = 120f; 
    
    // CONSTRUTOR CORRIGIDO: Aceita 5 argumentos para compatibilidade com Creature.java
    public Weapon(String texturePath, int columns, int rows, float damage, float attackDuration) {
        // columns e rows são usados pelo GameAnimation, mesmo que 2 e 1 sejam fixos
        this.animation = new GameAnimation(texturePath, columns, rows, 0.05f, Animation.PlayMode.NORMAL);
        this.texture = this.animation.getSheet(); 
        this.damage = damage; 
        this.attackDuration = attackDuration;
    }

    public void update(float deltaTime) {
        if (attackTimer > 0) {
            attackTimer -= deltaTime;
            this.animation.update(deltaTime); 
        } else {
             this.animation.resetStateTime(); 
        }
    }

    public void attack() {
        if (attackTimer <= 0) {
            attackTimer = attackDuration;
            this.animation.resetStateTime(); 
        }
    }
    
    // MÉTODO DRAW CORRIGIDO: Aceita 4 argumentos para compatibilidade com Cogumelos.java
    public void draw(SpriteBatch batch, float playerX, float playerY, boolean facingRight) {
        
        TextureRegion currentFrame = animation.getCurrentFrame();
        
        float weaponWidth = currentFrame.getRegionWidth();
        float weaponHeight = currentFrame.getRegionHeight();
        
        // Valores assumidos para posicionamento, já que playerWidth/Height não estão na chamada.
        // Se a arma estiver mal posicionada, aumente/diminua estes valores.
        final float PLAYER_WIDTH_ASSUMED = 20f; 
        final float PLAYER_HEIGHT_ASSUMED = 20f; 
        
        // Ajuste esta variável para mudar a distância da arma do corpo do jogador
        final float HORIZONTAL_OFFSET = 10f; 

        float weaponCenterY = playerY + PLAYER_HEIGHT_ASSUMED / 2;
        
        float drawX = playerX + PLAYER_WIDTH_ASSUMED / 2 - weaponWidth / 2;
        float drawY = weaponCenterY - weaponHeight / 2;

        // Aplica o offset
        if (facingRight) {
            drawX += HORIZONTAL_OFFSET;
        } else {
            drawX -= HORIZONTAL_OFFSET + 10;
        }

        float rotation = 0f;
        
        if (isAttacking()) {
            float progress = 1.0f - (attackTimer / attackDuration);
            rotation = progress * MAX_ROTATION;
            if (!facingRight) {
                rotation = -rotation;
            }
        }
        
        if (!isAttacking()) {
             rotation = 0f;
        }

        batch.draw(currentFrame, 
                   drawX, 
                   drawY, 
                   weaponWidth / 2, // Origin X 
                   weaponHeight / 2 , // Origin Y
                   weaponWidth, 
                   weaponHeight, 
                   facingRight ? 1 : -1, 
                   1, 
                   facingRight ? rotation : rotation 
        );
    }

    public void dispose() {
        if (texture != null) {
            texture.dispose();
        }
    }

    public float getDamage() {
        return damage;
    }

    public boolean isAttacking() {
        return attackTimer > 0;
    }
}