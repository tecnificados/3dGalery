package galeria;

import com.jme3.asset.AssetLoader;
import com.jme3.asset.AssetLocator;
import com.jme3.asset.AssetProcessor;
import com.jme3.asset.cache.AssetCache;
import com.jme3.material.TechniqueDef;
import com.jme3.material.logic.TechniqueDefLogic;
import com.jme3.export.Savable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.teavm.classlib.ReflectionContext;
import org.teavm.classlib.ReflectionSupplier;
import org.teavm.model.ClassReader;
import org.teavm.model.MethodDescriptor;
import org.teavm.model.MethodReader;
import org.teavm.model.ValueType;

/** Conserva los constructores que jMonkeyEngine usa al cargar recursos por reflexión. */
public final class GalleryReflection implements ReflectionSupplier {
    /** Expone los constructores de recursos y los métodos de clonación que invoca el motor. */
    @Override
    public Collection<MethodDescriptor> getAccessibleMethods(ReflectionContext context, String className) {
        ClassReader model = context.getClassSource().get(className);
        if (model == null) {
            return List.of();
        }
        List<MethodDescriptor> methods = new ArrayList<>();
        try {
            Class<?> type = context.getClassLoader().loadClass(className);
            if (AssetLoader.class.isAssignableFrom(type) || AssetLocator.class.isAssignableFrom(type)
                    || AssetCache.class.isAssignableFrom(type) || AssetProcessor.class.isAssignableFrom(type)
                    || Savable.class.isAssignableFrom(type)) {
                methods.add(new MethodDescriptor("<init>", ValueType.VOID));
            }
            if (TechniqueDefLogic.class.isAssignableFrom(type)) {
                methods.add(new MethodDescriptor("<init>", ValueType.object(TechniqueDef.class.getName()), ValueType.VOID));
            }
            if (Cloneable.class.isAssignableFrom(type)) {
                for (MethodReader method : model.getMethods()) {
                    if (method.getName().equals("clone") && method.parameterCount() == 0) {
                        methods.add(method.getDescriptor());
                    }
                }
            }
        } catch (ClassNotFoundException ignored) {
            // TeaVM también consulta clases que solamente existen en su propia biblioteca.
        }
        return methods;
    }

    /** La galería no carga campos por reflexión. */
    @Override
    public Collection<String> getAccessibleFields(ReflectionContext context, String className) {
        return List.of();
    }
}

