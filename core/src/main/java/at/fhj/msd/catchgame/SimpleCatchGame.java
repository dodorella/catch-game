package at.fhj.msd.catchgame;


import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.TimeUtils;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.audio.Music;


import java.sql.PreparedStatement;
import java.util.Iterator;

public class SimpleCatchGame extends ApplicationAdapter {

    ShapeRenderer shapeRenderer;

    Rectangle player;
    Array<Circle> drops;

    long lastDropTime;
    int score;

    SpriteBatch batch;
    BitmapFont font;

    Texture playerTexture;
    Texture foodTexture;
    Texture backgroundTexture;
    Texture heartTexture;
    Music backgroundMusic;

    int lives = 3;
    boolean gameOver = false;

    public void create() {
        shapeRenderer = new ShapeRenderer();

        player = new Rectangle();
        player.x = 400 - 32;
        player.y = 20;
        player.width = 64;
        player.height = 64;


        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(2);
        playerTexture = new Texture("player.png");
        foodTexture = new Texture("cookie.png");
        backgroundTexture = new Texture("background.png");
        heartTexture = new Texture("heart.png");
        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("music.mp3"));

        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(0.3f);
        backgroundMusic.play();

        drops = new Array<>();
        lastDropTime = TimeUtils.nanoTime();
        spawnDrop();
    }

    public void render() {
        if (gameOver) {
            drawGameOver();


        if (Gdx.input.isKeyPressed(Input.Keys.R)) {
            restart();
        }

        return;
    }
        input();

        update();

        draw();
    }

    public void input() {
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT))
            player.x -= 300 * Gdx.graphics.getDeltaTime();

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT))
            player.x += 300 * Gdx.graphics.getDeltaTime();

        if (player.x < 0) player.x = 0;
        if (player.x > 800 - player.width) player.x = 800 - player.width;
    }

    public void update() {
        if (TimeUtils.nanoTime() - lastDropTime > 1_000_000_000) {
            spawnDrop();
        }

        Iterator<Circle> iter = drops.iterator();

        while (iter.hasNext()) {
            Circle drop = iter.next();

            drop.y -= 200 * Gdx.graphics.getDeltaTime();

            Rectangle dropHitbox = new Rectangle(
                drop.x - drop.radius,
                drop.y - drop.radius,
                drop.radius * 2,
                drop.radius * 2
            );

            if (dropHitbox.overlaps(player)) {
                score++;
                iter.remove();
                System.out.println("Score: " + score);
            }

            if (dropHitbox.y + dropHitbox.height < 0) {
                iter.remove();
                lives--;

                if (lives <= 0) {
                    gameOver = true;
                }
            }
        }

    }

    public void draw() {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();

        batch.draw(backgroundTexture,
            0,
            0,
                Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight()
            );

        batch.draw(playerTexture,
            player.x,
            player.y,
            player.width,
            player.height);

        for (Circle drop : drops) {
            batch.draw(foodTexture,
                drop.x - drop.radius,
                drop.y - drop.radius,
                drop.radius * 2,
                drop.radius * 2);
        }

        for (int i = 0; i < lives; i++) {
            batch.draw(heartTexture,
                20 + i * 40,
                Gdx.graphics.getHeight() - 50,
                32,
                32);
        }

        font.draw(batch,
            "Score: " + score,
            Gdx.graphics.getWidth() - 140,
            Gdx.graphics.getHeight() - 20);

        batch.end();
        }


    public void spawnDrop() {
        Circle drop = new Circle();
        drop.x = (float) Math.random() * (Gdx.graphics.getWidth());
        drop.y = Gdx.graphics.getHeight();
        drop.radius = 16;

        drops.add(drop);
        lastDropTime = TimeUtils.nanoTime();
    }

    public void dispose() {
        shapeRenderer.dispose();

        batch.dispose();
        font.dispose();
        backgroundTexture.dispose();
        heartTexture.dispose();
    }

    private void drawGameOver() {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();


        font.draw(batch, "GAME OVER",
            Gdx.graphics.getWidth() / 2 - 80,
            Gdx.graphics.getHeight() / 2 + 20);

        font.draw(batch, "Score: " + score,
            Gdx.graphics.getWidth() / 2 - 80,
            Gdx.graphics.getHeight() / 2 - 20);

        font.draw(batch, "Press R to restart",
            Gdx.graphics.getWidth() / 2 - 120,
            Gdx.graphics.getHeight() / 2 - 60);

        batch.end();
    }


    private void restart() {
        score = 0;
        lives = 3;
        gameOver = false;

        player.x = 400 - 32;

        drops.clear();

        lastDropTime = TimeUtils.nanoTime();

        spawnDrop();
    }
}
