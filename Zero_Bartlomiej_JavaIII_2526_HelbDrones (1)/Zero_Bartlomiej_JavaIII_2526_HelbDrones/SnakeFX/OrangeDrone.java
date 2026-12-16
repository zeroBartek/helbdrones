import java.util.Random;

public class OrangeDrone extends Drone {

    private static final String image = "/img/orangeDrone.png";
    private static final Random random = new Random();

    private int targetX;
    private int targetY;
    private int nextX;
    private int nextY;
    private int minY;
    private int maxY;
    private int maxX;
    private int rangeY;
    private int randomY;

    public OrangeDrone(int x, int y) {
        super(x, y);
        targetX = x;
        targetY = y;
    }

    @Override
    public String getImage() {
        return image;
    }

    @Override
    protected void move(GameModel model, double refreshTime) {
        // si il est arriver sur target
        if (getX() == targetX && getY() == targetY) {
            newTarget(model);
            return;
        }

        nextX = getX();
        nextY = getY();

        //avance en x et y 
        if (getX() < targetX) {
            nextX = getX() + 1;
        } else if (getX() > targetX) {
            nextX = getX() - 1;
        } else {
            if (getY() < targetY) {
                nextY = getY() + 1;
            } else if (getY() > targetY) {
                nextY = getY() - 1;
            }
        }

        minY = model.getZoneInfo();
        maxY = model.getZoneInfo() + model.getZoneEnemy() - 1;

        //pas sortir du bord
        if (nextY < minY) {
            return;
        }
        if (nextY > maxY) {
            return;
        }
        setX(nextX);
        setY(nextY);
    }

    private void newTarget(GameModel model) {

        minY = model.getZoneInfo();
        maxY = model.getZoneInfo() + model.getZoneEnemy() - 1;
        maxX = model.getColumns();

        targetX = random.nextInt(maxX);

        rangeY = maxY - minY + 1;
        randomY = random.nextInt(rangeY);
        targetY = minY + randomY;
    }
}