import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HELBDroneApp extends Application {

    @Override
    public void start(Stage primaryStage) {

        GameModel model = new GameModel();
        GameView view = new GameView(40, model.getTotalLines(), model.getColumns());
        GameController controller = new GameController(model, view);

        Scene scene = new Scene(view.getRoot());

        primaryStage.setTitle("HELBDrone");
        primaryStage.setScene(scene);
        primaryStage.show();

        controller.inputKeyboardReader(scene);
        controller.startGame();

        view.getRoot().requestFocus();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
