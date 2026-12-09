package galeria;

import com.jme3.app.SimpleApplication;
import com.jme3.font.BitmapText;
import com.jme3.input.KeyInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Cylinder;
import com.jme3.system.AppSettings;
import com.jme3.system.lwjgl.LwjglWindow;
import java.util.HashSet;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDLVideo;

/** Aplicación de escritorio para recorrer una galería de arte en primera persona. */
public final class Galeria extends SimpleApplication {
    private static final float HALF_WIDTH = 6f;
    private static final float HALF_DEPTH = 5f;
    private static final float EYE_HEIGHT = 1.65f;
    private static final float WALL_CLEARANCE = 0.32f;
    private static final float SPEED = 3.2f;
    private final Set<String> pressed = new HashSet<>();
    private final BitmapText[] paintingLabels = new BitmapText[6];
    private BitmapText controls;
    private boolean english;
    private boolean fullscreen = true;

    /** Configura la ventana inicial y arranca el motor. */
    public static void main(String[] args) {
        AppSettings settings = new AppSettings(true);
        settings.setTitle(texts(false).getString("title"));
        settings.setResolution(1280, 800);
        settings.setWindowSize(1280, 800);
        settings.setFullscreenMode(AppSettings.FULLSCREEN_MODE_BORDERLESS_WINDOW);
        settings.setFullscreen(true);
        settings.setResizable(true);
        settings.setGammaCorrection(false);
        settings.setVSync(true);
        settings.setAudioRenderer(null);

        Galeria app = new Galeria();
        app.setSettings(settings);
        app.setShowSettings(false);
        app.start();
    }

    /** Prepara la cámara, construye la sala y registra los controles. */
    @Override
    public void simpleInitApp() {
        setDisplayFps(false);
        setDisplayStatView(false);
        cam.setLocation(new Vector3f(0, EYE_HEIGHT, 3.75f));
        cam.lookAtDirection(new Vector3f(0, 0, -1), Vector3f.UNIT_Y);
        flyCam.setMoveSpeed(0);
        flyCam.setRotationSpeed(1.7f);
        flyCam.setZoomSpeed(0);

        createRoom();
        hangPainting(0, -HALF_DEPTH, 0, 0);
        hangPainting(-HALF_WIDTH, -1.9f, FastMath.HALF_PI, 1);
        hangPainting(-HALF_WIDTH, 2f, FastMath.HALF_PI, 2);
        hangPainting(HALF_WIDTH, -1.9f, -FastMath.HALF_PI, 3);
        hangPainting(HALF_WIDTH, 2f, -FastMath.HALF_PI, 4);
        hangPainting(0, HALF_DEPTH, FastMath.PI, 5);

        bind("walkForward", KeyInput.KEY_W);
        bind("walkBackward", KeyInput.KEY_S);
        bind("walkLeft", KeyInput.KEY_A);
        bind("walkRight", KeyInput.KEY_D);
        bind("arrowForward", KeyInput.KEY_UP);
        bind("arrowBackward", KeyInput.KEY_DOWN);
        bind("arrowLeft", KeyInput.KEY_LEFT);
        bind("arrowRight", KeyInput.KEY_RIGHT);
        bind("leftAlt", KeyInput.KEY_LMENU);
        bind("rightAlt", KeyInput.KEY_RMENU);
        inputManager.addMapping("toggleFullscreen", new KeyTrigger(KeyInput.KEY_RETURN),
                new KeyTrigger(KeyInput.KEY_NUMPADENTER));
        inputManager.addListener((ActionListener) (name, down, tpf) -> {
            if (down && axis("leftAlt", "rightAlt") != 0) {
                toggleFullscreen();
            }
        }, "toggleFullscreen");

        controls = new BitmapText(guiFont);
        controls.setSize(17);
        inputManager.addMapping("toggleLanguage", new KeyTrigger(KeyInput.KEY_F2));
        inputManager.addListener((ActionListener) (name, down, tpf) -> {
            if (down) {
                english = !english;
                updateLanguage();
            }
        }, "toggleLanguage");
        updateLanguage();
        guiNode.attachChild(controls);
    }

