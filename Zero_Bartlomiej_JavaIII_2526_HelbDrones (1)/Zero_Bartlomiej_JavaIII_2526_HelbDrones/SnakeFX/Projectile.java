public class Projectile extends GameElement {

    private final int dirY; // -1 ou +1
    private final boolean fromEnemy;
    public static final double speed = 10;
    private static final String imageProjectile = "/img/playerProjectile.png";
    private static final String imageEnemyProjectile = "/img/enemyProjectile.png";
    private boolean expired = false;
    private static int width = 1;
    private static int height = 1;

    public Projectile(int x, int y, int dirY, boolean fromEnemy) {
        super(x, y, width, height, false);
        this.dirY = dirY;
        this.fromEnemy = fromEnemy;
    }

    public boolean isFromEnemy() {
        return fromEnemy;
    }

    public boolean isExpired() {
        return expired;
    }

    public void update(GameModel model, double refreshTime) {
        // le set permet d'avancer(position +/-1)
        setY(getY() + dirY);
        // verif si le missile n'est pas hors bord
        if (getY() < 0 || getY() >= model.getTotalLines()) {
            expired = true;
        }

    }

    @Override
    public String getImage() {
        if (fromEnemy == false) {
            return imageProjectile;
        } else {
            return imageEnemyProjectile;
        }

    }

    public void setExpired(boolean value) {
        this.expired = value;
    }
}
