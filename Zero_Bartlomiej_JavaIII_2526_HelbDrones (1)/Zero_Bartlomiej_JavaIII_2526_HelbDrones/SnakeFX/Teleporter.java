public class Teleporter extends GameElement {

    private static final String imageLeft = "/img/LeftTeleporter.png";
    private static final String ImageRight = "/img/rightTeleporter.png";
    private boolean isOnLeft;
    private static int width = 1;
    private static int height = 3;
    private boolean teleportEnable;

    public Teleporter(int x, int y, boolean isOnLeft) {
        super(x, y, width, height, false);
        this.isOnLeft = isOnLeft;
        teleportEnable = true;
    }

    public boolean isOnLeft() {
        return isOnLeft;
    }

    @Override
    public String getImage() {
        // retourne l'image du teleporteur de gauche sinon de droite
        if (isOnLeft == true) {
            return imageLeft;
        } else {
            return ImageRight;
        }
    }

    public boolean isTeleporterEnabled() {
        return teleportEnable;
    }

    public void setTeleporterEnabled(boolean isEnabled) {
        this.teleportEnable = isEnabled;
    }

    public void handleTeleport(GameModel model, Pilot pilot) {
        // gere le teleporte du player
        if (!teleportEnable)
            return;

        // si player est a gauche alors il teleporte a droite sinon il est a droite donc
        // il est teleporte a gauche
        if (isOnLeft() == true) {
            pilot.setX(model.getColumns() - 1);
        } else {
            pilot.setX(0);
        }
    }

}
