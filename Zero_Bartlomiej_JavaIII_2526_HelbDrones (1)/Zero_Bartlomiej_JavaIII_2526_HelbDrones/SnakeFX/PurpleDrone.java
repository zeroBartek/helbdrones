import java.util.Random;

public class PurpleDrone extends Drone {

    private static final String image = "/img/purpleDrone.png";
    private static final Random random = new Random();

    private int directionX;
    private boolean goDown;
    private int targetY;

    private int minY;
    private int maxY;
    private int newX;
    private int newY;
    private int range;

    public PurpleDrone(int x, int y) {
        super(x, y);
        directionX = 1; // d'abord vers la droite (1 ou -1)
        goDown = false;
        targetY = y;
    }

    @Override
    public String getImage() {
        return image;
    }

    @Override
    protected void move(GameModel model, double refreshTime) {

        minY = model.getZoneInfo();
        maxY = model.getZoneInfo() + model.getZoneEnemy() - 1;

        // temps que le drone n'est pas au bord alors il ne peut pas descendre donc
        // goDown = false
        if (goDown == false) {

            newX = getX() + directionX;

            // si le drone est au bord
            if (newX < 0 || newX >= model.getColumns()) {
                goDown = true;

                // choisir Y au hasard pour faire descendre ou monter le drone
                range = maxY - minY + 1;
                targetY = minY + random.nextInt(range);

            } else {
                setX(newX);
            }
        } else if (goDown == true) {

            if (getY() == targetY) {
                goDown = false;
                directionX = -directionX; // changer de cote

            } else {

                newY = getY();
                //avancer en y
                if (getY() < targetY) {
                    newY = getY() + 1;
                } else if (getY() > targetY) {
                    newY = getY() - 1;
                }

                // pas sortir de la zone
                if (newY >= minY && newY <= maxY) {
                    setY(newY);
                }

            }
        }
    }
}
