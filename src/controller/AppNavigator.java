package controller;

/**
 * AppNavigator solves the package problem:
 *
 * MainApp is in the DEFAULT package (no package declaration).
 * Classes in a named package (like controller.*) CANNOT import
 * classes from the default package in Java.
 *
 * Solution: store a Runnable for each navigation action here.
 * MainApp registers those runnables at startup.
 * Controllers call AppNavigator.showLogin() / showMain() safely.
 */
public class AppNavigator {

    private static Runnable onShowLogin;
    private static Runnable onShowMain;
    private static Runnable onShowRegister;

    public static void register(Runnable showLogin, Runnable showMain, Runnable showRegister) {
        onShowLogin    = showLogin;
        onShowMain     = showMain;
        onShowRegister = showRegister;
    }

    public static void showMain()     { if (onShowMain     != null) onShowMain.run(); }
    public static void showLogin()    { if (onShowLogin    != null) onShowLogin.run(); }
    public static void showRegister() { if (onShowRegister != null) onShowRegister.run(); }
}
