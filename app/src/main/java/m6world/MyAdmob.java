package m6world;

import android.app.Activity;
import android.widget.LinearLayout;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import m6world.quick.words.BuildConfig;

public class MyAdmob {
    private final Activity activity;
    private AdView adView;
    private boolean destroyed;
    private boolean resumed;

    public MyAdmob(Activity activity, LinearLayout layout) {
        this.activity = activity;
        MobileAds.initialize(activity.getApplicationContext(), status -> activity.runOnUiThread(() -> {
            if (!isAlive()) return;
            if (layout != null) layout.post(() -> {
                if (!isAlive()) return;
                adView = new AdView(activity);
                adView.setAdSize(AdSize.BANNER);
                adView.setAdUnitId(BuildConfig.BANNER_AD_UNIT_ID);
                layout.addView(adView);
                adView.loadAd(new AdRequest.Builder().build());
                if (!resumed) adView.pause();
            });
        }));
    }
    private boolean isAlive() {
        return !destroyed && !activity.isFinishing() && !activity.isDestroyed();
    }
    public void pause() {
        resumed = false;
        if (adView != null) adView.pause();
    }
    public void resume() {
        resumed = true;
        if (adView != null) adView.resume();
    }
    public void destroy() {
        destroyed = true;
        if (adView != null) {
            android.view.ViewParent parent = adView.getParent();
            if (parent instanceof android.view.ViewGroup) ((android.view.ViewGroup) parent).removeView(adView);
            adView.destroy();
            adView = null;
        }
    }
}
