package com.elprimos.game;

// Importar Creature, pois Enemy herda dela (assumido)
// import com.elprimos.game.Creature; // Descomentar se Creature estiver em outro pacote

// A classe Enemy herda de Creature e serve como base para todos os inimigos.
public class Enemy extends Creature {

    // NOVO: Campo para armazenar o valor de dano base do inimigo
    protected int damage;

    // Construtor genérico para a classe Enemy. 
    public Enemy(float startX, float startY, float width, float height) {
        // Chamamos o construtor da Creature, passando 5 argumentos: 
        super(startX, startY, width, height, false);
        this.damage = 5; // Dano padrão
    }

    // NOVO: Método para obter o dano do inimigo
    public int getDamage() {
        return damage;
    }
    
    // =================================================================
    //  CLASSES ANINHADAS PARA TIPOS ESPECÍFICOS DE INIMIGO
    // =================================================================

    // Tipo 1: ZUMBINHA (Inimigo Padrão)
    // AGORA HERDA DE ENEMY
    public static class Zumbilinha extends Enemy { 
        public Zumbilinha(float startX, float startY, float width, float height) {
            // Chama o construtor de Enemy
            super(startX, startY, width, height); 
            
            setMaxHealth(25);
            setSpeed(80f); 
            setDefense(0);
            
            // NOVO: Define o dano
            this.damage = 5; 
        }
    }
    
    // Tipo 2: ZE GOTEIRA (Inimigo Rápido)
    // AGORA HERDA DE ENEMY
    public static class zeGoteira extends Enemy { 
        public zeGoteira(float startX, float startY, float width, float height) { 
            // Chama o construtor de Enemy
            super(startX, startY, width, height); 
            
            setMaxHealth(15); 
            setSpeed(200f); 
            setDefense(0);
            
            // NOVO: Define o dano
            this.damage = 7; 
        }
    }

    // Tipo 3: COGUSMELO (Inimigo Tanque)
    // AGORA HERDA DE ENEMY
    public static class cogusmelo extends Enemy { 
        public cogusmelo(float startX, float startY, float width, float height) { 
            // Chama o construtor de Enemy
            super(startX, startY, width, height); 
            
            setMaxHealth(50); 
            setSpeed(50f); 
            setDefense(5);
            
            // NOVO: Define o dano
            this.damage = 10; 
        }
    }
}