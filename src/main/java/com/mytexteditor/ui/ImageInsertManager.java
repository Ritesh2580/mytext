package com.mytexteditor.ui;

import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.SplitPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import org.fxmisc.richtext.CodeArea;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * ImageInsertManager handles inserting and resizing images within the editor.
 *
 * <p>Features:</p>
 * <ul>
 *   <li>Insert images from file chooser</li>
 *   <li>Resize images via drag handles on all 8 corners/sides</li>
 *   <li>Move images within the editor with smooth dragging</li>
 *   <li>Selection border that appears on click</li>
 *   <li>Click elsewhere to deselect</li>
 *   <li>Delete images</li>
 * </ul>
 *
 * <p>Images are displayed as overlays on top of the text editor.</p>
 */
public class ImageInsertManager {

    private final EditorWindow editorWindow;
    private final Map<String, ImageWrapper> insertedImages = new HashMap<>();
    private int imageCounter = 0;

    // Constants for resize handles
    private static final double HANDLE_SIZE = 8;
    private static final double MIN_IMAGE_SIZE = 50;
    private static final Color HANDLE_COLOR = Color.web("#0078d4");
    private static final Color BORDER_COLOR = Color.web("#0078d4");

    // Track currently selected image
    private ImageWrapper selectedImage = null;
    private Pane currentImageLayer = null;

    /**
     * Constructs the image insert manager.
     *
     * @param editorWindow reference to the parent window
     */
    public ImageInsertManager(EditorWindow editorWindow) {
        this.editorWindow = editorWindow;
    }

