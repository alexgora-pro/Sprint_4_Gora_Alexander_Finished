package pro.alexgora;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

// Импортируем все константы из GameInfo статически
import static pro.alexgora.GameInfo.*;

public class MyGdxGameV1 implements ApplicationListener {
    // Ресурсы
    private Texture backgroundTexture;
    private Texture bucketTexture;
    private Texture dropTexture;
    private Sound dropSound;
    private Music music;
    private SpriteBatch spriteBatch;
    private FitViewport viewport;

    // Игровые объекты
    private Sprite bucketSprite;
    private final Array<Sprite> dropSprites = new Array<>();
    private float dropTimer;

    // Вспомогательные объекты для коллизий
    private final Rectangle bucketRectangle = new Rectangle();
    private final Rectangle dropRectangle = new Rectangle();
    private final Vector2 touchPos = new Vector2();

    // Счетчик очков (дополнительно)
    private int score;

    @Override
    public void create() {
        loadResources();
        setupViewport();
        setupBucket();
        setupAudio();
        score = 0;
    }

    private void loadResources() {
        backgroundTexture = new Texture("background.png");
        bucketTexture = new Texture("bucket.png");
        dropTexture = new Texture("drop.png");
        dropSound = Gdx.audio.newSound(Gdx.files.internal("drop.mp3"));
        music = Gdx.audio.newMusic(Gdx.files.internal("music.mp3"));
        spriteBatch = new SpriteBatch();
    }

    private void setupViewport() {
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT);
    }

    private void setupBucket() {
        bucketSprite = new Sprite(bucketTexture);
        bucketSprite.setSize(BUCKET_SIZE, BUCKET_SIZE);
        // Центрируем ведро по горизонтали
        bucketSprite.setX((WORLD_WIDTH - BUCKET_SIZE) / 2);
        bucketSprite.setY(0);
    }

    private void setupAudio() {
        music.setLooping(true);
        music.setVolume(0.5f);
        music.play();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render() {
        input();
        logic();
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
            viewport.unproject(touchPos);
            // Центрируем ведро по X относительно точки касания
            bucketSprite.setCenterX(touchPos.x);
        }
    }

    private void logic() {
        float delta = Gdx.graphics.getDeltaTime();
        float worldWidth = viewport.getWorldWidth();
        float bucketWidth = bucketSprite.getWidth();

        // Ограничиваем движение ведра в пределах экрана
        bucketSprite.setX(MathUtils.clamp(
            bucketSprite.getX(),
            0,
            worldWidth - bucketWidth
        ));

        // Обновляем прямоугольник ведра для коллизий
        bucketRectangle.set(
            bucketSprite.getX(),
            bucketSprite.getY(),
            bucketWidth,
            bucketSprite.getHeight()
        );

        // Обновляем капли и проверяем коллизии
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

            // Обновляем прямоугольник капли для коллизий
            dropRectangle.set(
                dropSprite.getX(),
                dropSprite.getY(),
                dropWidth,
                dropHeight
            );

            // Проверяем, не вышла ли капля за пределы экрана
            if (dropSprite.getY() < -dropHeight) {
                dropSprites.removeIndex(i);
            }
            // Проверяем коллизию с ведром
            else if (bucketRectangle.overlaps(dropRectangle)) {
                dropSprites.removeIndex(i);
                dropSound.play();
                score++; // Увеличиваем счет при сборе капли
                System.out.println("Score: " + score); // Выводим счет в консоль
            }
        }
    }

    private void draw() {
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        spriteBatch.setProjectionMatrix(viewport.getCamera().combined);
        spriteBatch.begin();

        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        // Рисуем фон
        spriteBatch.draw(backgroundTexture, 0, 0, worldWidth, worldHeight);

        // Рисуем ведро
        bucketSprite.draw(spriteBatch);

        // Рисуем все капли
        for (Sprite dropSprite : dropSprites) {
            dropSprite.draw(spriteBatch);
        }

        spriteBatch.end();
    }

    private void createDroplet() {
        float worldWidth = viewport.getWorldWidth();

        Sprite dropSprite = new Sprite(dropTexture);
        dropSprite.setSize(DROP_SIZE, DROP_SIZE);
        dropSprite.setX(MathUtils.random(0f, worldWidth - DROP_SIZE));
        dropSprite.setY(WORLD_HEIGHT);
        dropSprites.add(dropSprite);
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
    public void dispose() {
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (bucketTexture != null) bucketTexture.dispose();
        if (dropTexture != null) dropTexture.dispose();
        if (dropSound != null) dropSound.dispose();
        if (music != null) music.dispose();
        if (spriteBatch != null) spriteBatch.dispose();
        dropSprites.clear();
    }
}
