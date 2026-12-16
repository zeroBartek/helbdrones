public class PhilosopheStone extends GameElement {

    private static final String image = "/img/stone.png";
    private final String colorOfStone;

    private static int width = 1;
    private static int height = 1;
    private double yellowStoneTimeEffect = 5;
    private double orangeStoneTimeEffect = 10;
    private double redStoneTimeEffect = 15;
    private boolean stoneWorking = false;
    private double workingTime;

    public PhilosopheStone(int x, int y, String colorOfStone) {
        super(x, y, width, height, true);
        this.colorOfStone = colorOfStone;
    }

    public double getInvincibleTime() {
        if (colorOfStone.equals("Yellow")) {
            return yellowStoneTimeEffect;
        } else if (colorOfStone.equals("Orange")) {
            return orangeStoneTimeEffect;
        } else {
            return redStoneTimeEffect;
        }
    }

    public String getColorOfStone() {
        return colorOfStone;
    }

    public void applyEffects(Pilot pilot, GameModel model) {
        // effet active
        stoneWorking = true;
        // temps d invincibilite
        workingTime = getInvincibleTime();
        // pilot invincible
        pilot.setInvincible(true);
        // teleporteurs desactive
        model.getRightTeleporter().setTeleporterEnabled(false);
        model.getLeftTeleporter().setTeleporterEnabled(false);

        setX(-999);
        setY(-999);
    }

    public void deleteEffects(Pilot pilot, GameModel model) {
        // effet desactive
        stoneWorking = false;
        // invincibilite du pilot a false et teleporteurs actives
        pilot.setInvincible(false);
        model.getRightTeleporter().setTeleporterEnabled(true);
        model.getLeftTeleporter().setTeleporterEnabled(true);
    }

    @Override
    public void update(GameModel model, double refreshTime) {
        // si effet actif alors verifier si le temps d invincibilite en cours, si fini
        // alors on desactive les effet
        if (stoneWorking == true) {
            workingTime = workingTime - refreshTime;
            if (workingTime <= 0) {
                deleteEffects(model.getPilot(), model);
            }

        }
    }

    @Override
    public String getImage() {
        return image;
    }
}
