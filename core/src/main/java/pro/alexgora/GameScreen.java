package pro.alexgora;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;

import static pro.alexgora.GameInfo.*;

public class GameScreen implements Screen {
    final DropGame game;

    private Texture backgroundTexture;
    private Texture bucketTexture;
    private Texture dropTexture;
    private Sound dropSound;
    private Music music;
    private Sprite bucketSprite;
    private final Vector2 touchPos = new Vector2();
    private final Array<Sprite> dropSprites = new Array<>();
    private float dropTimer;
    private final Rectangle bucketRectangle = new Rectangle();
    private final Rectangle dropRectangle = new Rectangle();
    private int dropsGathered;

    public GameScreen(final DropGame game) {
        this.game = game;

        // Загружаем ресурсы
        loadResources();
        setupBucket();
    }

    private void loadResources() {
        backgroundTexture = new Texture("background.png");
        bucketTexture = new Texture("bucket.png");
        dropTexture = new Texture("drop.png");
        dropSound = Gdx.audio.newSound(Gdx.files.internal("drop.mp3"));
        music = Gdx.audio.newMusic(Gdx.files.internal("music.mp3"));

        music.setLooping(true);
        music.setVolume(0.5f);
    }

    private void setupBucket() {
        bucketSprite = new Sprite(bucketTexture);
        bucketSprite.setSize(BUCKET_SIZE, BUCKET_SIZE);
        // Центрируем ведро по горизонтали
        bucketSprite.setX((WORLD_WIDTH - BUCKET_SIZE) / 2);
        bucketSprite.setY(0);
    }

    @Override
    public void show() {
        music.play();
    }

    @Override
    public void render(float delta) {
        input();
        logic(delta);
        draw();
    }

    private void input() {
        float delta = Gdx.graphics.getDeltaTime();

        // Клавиатурное управление
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            bucketSprite.translateX(BUCKET_SPEED * delta);
        } else if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            bucketSprite.translateX(-BUCKET_SPEED * delta);
        }

        // Тач/мышь управление
        if (Gdx.input.isTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY());
            game.viewport.unproject(touchPos);
            bucketSprite.setCenterX(touchPos.x);
        }
    }

    private void logic(float delta) {
        float worldWidth = game.viewport.getWorldWidth();
        float bucketWidth = bucketSprite.getWidth();

        // Ограничиваем движение ведра
        bucketSprite.setX(MathUtils.clamp(
            bucketSprite.getX(),
            0,
            worldWidth - bucketWidth
        ));

        // Обновляем прямоугольник ведра
        bucketRectangle.set(
            bucketSprite.getX(),
            bucketSprite.getY(),
            bucketWidth,
            bucketSprite.getHeight()
        );

        // Обновляем капли
        updateDrops(delta);

        // Создаем новые капли
        dropTimer += delta;
        if (dropTimer >= DROP_SPAWN_INTERVAL) {
            dropTimer = 0;
            createDroplet();
        }
    }

    private void updateDrops(float delta) {
        for (int i = dropSprites.size - 1; i >= 0; i--) {
            Sprite dropSprite = dropSprites.get(i);
            float dropWidth = dropSprite.getWidth();
            float dropHeight = dropSprite.getHeight();

            // Движение капли вниз
            dropSprite.translateY(-DROP_SPEED * delta);

            // Обновляем прямоугольник капли
            dropRectangle.set(
                dropSprite.getX(),
                dropSprite.getY(),
                dropWidth,
                dropHeight
            );

            // Проверяем выход за границы
            if (dropSprite.getY() < -dropHeight) {
                dropSprites.removeIndex(i);
            }
            // Проверяем коллизию с ведром
            else if (bucketRectangle.overlaps(dropRectangle)) {
                dropSprites.removeIndex(i);
                dropSound.play();
                dropsGathered++;
            }
        }
    }

    private void draw() {
        ScreenUtils.clear(Color.BLACK);
        game.viewport.apply();
        game.batch.setProjectionMatrix(game.viewport.getCamera().combined);
        game.batch.begin();

        float worldWidth = game.viewport.getWorldWidth();
        float worldHeight = game.viewport.getWorldHeight();

        // Рисуем фон
        game.batch.draw(backgroundTexture, 0, 0, worldWidth, worldHeight);

        // Рисуем ведро
        bucketSprite.draw(game.batch);

        // Рисуем счет
        game.font.draw(game.batch, "Score: " + dropsGathered, 0.5f, worldHeight - 0.3f);

        // Рисуем все капли
        for (Sprite dropSprite : dropSprites) {
            dropSprite.draw(game.batch);
        }

        game.batch.end();
    }

    private void createDroplet() {
        float worldWidth = game.viewport.getWorldWidth();

        Sprite dropSprite = new Sprite(dropTexture);
        dropSprite.setSize(DROP_SIZE, DROP_SIZE);
        dropSprite.setX(MathUtils.random(0f, worldWidth - DROP_SIZE));
        dropSprite.setY(WORLD_HEIGHT);
        dropSprites.add(dropSprite);
    }

    @Override
    public void resize(int width, int height) {
        game.viewport.update(width, height, true);
    }

    @Override
    public void pause() {
        if (music != null && music.isPlaying()) {
            music.pause();
        }
    }

    @Override
    public void resume() {
        if (music != null && !music.isPlaying()) {
            music.play();
        }
    }

    @Override
    public void hide() {
        // Можно остановить музыку при скрытии экрана
    }

    @Override
    public void dispose() {
        backgroundTexture.dispose();
        bucketTexture.dispose();
        dropTexture.dispose();
        dropSound.dispose();
        music.dispose();
        dropSprites.clear();
    }
}
