package galeria;

import com.jme3.system.AppSettings;
import com.jme3.system.JmeSystem;
import org.ngengine.platform.NGEPlatform;
import org.ngengine.platform.teavm.TeaVMPlatform;
import org.ngengine.web.context.WebSystem;

/** Arranca la escena compartida con el backend WebGL de NGE. */
public final class GaleriaWeb extends Galeria {
    /** Arranca en un hilo de TeaVM que puede esperar a que el navegador cargue los recursos. */
    public static void main(String[] args) {
        new Thread(() -> {
            NGEPlatform.set(new TeaVMPlatform());
            JmeSystem.setSystemDelegate(new WebSystem());
            GaleriaWeb app = new GaleriaWeb();
            AppSettings settings = new AppSettings(true);
            settings.setTitle("Galería 3D");
            settings.setGammaCorrection(false);
            settings.setAudioRenderer(null);
            app.setSettings(settings);
            app.setShowSettings(false);
            app.setPauseOnLostFocus(false);
            app.start();
        }).start();
    }

    /** Ajusta el giro con ratón y deja Esc al navegador. */
    @Override
    protected void configurePlatformControls() {
        inputManager.deleteMapping(INPUT_MAPPING_EXIT);
        inputManager.setAxisDeadZone(0f);
        flyCam.setRotationSpeed(2.5f);
    }

    /** Selecciona la ayuda adaptada a los controles del navegador. */
    @Override
    protected String controlsKey() {
        return "controls.web";
    }
}