    /** Carga los textos de la galería para el idioma elegido, independientemente del sistema. */
    private static ResourceBundle texts(boolean english) {
        return ResourceBundle.getBundle("galeria.textos", english ? Locale.ENGLISH : Locale.ROOT,
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
    }

    /** Traduce el título, la ayuda y las cartelas, y vuelve a centrar cada título en su cartela. */
    private void updateLanguage() {
        ResourceBundle bundle = texts(english);
        ((LwjglWindow) getContext()).setTitle(bundle.getString("title"));
        controls.setText(bundle.getString("controls"));
        for (int i = 0; i < paintingLabels.length; i++) {
            BitmapText label = paintingLabels[i];
            label.setText(bundle.getString("painting." + i));
            label.setLocalTranslation(-label.getLineWidth() / 2, -0.97f + label.getLineHeight() / 2, 0.041f);
        }
    }

    /** Alterna entre ventana y pantalla completa en la ventana SDL existente. */
    private void toggleFullscreen() {
        long window = ((LwjglWindow) getContext()).getWindowHandle();
        if (SDLVideo.SDL_SetWindowFullscreen(window, !fullscreen)) {
            fullscreen = !fullscreen;
        } else {
            System.err.println(texts(english).getString("fullscreen.error") + SDLError.SDL_GetError());
        }
    }

    /** Registra una tecla y guarda si está pulsada para el movimiento continuo. */
    private void bind(String name, int key) {
        inputManager.addMapping(name, new KeyTrigger(key));
        inputManager.addListener((ActionListener) (action, down, tpf) -> {
            if (down) {
                pressed.add(action);
            } else {
                pressed.remove(action);
            }
        }, name);
    }

    /** Limpia las teclas pulsadas cuando la ventana pierde el foco. */
    @Override
    public void loseFocus() {
        pressed.clear();
        super.loseFocus();
    }

    /** Mueve la cámara a ras de suelo según las teclas pulsadas y limita el avance en las paredes. */
    @Override
    public void simpleUpdate(float tpf) {
        controls.setLocalTranslation(18, cam.getHeight() - 15, 0);
        int forward = axis("walkForward", "arrowForward") - axis("walkBackward", "arrowBackward");
        int right = axis("walkRight", "arrowRight") - axis("walkLeft", "arrowLeft");
        if (forward == 0 && right == 0) {
            return;
        }

        Vector3f heading = cam.getLeft().cross(Vector3f.UNIT_Y).normalizeLocal();
        Vector3f sideways = heading.cross(Vector3f.UNIT_Y);
        Vector3f movement = heading.mult(forward).addLocal(sideways.multLocal(right));
        movement.normalizeLocal().multLocal(SPEED * tpf);
        Vector3f next = cam.getLocation().add(movement);
        cam.setLocation(new Vector3f(
                FastMath.clamp(next.x, -HALF_WIDTH + WALL_CLEARANCE, HALF_WIDTH - WALL_CLEARANCE),
                EYE_HEIGHT,
                FastMath.clamp(next.z, -HALF_DEPTH + WALL_CLEARANCE, HALF_DEPTH - WALL_CLEARANCE)));
    }

    /** Devuelve 1 si alguna de las dos teclas de una acción está pulsada. */
    private int axis(String primary, String alternate) {
        return pressed.contains(primary) || pressed.contains(alternate) ? 1 : 0;
    }

    /** Construye las paredes, el techo, el suelo de madera, los rodapiés y las luminarias. */
    private void createRoom() {
        box(rootNode, "Techo", 0, 3.63f, 0, 12.3f, 0.2f, 10.3f, 0xD5CEC0);
        box(rootNode, "Pared frontal", 0, 1.8f, -5.075f, 12.3f, 3.6f, 0.15f, 0xDCCCB6);
        box(rootNode, "Pared trasera", 0, 1.8f, 5.075f, 12.3f, 3.6f, 0.15f, 0xDCCCB6);
        box(rootNode, "Pared izquierda", -6.075f, 1.8f, 0, 0.15f, 3.6f, 10, 0xE9DDC8);
        box(rootNode, "Pared derecha", 6.075f, 1.8f, 0, 0.15f, 3.6f, 10, 0xE9DDC8);

        int[] wood = {0x836044, 0x8B6548, 0x946E4F, 0x9E7654};
        box(rootNode, "Base del suelo", 0, -0.15f, 0, 12, 0.2f, 10, 0x634733);
        for (int row = 0; row < 20; row++) {
            for (int column = 0; column < 8; column++) {
                box(rootNode, "Tabla", -5.25f + column * 1.5f, -0.032f, -4.75f + row * 0.5f,
                        1.492f, 0.06f, 0.492f, wood[(row * 3 + column * 5 + row / 3) % wood.length]);
            }
        }

        for (int side : new int[]{-1, 1}) {
            box(rootNode, "Rodapié", 0, 0.08f, side * 4.97f, 12, 0.16f, 0.06f, 0x645343);
            box(rootNode, "Rodapié", side * 5.97f, 0.08f, 0, 0.06f, 0.16f, 10, 0x645343);
            box(rootNode, "Luminaria", side * 2.8f, 3.51f, 0, 0.26f, 0.12f, 6.8f, 0xFFF4D8);
        }
    }

    /** Coloca un marco orientado hacia el interior y construye su obra geométrica y su cartela. */
    private void hangPainting(float x, float z, float rotation, int style) {
        int[][] palettes = {
            {0x243849, 0xCF694B, 0xE4A353, 0xEFE0B6},
            {0xEDDEBF, 0x303C38, 0xC5523D, 0xCC9C51},
            {0x173846, 0x50898A, 0xBCD0AE, 0xF5D29E},
            {0x2F273C, 0xA6596B, 0xE5A776, 0xF3D5A1},
            {0xE0B888, 0xA4664E, 0x663E43, 0x38474A},
            {0xD4A55D, 0x852F38, 0xE7BA83, 0xF4DEC0}
        };
        int[] colors = palettes[style];
        Node painting = new Node("Cuadro " + style);
        painting.setLocalTranslation(x, 1.84f, z);
        painting.rotate(0, rotation, 0);
        rootNode.attachChild(painting);

        box(painting, "Marco", 0, 0, 0.045f, 2.06f, 1.55f, 0.09f, 0x3B2C23);
        box(painting, "Paspartú", 0, 0, 0.092f, 1.93f, 1.42f, 0.025f, 0xF2E7D1);
        box(painting, "Lienzo", 0, 0, 0.11f, 1.68f, 1.17f, 0.024f, colors[0]);
        switch (style) {
            case 0, 3 -> {
                disk(painting, 0.23f, 0.18f, 0.25f, colors[2], 0.128f);
                box(painting, "Horizonte", 0, -0.24f, 0.13f, 1.68f, 0.22f, 0.013f, colors[1]);
                box(painting, "Reflejo", -0.18f, -0.37f, 0.146f, 0.82f, 0.055f, 0.01f, colors[3]);
            }
            case 1, 5 -> {
                box(painting, "Bloque", -0.36f, 0, 0.13f, 0.39f, 0.92f, 0.014f, colors[1]);
                box(painting, "Bloque", 0.27f, -0.17f, 0.14f, 0.72f, 0.32f, 0.014f, colors[2]);
                disk(painting, 0.26f, 0.24f, 0.18f, colors[3], 0.146f);
            }
            case 2, 4 -> {
                for (int band = 0; band < 5; band++) {
                    box(painting, "Banda", (band % 2 == 0 ? 1 : -1) * 0.13f,
                            -0.39f + band * 0.19f, 0.13f, 1.31f - band * 0.07f,
                            0.11f, 0.014f, colors[1 + band % 3]);
                }
            }
            default -> throw new IllegalArgumentException("Estilo desconocido: " + style);
        }

        box(painting, "Cartela", 0, -0.97f, 0.018f, 0.9f, 0.19f, 0.035f, 0xF7EFDF);
        BitmapText label = new BitmapText(guiFont);
        label.setSize(0.083f);
        label.setColor(color(0x30271E));
        paintingLabels[style] = label;
        painting.attachChild(label);
    }

    /** Añade un disco de color sobre el lienzo. */
    private void disk(Node parent, float x, float y, float radius, int rgb, float z) {
        Geometry geometry = new Geometry("Círculo", new Cylinder(2, 64, radius, 0.009f, true));
        geometry.setMaterial(material(rgb));
        geometry.setLocalTranslation(x, y, z);
        parent.attachChild(geometry);
    }

    /** Añade una caja centrada en la posición indicada con las dimensiones completas dadas. */
    private void box(Node parent, String name, float x, float y, float z,
                     float width, float height, float depth, int rgb) {
        Geometry geometry = new Geometry(name, new Box(width / 2, height / 2, depth / 2));
        geometry.setMaterial(material(rgb));
        geometry.setLocalTranslation(x, y, z);
        parent.attachChild(geometry);
    }

    /** Crea un material de color uniforme sin iluminación. */
    private Material material(int rgb) {
        Material material = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        material.setColor("Color", color(rgb));
        return material;
    }

    /** Convierte un color RGB hexadecimal en un color opaco de jMonkeyEngine. */
    private static ColorRGBA color(int rgb) {
        return new ColorRGBA(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f,
                (rgb & 255) / 255f, 1);
    }
}
