import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.util.Duration;

public class GameController {

    private final GameModel model;
    private final GameView view;

    private Timeline timeline;

    public GameController(GameModel model, GameView view) {
        this.model = model;
        this.view = view;
    }

    public void inputKeyboardReader(Scene scene) {
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.LEFT)
                model.getPilot().goLeft();
            else if (e.getCode() == KeyCode.RIGHT)
                model.getPilot().goRight();
            else if (e.getCode() == KeyCode.DOWN)
                model.getPilot().stop();
            else if (e.getCode() == KeyCode.UP)
                model.getPilot().setShooting(true);
            else if (e.getCode() == KeyCode.F)
                model.shootAutoProjectile();
            else if (e.getCode() == KeyCode.A) {
                model.cheatSpawnDrone(RedDrone.class);
            } else if (e.getCode() == KeyCode.Z) {
                model.cheatSpawnDrone(BlueDrone.class);
            } else if (e.getCode() == KeyCode.E) {
                model.cheatSpawnDrone(OrangeDrone.class);
            } else if (e.getCode() == KeyCode.R) {
                model.cheatSpawnDrone(PurpleDrone.class);
            } else if (e.getCode() == KeyCode.J) {
                model.getBase().loseHp();
            } else if (e.getCode() == KeyCode.W) {
                model.freezeDrones(RedDrone.class);
            } else if (e.getCode() == KeyCode.X) {
                model.freezeDrones(BlueDrone.class);
            } else if (e.getCode() == KeyCode.C) {
                model.freezeDrones(OrangeDrone.class);
            } else if (e.getCode() == KeyCode.V) {
                model.freezeDrones(PurpleDrone.class);
            } else if (e.getCode() == KeyCode.P) {
                model.stopCreatingClouds();
            } else if (e.getCode() == KeyCode.K) {
                model.getBase().switchVulnerability();
            } else if (e.getCode() == KeyCode.M) {
                model.destroyPilot();
            }    else if (e.getCode() == KeyCode.L) {
                model.getBase().destroyAllDrones();
            }else if (e.getCode() == KeyCode.U) {
                model.createRandomStone();
            }else if (e.getCode() == KeyCode.I) {
                model.createAutoProjectile();
            }else if (e.getCode() == KeyCode.O) {
                model.getPilot().switchVulnerability();
            }

        });

        scene.setOnKeyReleased(e -> {
            if (e.getCode() == KeyCode.UP)
                model.getPilot().setShooting(false);
        });
    }

    public void startGame() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(GameModel.getRefreshTime()), e -> {
            model.update();
            view.render(model);

            if (model.isEndGame() == true) {
            endGame();
        }
        }));

        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    
    public void endGame() {
        timeline.stop();
    }
}
