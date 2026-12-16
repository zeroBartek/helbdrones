import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameModel {

    private static final int columns = 15;
    private static final int zoneInfo = 2;
    private static final int zoneEnemy = 10;
    private static final int zonePilot = 3;

    private static final int totalLines = zoneInfo + zoneEnemy + zonePilot;
    private static final int minZonePilot = zoneInfo + zoneEnemy;

    private static final double refreshTime = 0.2;
    private static final int maxlvl = 4;

    private final Pilot pilot;
    private final Base base;
    private final List<Projectile> projectiles;

    private Cloud cloud;
    private PhilosopheStone stone;
    private AutoProjectile autoProjectile;
    private int chanceToSpawnStone = 4;
    private int chanceToSpawnProjectile = 5;

    private final Teleporter leftTeleporter;
    private final Teleporter rightTeleporter;

    private int lvl = 1;

    private final Random random = new Random();

    private boolean endGame = false;

    public GameModel() {
        pilot = new Pilot(columns / 2, minZonePilot + 1);
        base = new Base((columns / 2) - 1, zoneInfo + (zoneEnemy / 2) - 1);

        projectiles = new ArrayList<>();

        cloud = Cloud.createRandomSizeCloud(this);

        leftTeleporter = new Teleporter(0, minZonePilot, true);
        rightTeleporter = new Teleporter(columns - 1, minZonePilot, false);

        base.spawnDronesByLevel(lvl);
    }

    public void update() {

        if (pilot.getHp() <= 0) {
            endGame = true;
        }

        pilot.update(this, refreshTime);

        // activation des effets de la pierre
        if (stone != null && pilot.getX() == stone.getX() && pilot.getY() == stone.getY()) {
            stone.applyEffects(pilot, this);
        }

        // recupere le projectile teleguide
        if (autoProjectile != null && pilot.getX() == autoProjectile.getX() && pilot.getY() == autoProjectile.getY()) {
            pilot.setAutoProjectile(true);
            autoProjectile = null;
        }

        // Teleport le joueur si mm position
        if (pilot.getX() == leftTeleporter.getX()) {
            leftTeleporter.handleTeleport(this, pilot);
        } else if (pilot.getX() == rightTeleporter.getX()) {
            rightTeleporter.handleTeleport(this, pilot);
        }

        if (stone != null) {
            stone.update(this, refreshTime);
        }

        for (Drone d : base.getDrones()) {
            d.update(this, refreshTime);
        }

        // update projectiles + update du respawn des drones
        updateProjectiles(refreshTime);
        base.updateRespawns(refreshTime, lvl, this);

        // gestion nuages
        if (cloud != null) {
            cloud.update(this, refreshTime);
            if (cloud.isExpired()) {
                if (Cloud.isActive()) {
                    cloud = Cloud.createRandomSizeCloud(this);
                } else {
                    cloud = null;
                }
                trySpawnAutoProjectile(); // drop item après nuage
            }
        } else {
            if (Cloud.isActive()) {
                cloud = Cloud.createRandomSizeCloud(this);
            }
        }

        // verifie si vulnerable sinon reste invulnerable
        base.switchVulnerability();

        // Level up
        if (base.getHp() <= 0) {
            nextLevel();
        }
    }

    public void addProjectile(Projectile projectile) {
        projectiles.add(projectile);
    }

    public void shootAutoProjectile() {
        if (!pilot.hasAutoProjectile())
            return;

        AutoProjectile p = new AutoProjectile(pilot.getX(), pilot.getY() - 1);
        addProjectile(p);
        pilot.useAutoProjectile();
    }

    private void updateProjectiles(double refreshTime) {

        List<Projectile> toRemove = new ArrayList<>();
        List<Drone> dronesToRemove = new ArrayList<>();

        for (Projectile p : projectiles) {
            p.update(this, refreshTime);

            // verifie si le projectile est toujours dans la zone de jeu
            if (p.isExpired()) {
                toRemove.add(p);
                continue;
            }

            // si projectile ennemi touche pilote
            if (p.isFromEnemy() == true) {
                if (!pilot.isInvincible() && p.getX() == pilot.getX() && p.getY() == pilot.getY()) {
                    pilot.loseHp();
                    toRemove.add(p);
                }
                continue;
            }

            // projectile joueur touche drone
            for (Drone d : base.getDrones()) {
                if (p.getX() == d.getX() && p.getY() == d.getY()) {

                    d.loseHp();
                    toRemove.add(p);

                    // si drone mort alors on le retire + son respawn
                    if (d.isDead()) {
                        dronesToRemove.add(d);
                        base.planRespawn(d.getClass());
                    }
                    break;
                }
            }

            // projectile joueur touche base
            if (p.getX() >= base.getX() && p.getX() < base.getX() + base.getWidth()
                    && p.getY() >= base.getY() && p.getY() < base.getY() + base.getHeight()) {
                if (base.isVulnerable()) {
                    // prend un shot
                    base.oneShotOnBase();
                    toRemove.add(p);
                }
            }
        }

        projectiles.removeAll(toRemove);
        base.getDrones().removeAll(dronesToRemove);
    }

    public void trySpawnAutoProjectile() {
        // 1 chance sur 5 de spawn
        if (random.nextInt(chanceToSpawnProjectile) != 0)
            return;
        createAutoProjectile();
    }

    public void createAutoProjectile() {
        if (autoProjectile != null)
            return;
        if (pilot.hasAutoProjectile())
            return;
        // position du projectile
        int x = random.nextInt(columns);
        int y = pilot.getY();
        autoProjectile = new AutoProjectile(x, y);
    }

    public void trySpawnStone() {
        //1 chance sur 4
        if (random.nextInt(chanceToSpawnStone) != 0)
            return;
        createRandomStone();
    }

    public void createRandomStone() {
        if (stone != null)
            return;
        // position de la pierre
        int x = random.nextInt(columns);
        int y = pilot.getY();

        int r = random.nextInt(3);
        String color;
        if (r == 0)
            color = "Yellow";
        else if (r == 1)
            color = "Orange";
        else
            color = "Red";

        stone = new PhilosopheStone(x, y, color);
    }

    private void nextLevel() {
        if (lvl >= maxlvl && base.getDrones().isEmpty()) {
            endGame = true;
        }

        lvl++;
        base.resetHp();
        projectiles.clear();
        base.clearRespawns();
        base.spawnDronesByLevel(lvl);
        trySpawnStone();
    }

    public void cheatSpawnDrone(Class<? extends Drone> type) {
        base.spawnDroneIfExitFree(type);
    }

    public void freezeDrones(Class<? extends Drone> type) {
        for (Drone d : base.getDrones()) {
            if (d.getClass() == type) {
                d.freeze();
            }
        }
    }

    public void destroyPilot() {
        pilot.setHP(0);
    }

    public Pilot getPilot() {
        return pilot;
    }

    public Base getBase() {
        return base;
    }

    public List<Drone> getDrones() {
        return base.getDrones();
    }

    public List<Projectile> getProjectiles() {
        return projectiles;
    }

    public Cloud getCloud() {
        return cloud;
    }

    public Teleporter getLeftTeleporter() {
        return leftTeleporter;
    }

    public Teleporter getRightTeleporter() {
        return rightTeleporter;
    }

    public int getLvl() {
        return lvl;
    }

    public int getColumns() {
        return columns;
    }

    public int getZoneInfo() {
        return zoneInfo;
    }

    public int getZoneEnemy() {
        return zoneEnemy;
    }

    public int getZonePilot() {
        return zonePilot;
    }

    public int getTotalLines() {
        return totalLines;
    }

    public PhilosopheStone getStone() {
        return stone;
    }

    public AutoProjectile getAutoProjectile() {
        return autoProjectile;
    }

    public static double getRefreshTime() {
        return refreshTime;
    }

    public boolean isEndGame() {
        return endGame;
    }

    public void stopCreatingClouds() {
        Cloud.setActive(false);
    }
}
