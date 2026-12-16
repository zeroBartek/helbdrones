public abstract class GameElement {
    private int x;
    private int y;

    private final int width;
    private final int height;
    // si image est superpose et donc bloque la vision sur une autre
    private final boolean overImage;

    public abstract String getImage();

    protected GameElement(int x, int y, int width, int height, boolean overImage) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.overImage = overImage;
    }

    public final int getX() {
        return x;
    }

    public final int getY() {
        return y;
    }

    public final int getWidth() {
        return width;
    }

    public final int getHeight() {
        return height;
    }

    public final boolean isOverImage() {
        return overImage;
    }

    protected final void setX(int x) {
        this.x = x;
    }

    protected final void setY(int y) {
        this.y = y;
    }

    public void update(GameModel model, double refreshTime) {
    }

}
