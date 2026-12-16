public class AutoProjectile extends Projectile {

    private static final String IMAGE = "/img/autoProjectile.png";

    private int targetX;
    private int targetY;

    private int bestDist;
    private int bestIndex;
    private int dx;
    private int dy;

    public AutoProjectile(int x, int y) {
        super(x, y, -1, false);
    }

    @Override
    public void update(GameModel model, double refreshTime) {

        bestDist = Integer.MAX_VALUE;
        bestIndex = -1; // reset à chaque update
        dx = 0;
        dy = 0;

        // verifier si drones existe pour connaitre la cible
        if (model.getDrones().isEmpty()) {

            if (model.getBase().isVulnerable()) {
                targetX = model.getBase().getX();
                targetY = model.getBase().getY();
            } else {
                setExpired(true);
                return;
            }

        } else {
            // chercher le drone le plus proche
            for (int i = 0; i < model.getDrones().size(); i++) {
                int dist = Math.abs(model.getDrones().get(i).getX() - getX())
                        + Math.abs(model.getDrones().get(i).getY() - getY());

                if (dist < bestDist) {
                    bestDist = dist;
                    bestIndex = i;
                }
            }

            if (bestIndex == -1) {
                setExpired(true);
                return;
            }

            targetX = model.getDrones().get(bestIndex).getX();
            targetY = model.getDrones().get(bestIndex).getY();
        }

        //calcul du chemin
        if (getX() < targetX) {
            dx = 1;
        } else if (getX() > targetX) {
            dx = -1;
        }

        if (getY() < targetY) {
            dy = 1;
        } else if (getY() > targetY) {
            dy = -1;
        }

        setX(getX() + dx);
        setY(getY() + dy);

        // hors écran
        if (getY() < 0 || getY() >= model.getTotalLines()) {
            setExpired(true);
        }
    }

    @Override
    public String getImage() {
        return IMAGE;
    }
}
