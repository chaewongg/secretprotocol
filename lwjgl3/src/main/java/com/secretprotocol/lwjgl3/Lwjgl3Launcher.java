package com.secretprotocol.lwjgl3;

import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.scenes.scene2d.utils.UIUtils;
import com.secretprotocol.Main;
import org.lwjgl.glfw.GLFW;

public class Lwjgl3Launcher {

    public static void main(String[] args) {
        if (StartupHelper.startNewJvmIfRequired()) return;

        if (UIUtils.isLinux) {
            String display = System.getenv("DISPLAY");
            if (display != null && !display.isEmpty()) {
                GLFW.glfwInitHint(GLFW.GLFW_PLATFORM, GLFW.GLFW_PLATFORM_X11);
            }
        }

        createApplication();
    }

    private static Lwjgl3Application createApplication() {
        return new Lwjgl3Application(
            new Main(),
            getDefaultConfiguration()
        );
    }

    private static Lwjgl3ApplicationConfiguration getDefaultConfiguration() {
        Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();
        configuration.setTitle("Secret Protocol");
        configuration.useVsync(true);
        configuration.setForegroundFPS(Lwjgl3ApplicationConfiguration.getDisplayMode().refreshRate + 1);

        // Pantalla completa sin bordes (capturable por Windows, Discord y OBS)
        DisplayMode modoMonitor = Lwjgl3ApplicationConfiguration.getDisplayMode();
        configuration.setDecorated(false);
        configuration.setWindowedMode(modoMonitor.width, modoMonitor.height);
        configuration.setWindowPosition(0, 0);

        // Evita que el juego se minimice al abrir Win+Shift+S, Discord u OBS
        configuration.setAutoIconify(false);

        configuration.setWindowIcon(
            "Identity/Icon/SP128.png",
            "Identity/Icon/SP64.png",
            "Identity/Icon/SP32.png",
            "Identity/Icon/SP16.png"
        );

        return configuration;
    }
}