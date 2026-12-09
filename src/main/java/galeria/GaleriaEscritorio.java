package galeria;

import com.jme3.input.KeyInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.system.AppSettings;
import com.jme3.system.lwjgl.LwjglWindow;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDLVideo;

/** Abre la galería en una ventana nativa de escritorio. */
public final class GaleriaEscritorio extends Galeria {
    private boolean fullscreen = true;
    /** Configura la ventana inicial y arranca el motor. */
    public static void main(String[] args) {
        AppSettings settings = new AppSettings(true);
        settings.setTitle("Galería 3D");
        settings.setResolution(1280, 800);
        settings.setWindowSize(1280, 800);
        settings.setFullscreenMode(AppSettings.FULLSCREEN_MODE_BORDERLESS_WINDOW);
        settings.setFullscreen(true);
        settings.setResizable(true);
        settings.setGammaCorrection(false);
        settings.setVSync(true);
        settings.setAudioRenderer(null);

        GaleriaEscritorio app = new GaleriaEscritorio();
        app.setSettings(settings);
        app.setShowSettings(false);
        app.start();
    }

    /** Registra Alt+Enter para cambiar el modo de la ventana nativa. */
    @Override
    protected void configurePlatformControls() {
        bind("leftAlt", KeyInput.KEY_LMENU);
        bind("rightAlt", KeyInput.KEY_RMENU);
        inputManager.addMapping("toggleFullscreen", new KeyTrigger(KeyInput.KEY_RETURN),
                new KeyTrigger(KeyInput.KEY_NUMPADENTER));
        inputManager.addListener((ActionListener) (name, down, tpf) -> {
            if (down && axis("leftAlt", "rightAlt") != 0) {
                toggleFullscreen();
            }
        }, "toggleFullscreen");
    }

    /** Alterna entre ventana y pantalla completa en la ventana SDL existente. */
    private void toggleFullscreen() {
        long window = ((LwjglWindow) getContext()).getWindowHandle();
        if (SDLVideo.SDL_SetWindowFullscreen(window, !fullscreen)) {
            fullscreen = !fullscreen;
        } else {
            System.err.println(text("fullscreen.error") + SDLError.SDL_GetError());
        }
    }
}
