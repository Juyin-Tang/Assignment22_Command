import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class PixelArtEditor extends Application {

    private static class PixelArtModel {
        private static final int SIZE = 8;
        private int[][] pixels = new int[SIZE][SIZE];
        private int cursorRow = 0;
        private int cursorCol = 0;

        public void moveUp() { if (cursorRow > 0) cursorRow--; }
        public void moveDown() { if (cursorRow < SIZE-1) cursorRow++; }
        public void moveLeft() { if (cursorCol > 0) cursorCol--; }
        public void moveRight() { if (cursorCol < SIZE-1) cursorCol++; }

        public void togglePixel() {
            pixels[cursorRow][cursorCol] = (pixels[cursorRow][cursorCol] == 0) ? 1 : 0;
        }

        public void togglePixelAt(int row, int col) {
            pixels[row][col] = (pixels[row][col] == 0) ? 1 : 0;
        }

        public int getPixel(int row, int col) { return pixels[row][col]; }
        public int getCursorRow() { return cursorRow; }
        public int getCursorCol() { return cursorCol; }

        public int[][] getPixelGridCopy() {
            int[][] copy = new int[SIZE][SIZE];
            for (int i = 0; i < SIZE; i++)
                System.arraycopy(pixels[i], 0, copy[i], 0, SIZE);
            return copy;
        }
    }

    private interface Command {
        void execute();
    }

    private static class MoveUpCommand implements Command {
        private final PixelArtModel model;
        MoveUpCommand(PixelArtModel model) { this.model = model; }
        public void execute() { model.moveUp(); }
    }
    private static class MoveDownCommand implements Command {
        private final PixelArtModel model;
        MoveDownCommand(PixelArtModel model) { this.model = model; }
        public void execute() { model.moveDown(); }
    }
    private static class MoveLeftCommand implements Command {
        private final PixelArtModel model;
        MoveLeftCommand(PixelArtModel model) { this.model = model; }
        public void execute() { model.moveLeft(); }
    }
    private static class MoveRightCommand implements Command {
        private final PixelArtModel model;
        MoveRightCommand(PixelArtModel model) { this.model = model; }
        public void execute() { model.moveRight(); }
    }
    private static class TogglePixelCommand implements Command {
        private final PixelArtModel model;
        TogglePixelCommand(PixelArtModel model) { this.model = model; }
        public void execute() { model.togglePixel(); }
    }
    private static class GenerateCodeCommand implements Command {
        private final PixelArtModel model;
        GenerateCodeCommand(PixelArtModel model) { this.model = model; }
        public void execute() {
            int[][] grid = model.getPixelGridCopy();
            System.out.println("int[][] pixelArt = {");
            for (int i = 0; i < grid.length; i++) {
                System.out.print("    {");
                for (int j = 0; j < grid[i].length; j++) {
                    System.out.print(grid[i][j]);
                    if (j < grid[i].length-1) System.out.print(", ");
                }
                System.out.print("}");
                if (i < grid.length-1) System.out.println(",");
                else System.out.println();
            }
            System.out.println("};");
        }
    }

    private PixelArtModel model = new PixelArtModel();
    private GridPane gridPane = new GridPane();
    private Rectangle[][] cells = new Rectangle[8][8];
    private static final int CELL_SIZE = 40;

    @Override
    public void start(Stage primaryStage) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Rectangle rect = new Rectangle(CELL_SIZE, CELL_SIZE);
                rect.setFill(Color.WHITE);
                rect.setStroke(Color.LIGHTGRAY);
                final int r = row, c = col;
                rect.setOnMouseClicked(e -> {
                    new TogglePixelAtCommand(model, r, c).execute();
                    updateUI();
                });
                cells[row][col] = rect;
                gridPane.add(rect, col, row);
            }
        }
        updateUI();

        Command up = new MoveUpCommand(model);
        Command down = new MoveDownCommand(model);
        Command left = new MoveLeftCommand(model);
        Command right = new MoveRightCommand(model);
        Command toggle = new TogglePixelCommand(model);
        Command generate = new GenerateCodeCommand(model);

        Button genButton = new Button("Create Code");
        genButton.setOnAction(e -> generate.execute());

        VBox controls = new VBox(10, genButton);
        controls.setAlignment(Pos.CENTER);

        BorderPane root = new BorderPane();
        root.setCenter(gridPane);
        root.setBottom(controls);

        Scene scene = new Scene(root);
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.UP) up.execute();
            else if (event.getCode() == KeyCode.DOWN) down.execute();
            else if (event.getCode() == KeyCode.LEFT) left.execute();
            else if (event.getCode() == KeyCode.RIGHT) right.execute();
            else if (event.getCode() == KeyCode.SPACE) toggle.execute();
            else return;
            updateUI();
            event.consume();
        });

        primaryStage.setTitle("Pixel Art Editor - Command Pattern");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void updateUI() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Rectangle rect = cells[row][col];
                rect.setFill(model.getPixel(row, col) == 1 ? Color.BLACK : Color.WHITE);
                if (row == model.getCursorRow() && col == model.getCursorCol()) {
                    rect.setStroke(Color.BLUE);
                    rect.setStrokeWidth(3);
                } else {
                    rect.setStroke(Color.GRAY);
                    rect.setStrokeWidth(1);
                }
            }
        }
    }

    private class TogglePixelAtCommand implements Command {
        private final PixelArtModel model;
        private final int row, col;
        TogglePixelAtCommand(PixelArtModel model, int row, int col) {
            this.model = model;
            this.row = row;
            this.col = col;
        }
        public void execute() {
            model.togglePixelAt(row, col);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}