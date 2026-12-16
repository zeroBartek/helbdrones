import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

public class GameView {

    private static final int maxLvl = 4;

    private final Pane root;
    private final Canvas canvas;

    private final int squareSize;
    private final int rows;
    private final int columns;

    private final Image pilotHeartImage;
    private final Image baseHeartImage;
    private final Image[] levelImages;

    public GameView(int squareSize, int rows, int columns) {
        this.squareSize = squareSize;
        this.rows = rows;
        this.columns = columns;

        canvas = new Canvas(columns * squareSize, rows * squareSize);
        root = new Pane(canvas);

        pilotHeartImage = new Image("file:img/playerLife.png");
        baseHeartImage = new Image("file:img/baseLife.png");

        levelImages = new Image[maxLvl];
        levelImages[0] = new Image("file:img/lvl1.png");
        levelImages[1] = new Image("file:img/lvl2.png");
        levelImages[2] = new Image("file:img/lvl3.png");
        levelImages[3] = new Image("file:img/lvl4.png");
    }

    public Parent getRoot() {
        return root;
    }

    public void render(GameModel model) {

        GraphicsContext gc = canvas.getGraphicsContext2D();
        //nettoie la zone d affichage
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        //divise les zones
        drawZones(gc, model);
        //trasse la grille
        drawGrid(gc);
        //dessine la zone info
        drawInfo(gc, model);

        //dessine les game elements
        drawGameElement(gc, model.getBase(), model);
        drawGameElement(gc, model.getPilot(), model);

        for (Projectile projectile : model.getProjectiles()) {
            drawGameElement(gc, projectile, model);
        }

        for (Drone d : model.getDrones()) {
            drawGameElement(gc, d, model);
        }

        Cloud cloud = model.getCloud();
        if (cloud != null) {
            drawGameElement(gc, cloud, model);
        }

        PhilosopheStone stone = model.getStone();
        if (stone != null) {
            drawGameElement(gc, stone, model);
        }

        AutoProjectile autoItem = model.getAutoProjectile();
        if (autoItem != null) {
            drawGameElement(gc, autoItem, model);
        }

        if (model.getLeftTeleporter().isTeleporterEnabled()
                && model.getRightTeleporter().isTeleporterEnabled()) {
            drawGameElement(gc, model.getLeftTeleporter(), model);
            drawGameElement(gc, model.getRightTeleporter(), model);
        }
    }

    private void drawGameElement(GraphicsContext gc, GameElement element, GameModel model) {

        if (element == null) return;

        // Base vulnérable ou touchee
        if (element instanceof Base) {
            Base b = (Base) element;

            if (b.isVulnerable()) {
                gc.setFill(Color.LIMEGREEN);
                gc.fillRect(b.getX() * squareSize, b.getY() * squareSize,
                        b.getWidth() * squareSize, b.getHeight() * squareSize);

            } else if (b.isAlreadyHit()) {
                gc.setFill(Color.RED);
                gc.fillRect(b.getX() * squareSize, b.getY() * squareSize,
                        b.getWidth() * squareSize, b.getHeight() * squareSize);
            }
        }

        // Pilote invincible
        if (element instanceof Pilot) {
            Pilot p = (Pilot) element;
            if (p.isInvincible()) {
                gc.setFill(Color.RED);
                gc.fillRect(p.getX() * squareSize, p.getY() * squareSize,
                       squareSize, squareSize);
            }
        }

        // Dessin de l’image 
        Image img = new Image(getClass().getResourceAsStream(element.getImage()));
        gc.drawImage(img,
                element.getX() * squareSize,
                element.getY() * squareSize,
                element.getWidth() * squareSize,
                element.getHeight() * squareSize);
    }

    private void drawZones(GraphicsContext gc, GameModel model) {

        double width = canvas.getWidth();

        gc.setFill(Color.DARKSLATEGRAY);
        gc.fillRect(0, 0, width, model.getZoneInfo() * squareSize);

        gc.setFill(Color.BLACK);
        gc.fillRect(0, model.getZoneInfo() * squareSize,
                width, model.getZoneEnemy() * squareSize);

        gc.setFill(Color.DARKGREEN);
        gc.fillRect(0,
                (model.getZoneInfo() + model.getZoneEnemy()) * squareSize,
                width, model.getZonePilot() * squareSize);
    }

    private void drawGrid(GraphicsContext gc) {

        gc.setStroke(Color.DARKGRAY);

        for (int r = 0; r <= rows; r++) {
            gc.strokeLine(0, r * squareSize,
                    columns * squareSize, r * squareSize);
        }

        for (int c = 0; c <= columns; c++) {
            gc.strokeLine(c * squareSize, 0,
                    c * squareSize, rows * squareSize);
        }
    }

    private void drawInfo(GraphicsContext gc, GameModel model) {

        int heartSize = squareSize;
        int y = 5;

        // HP du pilote
        int pilotHp = model.getPilot().getHp();
        for (int i = 0; i < pilotHp; i++) {
            gc.drawImage(pilotHeartImage,
                    10 + i * (heartSize + 5),
                    y, heartSize, heartSize);
        }

        // Image du niveau
        int lvl = model.getLvl();
        if (lvl >= 1 && lvl <= maxLvl) {

            Image lvlImg = levelImages[lvl - 1];

            double imgW = squareSize * 2.5;
            double imgH = squareSize;
            double x = canvas.getWidth() / 2 - imgW / 2;

            gc.drawImage(lvlImg, x, y, imgW, imgH);
        }

        // HP de la base
        int baseHp = model.getBase().getHp();
        for (int i = 0; i < baseHp; i++) {
            gc.drawImage(baseHeartImage,
                    canvas.getWidth() - (i + 1) * (heartSize + 5),
                    y, heartSize, heartSize);
        }
    }
}