    /**
     * Shows a file chooser and inserts the selected image into the current tab.
     */
    public void insertImage() {
        EditorTab currentTab = editorWindow.getCurrentTab();
        if (currentTab == null) {
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Insert Image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"),
            new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        File file = fileChooser.showOpenDialog(editorWindow.getPrimaryStage());
        if (file != null) {
            try {
                Image image = new Image(file.toURI().toString());
                insertImageIntoTab(currentTab, image, file.getName());
            } catch (Exception e) {
                System.err.println("Failed to load image: " + e.getMessage());
            }
        }
    }

    /**
     * Inserts an image into the specified tab.
     *
     * @param tab the tab to insert into
     * @param image the image to insert
     * @param filename the original filename
     */
    private void insertImageIntoTab(EditorTab tab, Image image, String filename) {
        Object content = tab.getContent();

        // Get or create a Pane container for images
        Pane imageLayer = ensureImageLayer(tab, content);
        currentImageLayer = imageLayer;

        // Setup deselection handler on the layer (only once)
        setupDeselectionHandler(imageLayer, tab);

        // Create image wrapper with selection and resize handles
        String imageId = "img_" + (imageCounter++);
        ImageWrapper wrapper = new ImageWrapper(imageId, image, imageLayer, tab);
        insertedImages.put(imageId, wrapper);

        // Add to image layer
        imageLayer.getChildren().add(wrapper.getContainer());

        // Position in center initially using layout coordinates
        wrapper.getContainer().setLayoutX(50);
        wrapper.getContainer().setLayoutY(50);

        // Auto-select the new image
        selectImage(wrapper);
    }

    /**
     * Sets up a handler to deselect images and return focus to editor when clicking empty space.
     */
    private void setupDeselectionHandler(Pane imageLayer, EditorTab tab) {
        // Only add handler once
        if (imageLayer.getProperties().get("deselectionHandler") != null) {
            return;
        }
        imageLayer.getProperties().put("deselectionHandler", true);

        // Use event filter to catch clicks before they bubble
        imageLayer.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            // If clicked on the layer itself (not on an image or handle), deselect
            if (e.getTarget() == imageLayer) {
                deselectAll();
                returnFocusToEditor(tab);
            }
        });
    }

    /**
     * Returns focus to the CodeArea editor.
     */
    private void returnFocusToEditor(EditorTab tab) {
        // Find the CodeArea and request focus
        tab.getContent().lookupAll(".styled-text-area").stream()
            .filter(node -> node instanceof CodeArea)
            .findFirst()
            .ifPresent(node -> node.requestFocus());
    }

    /**
     * Deselects all images and returns focus to the editor.
     */
    private void deselectAll() {
        if (selectedImage != null) {
            selectedImage.setSelected(false);
            selectedImage = null;
        }
    }

    /**
     * Selects a specific image.
     */
    private void selectImage(ImageWrapper image) {
        if (selectedImage != null && selectedImage != image) {
            selectedImage.setSelected(false);
        }
        selectedImage = image;
        if (image != null) {
            image.setSelected(true);
            image.getContainer().toFront();
        }
    }

    /**
     * Ensures there's a Pane container for images that doesn't block editor events.
     * The layer is mouse-transparent except where images are placed.
     */
    private Pane ensureImageLayer(EditorTab tab, Object content) {
        if (content instanceof Pane existing) {
            // Check if it's already our image layer (has pickOnBounds false)
            if (!existing.isPickOnBounds()) {
                return existing;
            }
        }

        // Create a new overlay layer that allows events to pass through to editor
        Pane overlayLayer = new Pane();
        overlayLayer.setStyle("-fx-background-color: transparent;");
        // CRITICAL: Allow mouse events to pass through empty areas to the editor below
        overlayLayer.setPickOnBounds(false);

        if (content instanceof SplitPane splitPane) {
            tab.setContent(overlayLayer);
            overlayLayer.getChildren().add(splitPane);
            splitPane.prefWidthProperty().bind(overlayLayer.widthProperty());
            splitPane.prefHeightProperty().bind(overlayLayer.heightProperty());
        } else if (content instanceof Pane pane) {
            tab.setContent(overlayLayer);
            overlayLayer.getChildren().add(pane);
            pane.prefWidthProperty().bind(overlayLayer.widthProperty());
            pane.prefHeightProperty().bind(overlayLayer.heightProperty());
        } else {
            tab.setContent(overlayLayer);
        }

        return overlayLayer;
    }

    /**
     * Clears all images from the current tab.
     */
    public void clearImages() {
        EditorTab currentTab = editorWindow.getCurrentTab();
        if (currentTab == null) {
            return;
        }

        deselectAll();
        Object content = currentTab.getContent();
        if (content instanceof Pane pane) {
            pane.getChildren().removeIf(node -> node.getUserData() instanceof ImageWrapper);
        }
        insertedImages.clear();
    }

    /**
     * Gets the number of inserted images.
     */
    public int getImageCount() {
        return insertedImages.size();
    }

    /**
     * Inner class that wraps an image with selection border and resize handles.
     * Uses Pane with absolute positioning (layoutX/layoutY) for precise control.
     */
    private class ImageWrapper {
        private final String id;
        private final Pane container;
        private final ImageView imageView;
        private final Pane imageLayer;
        private final EditorTab tab;
        private final Rectangle[] handles = new Rectangle[8];
        private final Rectangle selectionBorder;

        private boolean selected = false;

        // Padding around image for selection border
        private static final double BORDER_PADDING = 4;

        // Handle positions: 0=NW, 1=N, 2=NE, 3=E, 4=SE, 5=S, 6=SW, 7=W
        private static final Cursor[] HANDLE_CURSORS = {
            Cursor.NW_RESIZE, Cursor.N_RESIZE, Cursor.NE_RESIZE,
            Cursor.E_RESIZE, Cursor.SE_RESIZE, Cursor.S_RESIZE,
            Cursor.SW_RESIZE, Cursor.W_RESIZE
        };

        ImageWrapper(String id, Image image, Pane imageLayer, EditorTab tab) {
            this.id = id;
            this.imageLayer = imageLayer;
            this.tab = tab;

            // Main container - use Pane for absolute positioning
            container = new Pane();
            container.setUserData(this);
            container.setStyle("-fx-background-color: transparent;");
            container.setPickOnBounds(false); // Only receive events on actual content

            // Selection border (initially invisible) - positioned at origin with padding offset
            selectionBorder = new Rectangle();
            selectionBorder.setFill(Color.TRANSPARENT);
            selectionBorder.setStroke(BORDER_COLOR);
            selectionBorder.setStrokeWidth(2);
            selectionBorder.setVisible(false);
            selectionBorder.setMouseTransparent(true);
            selectionBorder.setLayoutX(BORDER_PADDING);
            selectionBorder.setLayoutY(BORDER_PADDING);

            // Image view
            imageView = new ImageView(image);
            imageView.setPreserveRatio(true);
            imageView.setFitWidth(Math.min(image.getWidth(), 300));
            imageView.setFitHeight(Math.min(image.getHeight(), 200));
            // Position image with padding offset
            imageView.setLayoutX(BORDER_PADDING);
            imageView.setLayoutY(BORDER_PADDING);

            // Create resize handles
            for (int i = 0; i < 8; i++) {
                handles[i] = createHandle(i);
            }

            // Add to container
            container.getChildren().addAll(selectionBorder, imageView);
            container.getChildren().addAll(handles);

            // Position handles
            updateHandlePositions();

            // Setup dragging on the image view
            setupDragging(imageView);

            // Setup click handling on the container
            container.setOnMousePressed(e -> {
                if (e.getTarget() instanceof Rectangle && ((Rectangle)e.getTarget()).getUserData() != null) {
                    // Clicked on a handle - let handle process it
                    return;
                }
                selectImage(this);
                e.consume();
            });

            // Clicking on image consumes event to prevent deselection
            container.setOnMouseClicked(e -> {
                if (e.getTarget() == container || e.getTarget() == imageView) {
                    e.consume();
                }
            });
        }

        private Rectangle createHandle(int position) {
            Rectangle handle = new Rectangle(HANDLE_SIZE, HANDLE_SIZE);
            handle.setFill(HANDLE_COLOR);
            handle.setStroke(Color.WHITE);
            handle.setStrokeWidth(1);
            handle.setCursor(HANDLE_CURSORS[position]);
            handle.setUserData(position);
            handle.setVisible(false);
            handle.setPickOnBounds(true); // Ensure handle receives mouse events

            // Setup resize logic using layout coordinates
            final Point2D[] startMouse = new Point2D[1];
            final double[] startWidth = new double[1];
            final double[] startHeight = new double[1];
            final double[] startLayoutX = new double[1];
            final double[] startLayoutY = new double[1];

            handle.setOnMousePressed(e -> {
                startMouse[0] = new Point2D(e.getSceneX(), e.getSceneY());
                startWidth[0] = imageView.getFitWidth();
                startHeight[0] = imageView.getFitHeight();
                startLayoutX[0] = container.getLayoutX();
                startLayoutY[0] = container.getLayoutY();
                e.consume();
            });

            handle.setOnMouseDragged(e -> {
                if (startMouse[0] == null) return;
                double deltaX = e.getSceneX() - startMouse[0].getX();
                double deltaY = e.getSceneY() - startMouse[0].getY();

                double newWidth = startWidth[0];
                double newHeight = startHeight[0];
                double newLayoutX = startLayoutX[0];
                double newLayoutY = startLayoutY[0];

                // Calculate new size based on handle position
                switch (position) {
                    case 0: // NW - affects width, height, x, y
                        newWidth = Math.max(MIN_IMAGE_SIZE, startWidth[0] - deltaX);
                        newHeight = startHeight[0] * (newWidth / startWidth[0]);
                        newLayoutX = startLayoutX[0] + (startWidth[0] - newWidth);
                        newLayoutY = startLayoutY[0] + (startHeight[0] - newHeight);
                        break;
                    case 1: // N - affects height, y
                        newHeight = Math.max(MIN_IMAGE_SIZE, startHeight[0] - deltaY);
                        newWidth = startWidth[0] * (newHeight / startHeight[0]);
                        newLayoutX = startLayoutX[0] + (startWidth[0] - newWidth) / 2;
                        newLayoutY = startLayoutY[0] + (startHeight[0] - newHeight);
                        break;
                    case 2: // NE - affects width, height, y
                        newWidth = Math.max(MIN_IMAGE_SIZE, startWidth[0] + deltaX);
                        newHeight = startHeight[0] * (newWidth / startWidth[0]);
                        newLayoutY = startLayoutY[0] + (startHeight[0] - newHeight);
                        break;
                    case 3: // E - affects width
                        newWidth = Math.max(MIN_IMAGE_SIZE, startWidth[0] + deltaX);
                        newHeight = startHeight[0] * (newWidth / startWidth[0]);
                        break;
                    case 4: // SE - affects width, height
                        newWidth = Math.max(MIN_IMAGE_SIZE, startWidth[0] + deltaX);
                        newHeight = startHeight[0] * (newWidth / startWidth[0]);
                        break;
                    case 5: // S - affects height
                        newHeight = Math.max(MIN_IMAGE_SIZE, startHeight[0] + deltaY);
                        newWidth = startWidth[0] * (newHeight / startHeight[0]);
                        break;
                    case 6: // SW - affects width, height, x
                        newWidth = Math.max(MIN_IMAGE_SIZE, startWidth[0] - deltaX);
                        newHeight = startHeight[0] * (newWidth / startWidth[0]);
                        newLayoutX = startLayoutX[0] + (startWidth[0] - newWidth);
                        break;
                    case 7: // W - affects width, x
                        newWidth = Math.max(MIN_IMAGE_SIZE, startWidth[0] - deltaX);
                        newHeight = startHeight[0] * (newWidth / startWidth[0]);
                        newLayoutX = startLayoutX[0] + (startWidth[0] - newWidth);
                        break;
                }

                imageView.setFitWidth(newWidth);
                imageView.setFitHeight(newHeight);
                container.setLayoutX(newLayoutX);
                container.setLayoutY(newLayoutY);

                updateHandlePositions();
                e.consume();
            });

            handle.setOnMouseReleased(e -> {
                startMouse[0] = null;
                e.consume();
            });

            return handle;
        }

        private void setupDragging(Node dragNode) {
            // Use scene coordinates for smooth dragging with layoutX/layoutY
            final Point2D[] dragStartScene = new Point2D[1];
            final double[] dragStartLayoutX = new double[1];
            final double[] dragStartLayoutY = new double[1];

            dragNode.setOnMousePressed(e -> {
                dragStartScene[0] = new Point2D(e.getSceneX(), e.getSceneY());
                dragStartLayoutX[0] = container.getLayoutX();
                dragStartLayoutY[0] = container.getLayoutY();
                container.setCursor(Cursor.MOVE);
                selectImage(this);
                e.consume();
            });

            dragNode.setOnMouseDragged(e -> {
                if (dragStartScene[0] == null) return;
                double deltaX = e.getSceneX() - dragStartScene[0].getX();
                double deltaY = e.getSceneY() - dragStartScene[0].getY();
                container.setLayoutX(dragStartLayoutX[0] + deltaX);
                container.setLayoutY(dragStartLayoutY[0] + deltaY);
                updateHandlePositions();
                e.consume();
            });

            dragNode.setOnMouseReleased(e -> {
                dragStartScene[0] = null;
                container.setCursor(Cursor.DEFAULT);
                e.consume();
            });
        }

        private void updateHandlePositions() {
            double imgWidth = imageView.getFitWidth();
            double imgHeight = imageView.getFitHeight();
            double hs = HANDLE_SIZE;
            double halfHs = hs / 2;

            // Update selection border size
            selectionBorder.setWidth(imgWidth);
            selectionBorder.setHeight(imgHeight);

            // Position handles at corners and edges of the image (accounting for padding)
            // Handle positions relative to container: 0=NW, 1=N, 2=NE, 3=E, 4=SE, 5=S, 6=SW, 7=W
            double left = BORDER_PADDING - halfHs;
            double top = BORDER_PADDING - halfHs;
            double right = BORDER_PADDING + imgWidth - halfHs;
            double bottom = BORDER_PADDING + imgHeight - halfHs;
            double centerX = BORDER_PADDING + imgWidth / 2 - halfHs;
            double centerY = BORDER_PADDING + imgHeight / 2 - halfHs;

            setHandleLayout(handles[0], left, top);           // NW
            setHandleLayout(handles[1], centerX, top);         // N
            setHandleLayout(handles[2], right, top);           // NE
            setHandleLayout(handles[3], right, centerY);       // E
            setHandleLayout(handles[4], right, bottom);        // SE
            setHandleLayout(handles[5], centerX, bottom);      // S
            setHandleLayout(handles[6], left, bottom);         // SW
            setHandleLayout(handles[7], left, centerY);        // W
        }

        private void setHandleLayout(Rectangle handle, double x, double y) {
            handle.setLayoutX(x);
            handle.setLayoutY(y);
        }

        void setSelected(boolean selected) {
            this.selected = selected;
            selectionBorder.setVisible(selected);
            for (Rectangle handle : handles) {
                handle.setVisible(selected);
            }
        }

        boolean isSelected() {
            return selected;
        }

        Pane getContainer() {
            return container;
        }

        String getId() {
            return id;
        }
    }
}
