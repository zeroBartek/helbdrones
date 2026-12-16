import java.util.Random;

public class BlueDrone extends Drone {

    private static final String image = "/img/blueDrone.png";
    private static final Random random = new Random();

    private int targetX;
    private int targetY;
    private int nextX;
    private int nextY;

    private boolean isTargetUnderCloud;

    private int minY;
    private int maxY;

    private int cloudX;
    private int cloudY;
    private int cloudWidth;
    private int cloudHeight;
    private int randomX;
    private int randomY;

    public BlueDrone(int x, int y) {
        super(x, y);
        targetX = x;
        targetY = y;
        isTargetUnderCloud = false;
    }

    @Override
    public String getImage() {
        return image;
    }

    @Override
    protected void move(GameModel model, double refreshTime) {

        Cloud cloud = model.getCloud();
        if (cloud == null) {
            return;
        }

        // si pos target est toujours sous nuage ?
        if (targetX >= cloud.getX() && targetX < cloud.getX() + cloud.getWidth() && targetY >= cloud.getY()
                && targetY < cloud.getY() + cloud.getHeight()) {
            isTargetUnderCloud = true;
        }else {
            isTargetUnderCloud = false;
        }

        // si pas en dessous du nuage alors choisir une position qui l'est
        if (isTargetUnderCloud == false) {
            
            //pos du nuage
            cloudX = cloud.getX();
            cloudY = cloud.getY();
            //taille du nuage
            cloudWidth = cloud.getWidth();
            cloudHeight = cloud.getHeight();

            //random position en dessous du nuage
            randomX = random.nextInt(cloudWidth);
            randomY = random.nextInt(cloudHeight);

            targetX = cloudX + randomX;
            targetY = cloudY + randomY;
        }

        // bouger
        nextX = getX();
        nextY = getY();

        if (getX() < targetX) {
            nextX = getX() + 1;
        } else if (getX() > targetX) {
            nextX = getX() - 1;
        } else if (getY() < targetY) {
            nextY = getY() + 1;
        } else if (getY() > targetY) {
            nextY = getY() - 1;
        }

        // rester dans la zone
        minY = model.getZoneInfo();
        maxY = model.getZoneInfo() + model.getZoneEnemy() - 1;

        //pas sortir de la zone
        if (nextY < minY || nextY > maxY) {
            return;
        }
        if (nextX < 0 || nextX >= model.getColumns()) {
            return;
        }

        setX(nextX);
        setY(nextY);
    }
}
