public class RedDrone extends Drone {

    private static final String image = "/img/redDrone.png";

    public RedDrone(int x, int y) {
        super(x, y);
    }

    @Override
    protected void move(GameModel model, double refreshTime) {
        //le drone suit la position du joueur
        Pilot p = model.getPilot();
        //si la position du joueur est plus petite que celle du drone alors il recule en x sinon il avance
        if (p.getX() < getX()) {
            setX(getX() - 1);
        } else if (p.getX() > getX()) {
            setX(getX() + 1);
        }
    }

    @Override
    public String getImage() {
        return image;
    }
}
