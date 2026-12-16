import java.util.Random;

public class Cloud extends GameElement {

    private static final String image = "/img/cloud.png";
    private static final Random random = new Random();
    private static final int directionY = 1; // vers le bas en Y
    private boolean expired;

    // pour la creation de nuage random
    private static final int minSize = 1;
    private static int maxWidth;
    private static int maxHeight;
    private static int randomWidth;
    private static int cloudWidth;
    private static int randomHeight;
    private static int cloudHeight;
    private static int maxPossibleX;
    private static int randomX;
    private static int cloudX;
    private static int cloudY;
    private static boolean isActive = true;

    public Cloud(int x, int y, int width, int height) {
        super(x, y, width, height, true);
        expired = false;
    }

    public boolean isExpired() {
        return expired;
    }

    @Override
    public void update(GameModel model, double refreshTime) {
        //descend en y
        setY(getY() + directionY);
        //si sort du bord alors expire 
        if (getY() >= model.getTotalLines()) {
            expired = true;
            return;
        }

    }

    @Override
    public String getImage() {
        return image;
    }

    public static Cloud createRandomSizeCloud(GameModel model) {

            maxWidth = model.getColumns();
            maxHeight = model.getZoneEnemy();

            // longueur
            randomWidth = random.nextInt(maxWidth);
            cloudWidth = randomWidth + minSize; //  minSize pour pas avoir 0

            // hauteur
            randomHeight = random.nextInt(maxHeight);
            cloudHeight = randomHeight + minSize; 

            // pos x
            maxPossibleX = maxWidth - cloudWidth;
            randomX = random.nextInt(maxPossibleX + 1);
            cloudX = randomX;

            cloudY = model.getZoneInfo();
            Cloud cloud = new Cloud(cloudX, cloudY, cloudWidth, cloudHeight);
            return cloud;

    }


    public static boolean isActive() {
        return isActive;
    }

    public static void setActive(boolean isactive) {
        isActive = isactive;
    }

}
