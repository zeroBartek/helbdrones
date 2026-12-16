public class Pilot extends GameElement {

    private int hp = 3;
    public static final double shootingCooldown = 0.5;
    private static final String image = "/img/pilot.png";
    private int direction = 0;
    private boolean shooting = false;
    private double shootTimer = 0;
    private static int width = 1;
    private static int height = 1;
    private int newX;
    private boolean invincible = false;
    private boolean hasAutoProjectile = false;

    public Pilot(int x, int y) {
        super(x, y, width, height, true);
    }

    public int getHp() {
        return hp;
    }

    public void goLeft() {
        direction = -1;
    }

    public void goRight() {
        direction = 1;
    }

    public void stop() {
        direction = 0;
    }

    public void setShooting(boolean isShooting) {
        shooting = isShooting;
    }

    @Override
    public void update(GameModel model, double refreshTime) {
        // si le player est en mouvement (0= ne bouge pas, 1 = vers la droite et -1 =
        // vers la gauche)
        if (direction != 0) {
            newX = getX() + direction;
            // pas sortir du cadre
            if (newX < 0) {
                newX = 0;
            } else if (newX >= model.getColumns()) {
                newX = model.getColumns() - 1;
            }
            setX(newX);

        }
        // tir cooldown
        shootTimer = shootTimer - refreshTime;
        // si tir cooldown fini et tire (le bouton up) alors on tire
        if (shooting == true & shootTimer <= 0) {
            shoot(model);
            // on remet le cooldown a l'initial
            shootTimer = shootingCooldown;
        }
    }

    private void shoot(GameModel model) {
        // spawn au dessus
        int projectileX = getX();
        int projectileY = getY() - 1;

        int directionY = -1; // direction du missile en Y vers le haut
        boolean fromEnemy = false;

        Projectile projectile = new Projectile(projectileX, projectileY, directionY, fromEnemy);
        model.addProjectile(projectile);
    }

    @Override
    public String getImage() {
        return image;
    }

    public void loseHp() {
        if (invincible == false) {
            hp--;
        }

    }

    public void setInvincible(boolean invincible) {
        this.invincible = invincible;

    }

    public boolean isInvincible() {
        return invincible;
    }

    public boolean hasAutoProjectile() {
        return hasAutoProjectile;
    }

    public void setAutoProjectile(boolean hasAutoProjectile) {
        this.hasAutoProjectile = hasAutoProjectile;
    }

    public void useAutoProjectile() {
        hasAutoProjectile = false;
    }

    public void setHP(int hp) {
        this.hp = hp;
    }

    public void switchVulnerability() {
        if (isInvincible() == true) {
            setInvincible(false);
        } else {
            setInvincible(true);
        }
    }

}
