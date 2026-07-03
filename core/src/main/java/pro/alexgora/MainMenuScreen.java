package pro.alexgora;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.ScreenUtils;

import static pro.alexgora.GameInfo.*;

public class MainMenuScreen implements Screen {
    final DropGame game;

    public MainMenuScreen(final DropGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        // Можно добавить музыку для меню
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(Color.BLACK);

        game.viewport.apply();
        game.batch.setProjectionMatrix(game.viewport.getCamera().combined);

        game.batch.begin();
        // Рисуем текст
        game.font.draw(game.batch, "Welcome to Drop!!!", 1, 4.5f);
        game.font.draw(game.batch, "Tap anywhere to begin!", 1, 4f);

        // Дополнительная информация
        game.font.draw(game.batch, "Use arrow keys or touch", 1, 3.5f);
        game.font.draw(game.batch, "to control the bucket", 1, 3f);
        game.batch.end();

        // Переход в игру по тапу/клику
        if (Gdx.input.isTouched()) {
            game.setScreen(new GameScreen(game));
            dispose();
        }
    }

    @Override
    public void resize(int width, int height) {
        game.viewport.update(width, height, true);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        // Ничего не нужно очищать, так как используем общие ресурсы из DropGame
    }
}
