package galeria;

import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.system.AppSettings;
import com.jme3.system.JmeSystem;
import org.ngengine.platform.NGEPlatform;
import org.ngengine.platform.teavm.TeaVMPlatform;
import org.ngengine.web.context.WebSystem;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/** Arranca la escena compartida con el backend WebGL de NGE. */
public final class GaleriaWeb extends Galeria {
    private static final float MOUSE_SENSITIVITY = 2.5f / 1024f;
    private static final float MAX_PITCH = 89f * FastMath.DEG_TO_RAD;

    @JSFunctor
    private interface MouseLook extends JSObject {
        void move(float dx, float dy);
    }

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
        flyCam.setEnabled(false);
        listenForMouseLook(this::lookWithMouse);
    }

    /** Captura el ratón al entrar en la sala y lee su desplazamiento relativo. */
    @JSBody(params = "look", script = """
            const canvas = document.getElementById('nge');
            canvas.addEventListener('click', event => {
                event.stopImmediatePropagation();
                if (document.pointerLockElement !== canvas) {
                    const request = canvas.requestPointerLock();
                    if (request) request.catch(error => console.warn(error));
                }
            }, true);
            document.addEventListener('mousemove', event => {
                if (document.pointerLockElement === canvas) {
                    look(event.movementX, event.movementY);
                }
            });
            """)
    private static native void listenForMouseLook(MouseLook look);

    /** Gira sin límites horizontales y mantiene la inclinación lejos de los polos. */
    private void lookWithMouse(float dx, float dy) {
        Vector3f direction = cam.getDirection();
        float yaw = FastMath.atan2(direction.x, -direction.z) + dx * MOUSE_SENSITIVITY;
        float pitch = FastMath.clamp(FastMath.asin(direction.y) - dy * MOUSE_SENSITIVITY,
                -MAX_PITCH, MAX_PITCH);
        float horizontal = FastMath.cos(pitch);
        cam.lookAtDirection(new Vector3f(FastMath.sin(yaw) * horizontal, FastMath.sin(pitch),
                -FastMath.cos(yaw) * horizontal), Vector3f.UNIT_Y);
    }

    /** Selecciona la ayuda adaptada a los controles del navegador. */
    @Override
    protected String controlsKey() {
        return "controls.web";
    }
}
