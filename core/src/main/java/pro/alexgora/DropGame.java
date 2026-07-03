package pro.alexgora;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;

import static pro.alexgora.GameInfo.*;

public class DropGame extends Game {
    public SpriteBatch batch;
    public BitmapFont font;
    public FitViewport viewport;

    @Override
    public void create() {
        batch = new SpriteBatch();
        font = new BitmapFont();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT);

        // Увеличиваем шрифт в 2-3 раза
        font.setUseIntegerPositions(false);
        // Простое масштабирование
        font.getData().setScale(0.03f);

        // ИЛИ масштабирование относительно размера экрана:
        // float scale = viewport.getWorldHeight() / Gdx.graphics.getHeight() * 3;
        // font.getData().setScale(scale);

        this.setScreen(new MainMenuScreen(this));
    }

    @Override
    public void render() {
        super.render();
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
    }
}
