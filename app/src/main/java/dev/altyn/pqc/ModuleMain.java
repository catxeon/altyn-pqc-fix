package dev.altyn.pqc;

import java.lang.reflect.Method;

import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.XposedModuleInterface;

public class ModuleMain extends XposedModule implements XposedInterface.Hooker {
    private static final String TAG = "AltynPqcFix";
    private static final String TARGET_PACKAGE = "kz.altyn.portalmobile";

    @Override
    public void onPackageLoaded(XposedModuleInterface.PackageLoadedParam param) {
        if (!TARGET_PACKAGE.equals(param.getPackageName()) || !param.isFirstPackage()) {
            return;
        }
        System.setProperty("jdk.tls.namedGroups", "X25519,P-256,P-384");
        try {
            Class<?> platform = Class.forName("com.android.org.conscrypt.Platform");
            Method isPqc = platform.getDeclaredMethod("isPqcDefaultEnabled");
            hook(isPqc).intercept(this);
            log(4, TAG, "Disabled X25519MLKEM768 for " + TARGET_PACKAGE);
        } catch (Throwable t) {
            log(6, TAG, "Failed to hook Platform.isPqcDefaultEnabled", t);
        }
    }

    @Override
    public Object intercept(XposedInterface.Chain chain) {
        return Boolean.FALSE;
    }
}
