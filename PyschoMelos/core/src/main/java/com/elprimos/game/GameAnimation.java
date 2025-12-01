package com.elprimos.game;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class GameAnimation {
    
    private Animation<TextureRegion> animation;
    private float stateTime;
    private Texture sheet;
    
    // Construtor
    public GameAnimation(String path, int cols, int rows, float frameDuration, Animation.PlayMode mode) {
        this.sheet = new Texture(path);
        TextureRegion[][] tmp = TextureRegion.split(sheet, 
                                                    sheet.getWidth() / cols,
                                                    sheet.getHeight() / rows);
        
        TextureRegion[] frames = new TextureRegion[cols * rows];
        int index = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                frames[index++] = tmp[i][j];
            }
        }
        
        this.animation = new Animation<TextureRegion>(frameDuration, frames);
        this.animation.setPlayMode(mode);
        this.stateTime = 0f;
    }

    public void update(float deltaTime) {
        stateTime += deltaTime;
    }

    public void resetStateTime() {
        this.stateTime = 0f;
    }

    public TextureRegion getCurrentFrame() {
        return animation.getKeyFrame(stateTime, animation.getPlayMode() == Animation.PlayMode.LOOP);
    }

    public Texture getSheet() {
        return sheet;
    }
    
    public Animation<TextureRegion> getAnimation() {
        return animation;
    }
    
    public float getStateTime() {
        return stateTime;
    }

    public void dispose() {
        if (sheet != null) {
            sheet.dispose();
        }
    }
}