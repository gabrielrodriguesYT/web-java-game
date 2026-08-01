package com.rcleap;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.TimeUtils;

import java.util.Iterator;

public class Main extends ApplicationAdapter {

    private SpriteBatch batch;
    private Texture image, tNave, tEnemy, tMissile;
    private Sprite nave, missile;

    private float posX, posY;
    private float velocity;
    private float width, height;
    private float yMissile, xMissile;

    private boolean attack;
    private boolean gameover;

    private Array<Rectangle> enemies;
    private long lastEnemyTime;

    private int score;
    private int power;
    private int numEnemies;

    private BitmapFont bitmap;

    @Override
    public void create() {

        batch = new SpriteBatch();

        image = new Texture("bg.png");

        tNave = new Texture("spaceship.png");
        nave = new Sprite(tNave);

        tEnemy = new Texture("enemy.png");
        enemies = new Array<>();

        tMissile = new Texture("missile.png");
        missile = new Sprite(tMissile);

        posX = 0;
        posY = 0;

        velocity = 15;

        width = 1280;
        height = 720;

        yMissile = posY;
        xMissile = posX;

        attack = false;
        gameover = false;

        lastEnemyTime = 0;

        score = 0;
        power = 3;

        numEnemies = 999999999;

        // Fonte compatível com HTML/GWT
        bitmap = new BitmapFont();
    }

    @Override
    public void render() {

        moveNave();
        moveMissile();
        moveEnemies();

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        batch.begin();

        batch.draw(image, 0, 0, width, height);

        if (!gameover) {

            if (attack) {
                batch.draw(missile, xMissile + nave.getWidth(), yMissile - 12);
            }

            batch.draw(nave, posX, posY);

            for (Rectangle enemy : enemies) {
                batch.draw(tEnemy, enemy.x, enemy.y);
            }

            bitmap.draw(batch, "Score: " + score, 20, height - 20);
            bitmap.draw(batch, "Power: " + power, width - 150, height - 20);

        } else {

            bitmap.draw(batch, "Score: " + score, 20, height - 20);
            bitmap.draw(batch, "Game Over", width / 2 - 50, height / 2);

            if (Gdx.input.isKeyPressed(Input.Keys.ENTER)) {

                score = 0;
                power = 3;

                posX = 0;
                posY = 0;

                enemies.clear();

                gameover = false;
            }
        }

        batch.end();
    }

    @Override
    public void dispose() {

        batch.dispose();

        image.dispose();
        tNave.dispose();
        tEnemy.dispose();
        tMissile.dispose();

        bitmap.dispose();
    }

    private void moveNave() {

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)
            || Gdx.input.isKeyPressed(Input.Keys.D)) {

            if (posX < width - nave.getWidth()) {
                posX += velocity;
            }
        }

        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)
            || Gdx.input.isKeyPressed(Input.Keys.A)) {

            if (posX > 0) {
                posX -= velocity;
            }
        }

        if (Gdx.input.isKeyPressed(Input.Keys.UP)
            || Gdx.input.isKeyPressed(Input.Keys.W)) {

            if (posY < height - nave.getHeight()) {
                posY += velocity;
            }
        }

        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)
            || Gdx.input.isKeyPressed(Input.Keys.S)) {

            if (posY > 0) {
                posY -= velocity;
            }
        }
    }

    private void moveMissile() {

        if (Gdx.input.isKeyPressed(Input.Keys.SPACE) && !attack) {
            attack = true;
        }

        if (attack) {

            if (xMissile < width) {

                xMissile += 40;

            } else {

                xMissile = posX + nave.getWidth() / 2;
                yMissile = posY + nave.getHeight() / 2;

                attack = false;
            }

        } else {

            xMissile = posX;
            yMissile = posY;
        }
    }

    private void spawnEnemies() {

        Rectangle enemy = new Rectangle(
            width,
            MathUtils.random(0, height - tEnemy.getHeight()),
            tEnemy.getWidth(),
            tEnemy.getHeight());

        enemies.add(enemy);

        lastEnemyTime = TimeUtils.nanoTime();
    }

    private void moveEnemies() {

        if (TimeUtils.nanoTime() - lastEnemyTime > numEnemies) {
            spawnEnemies();
        }

        for (Iterator<Rectangle> iter = enemies.iterator(); iter.hasNext();) {

            Rectangle enemy = iter.next();

            enemy.x -= 600 * Gdx.graphics.getDeltaTime();

            if (colide(
                enemy.x, enemy.y, enemy.width, enemy.height,
                xMissile, yMissile,
                missile.getWidth(), missile.getHeight()) && attack) {

                score++;

                if (score % 10 == 0) {
                    numEnemies -= 100;
                }

                attack = false;

                iter.remove();
            }
            else if (colide(
                enemy.x, enemy.y, enemy.width, enemy.height,
                posX, posY,
                nave.getWidth(), nave.getHeight()) && !gameover) {

                power--;

                if (power <= 0) {
                    gameover = true;
                }

                iter.remove();
            }

            if (enemy.x + tEnemy.getWidth() < 0) {

                power--;

                if (power <= 0) {
                    gameover = true;
                }

                iter.remove();
            }
        }
    }

    private boolean colide(
        float x1, float y1, float w1, float h1,
        float x2, float y2, float w2, float h2) {

        return x1 + w1 > x2
            && x1 < x2 + w2
            && y1 + h1 > y2
            && y1 < y2 + h2;
    }
}
