package m6world;

import android.app.Activity;
import android.app.Application;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import com.google.android.gms.games.PlayGamesSdk;

public class QuickWordsApplication extends Application {
    @Override public void onCreate() {
        super.onCreate();
        PlayGamesSdk.initialize(this);
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity activity, Bundle state) {
                if (!activity.getClass().getName().startsWith("m6world.")) return;
                View content = activity.findViewById(android.R.id.content);
                content.setOnApplyWindowInsetsListener((view, insets) -> {
                    if (Build.VERSION.SDK_INT >= 30) {
                        android.graphics.Insets safe = insets.getInsets(
                                WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                        view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
                        return WindowInsets.CONSUMED;
                    }
                    view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                            insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
                    return insets.consumeSystemWindowInsets();
                });
                content.requestApplyInsets();
            }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityResumed(Activity a) { }
            @Override public void onActivityPaused(Activity a) { }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle state) { }
            @Override public void onActivityDestroyed(Activity a) { }
        });
    }
}
