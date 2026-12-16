public abstract class Drone extends GameElement {

    private int hp = 1;
    private double shootTimer = 0;
    private static int width = 1;
    private static int height = 1;
    private double shootingCooldown = 1;
    protected boolean frozen = false;

    public Drone(int x, int y) {
        super(x, y, width, height, false);
    }

    public int getHp() {
        return hp;
    }

    public boolean isDead() {
        if (hp <= 0) {
            return true;
        } else {
            return false;
        }
    }

    public void loseHp() {
        hp--;
    }

    @Override
    public void update(GameModel model, double refreshTime) {

        // tirer puis attendre 1sec avant de retirer
        shootTimer = shootTimer - refreshTime;
        if (shootTimer <= 0) {
            shoot(model);
            //remet le cooldown a l'initial
            shootTimer = shootingCooldown;
        }

        if (frozen == false) {
            move(model, refreshTime);
        }
    }

    protected abstract void move(GameModel model, double refreshTime);

    protected void shoot(GameModel model) {

        // position du projectile en dessous du drone
        int projectileX = getX();
        int projectileY = getY() + 1;

        int directionY = 1; // vers le bas en Y
        boolean fromEnemy = true;

        Projectile projectile = new Projectile(projectileX, projectileY, directionY, fromEnemy);
        model.addProjectile(projectile);
    }

    public void freeze() {
        frozen = true;
    }

    public void unfreeze() {
        frozen = false;
    }

    public boolean isFrozen() {
        return frozen;
    }
}
