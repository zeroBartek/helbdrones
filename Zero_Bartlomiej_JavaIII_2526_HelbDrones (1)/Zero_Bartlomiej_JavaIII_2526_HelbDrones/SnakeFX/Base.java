import java.util.ArrayList;
import java.util.List;

public class Base extends GameElement {

    private static final int startHP = 5;
    private static final String image = "/img/base.png";
    private static final int width = 2;
    private static final int height = 2;
    private static final double rspCooldown = 5;

    private int hp;
    private boolean vulnerable = false;

    // pour 1 tir quand pas de drones
    private boolean alreadyHit;
    //listes drones, respawn drones et leur temps de respawn
    private final List<Drone> drones = new ArrayList<>();
    private final List<Class<? extends Drone>> respawnTypes = new ArrayList<>();
    private final List<Double> respawnTimers = new ArrayList<>();

    public Base(int x, int y) {
        super(x, y, width, height, false);
        this.hp = startHP;
        alreadyHit = false;
    }

    public int getHp() {
        return hp;
    }

    public boolean isVulnerable() {
        return vulnerable;
    }

    public void setVulnerable(boolean isVulnerable) {
        vulnerable = isVulnerable;
    }

    public boolean isAlreadyHit() {
        return alreadyHit;
    }

    public List<Drone> getDrones() {
        return drones;
    }

    public void loseHp() {
        hp--;
    }

    public void resetHp() {
        hp = startHP;
        vulnerable = false;
        alreadyHit = false;
        clearRespawns();
    }

    @Override
    public String getImage() {
        return image;
    }

    public void switchVulnerability() {
        if (drones.isEmpty()) {
            // si aucun drone alors base vulnérable
            if (alreadyHit== false) {
                setVulnerable(true);
            }

        } else {
            // sinon invulnerable
            setVulnerable(false);
            alreadyHit = false;
        }
    }

    public void oneShotOnBase() {
        loseHp();
        alreadyHit = true;
        setVulnerable(false);
    }

    // Reset complet, utile pour chaque nouveau niveau
    public void spawnDronesByLevel(int lvl) {
        drones.clear();
        clearRespawns();
        respawnMissedDrones(lvl);
    }

    // Respawn drones manquant
    public void respawnMissedDrones(int lvl) {
        if (lvl >= 1) spawnDroneIfMissed(RedDrone.class);
        if (lvl >= 2) spawnDroneIfMissed(OrangeDrone.class);
        if (lvl >= 3) spawnDroneIfMissed(BlueDrone.class);
        if (lvl >= 4) spawnDroneIfMissed(PurpleDrone.class);
    }

    // Quand drone mort alors on planifie sor respawn
    public void planRespawn(Class<? extends Drone> type) {
        respawnTypes.add(type);
        respawnTimers.add(rspCooldown);
    }

    public void updateRespawns(double refreshTime, int lvl,GameModel model) {

        //calcul si il peut respawn ou pas
        for (int i = 0; i < respawnTimers.size(); i++) {

            double time = respawnTimers.get(i);
            time = time - refreshTime;
            respawnTimers.set(i, time);

            if (time <= 0) {
                Class<? extends Drone> type = respawnTypes.get(i);

                // respawn si ce type fait partie du niveau
                if (isAllowedInLevel(type, lvl)) {
                    spawnDroneIfMissed(type);
                    model.trySpawnStone();
                }

                respawnTimers.remove(i);
                respawnTypes.remove(i);
                i--;
            }
        }
    }

    private boolean isAllowedInLevel(Class<? extends Drone> type, int lvl) {
        if (type == RedDrone.class && lvl >= 1) return true;
        if (type == OrangeDrone.class && lvl >= 2) return true;
        if (type == BlueDrone.class && lvl >= 3) return true;
        if (type == PurpleDrone.class && lvl >= 4) return true;
        return false;
    }

    public void clearRespawns() {
        respawnTypes.clear();
        respawnTimers.clear();
    }

    public void spawnDroneIfMissed(Class<? extends Drone> type) {
        if (isDroneAlreadyInGame(type)) return;

        int spawnX;
        int spawnY;

        // position selon le type de drone
        if (type == RedDrone.class) {
            spawnX = getX();
            spawnY = getY() - getHeight();
            drones.add(new RedDrone(spawnX, spawnY));

        } else if (type == OrangeDrone.class) {
            spawnX = getX();
            spawnY = getY() + getHeight();
            drones.add(new OrangeDrone(spawnX, spawnY));

        } else if (type == BlueDrone.class) {
            spawnX = getX() + getWidth();
            spawnY = getY();
            drones.add(new BlueDrone(spawnX, spawnY));

        } else if (type == PurpleDrone.class) {
            spawnX = getX() - getWidth();
            spawnY = getY();
            drones.add(new PurpleDrone(spawnX, spawnY));
        }
    }

    private boolean isDroneAlreadyInGame(Class<? extends Drone> type) {
        for (Drone d : drones) {
            if (d.getClass() == type) return true;
        }
        return false;
    }

    public void spawnDroneIfExitFree(Class<? extends Drone> type) {

        int spawnX;
        int spawnY;

        if (type == RedDrone.class) {
            spawnX = getX();
            spawnY = getY() - getHeight();
        } else if (type == OrangeDrone.class) {
            spawnX = getX();
            spawnY = getY() + getHeight();
        } else if (type == BlueDrone.class) {
            spawnX = getX() + getWidth();
            spawnY = getY();
        } else if (type == PurpleDrone.class) {
            spawnX = getX() - getWidth();
            spawnY = getY();
        } else {
            return;
        }

        // sortie libre ?
        for (Drone d : drones) {
            if (d.getX() == spawnX && d.getY() == spawnY) {
                return;
            }
        }

        // spawn
        if (type == RedDrone.class) {
            drones.add(new RedDrone(spawnX, spawnY));
        } else if (type == OrangeDrone.class) {
            drones.add(new OrangeDrone(spawnX, spawnY));
        } else if (type == BlueDrone.class) {
            drones.add(new BlueDrone(spawnX, spawnY));
        } else if (type == PurpleDrone.class) {
            drones.add(new PurpleDrone(spawnX, spawnY));
        }
    }

    public void destroyAllDrones() {
        for (Drone d : drones) {
            //on ajoute chaque drone pour respawn
            respawnTypes.add(d.getClass());
            respawnTimers.add(rspCooldown);
            //on enleve le drone a la fin de la liste des drones
            drones.remove(d);
        }

    }
}
