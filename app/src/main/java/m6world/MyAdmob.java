package m6world;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.widget.LinearLayout;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import m6world.quick.words.BuildConfig;

public class MyAdmob {
    private final Activity activity;
    private AdView adView;
    private boolean destroyed;
    private boolean resumed;
    private boolean initialized;
    private boolean pendingInterstitial;

    public MyAdmob(Activity activity, LinearLayout layout) {
        this.activity = activity;
        MobileAds.initialize(activity.getApplicationContext(), status -> activity.runOnUiThread(() -> {
            if (!isAlive()) return;
            initialized = true;
            if (layout != null) layout.post(() -> {
                if (!isAlive()) return;
                adView = new AdView(activity);
                adView.setAdSize(AdSize.BANNER);
                adView.setAdUnitId(BuildConfig.BANNER_AD_UNIT_ID);
                layout.addView(adView);
                adView.loadAd(new AdRequest.Builder().build());
                if (!resumed) adView.pause();
            });
            if (pendingInterstitial) loadInterstitial();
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
        pendingInterstitial = false;
        if (adView != null) {
            android.view.ViewParent parent = adView.getParent();
            if (parent instanceof android.view.ViewGroup) ((android.view.ViewGroup) parent).removeView(adView);
            adView.destroy();
            adView = null;
        }
    }
    public void interstitial(int howOften, boolean force) {
        SharedPreferences store = activity.getSharedPreferences("STORE_ADS", Context.MODE_PRIVATE);
        int count = store.getInt("INTERSTITIAL", 0);
        if (howOften > 0) store.edit().putInt("INTERSTITIAL", count + 1).apply();
        if (force || (howOften > 0 && count % howOften == 0)) {
            pendingInterstitial = true;
            if (initialized) loadInterstitial();
        }
    }
    private void loadInterstitial() {
        pendingInterstitial = false;
        InterstitialAd.load(activity, BuildConfig.INTERSTITIAL_AD_UNIT_ID,
                new AdRequest.Builder().build(), new InterstitialAdLoadCallback() {
                    @Override public void onAdLoaded(InterstitialAd ad) {
                        if (isAlive() && resumed && activity.hasWindowFocus()) ad.show(activity);
                    }
                    @Override public void onAdFailedToLoad(LoadAdError error) {
                        Log.d("QuickWordsAds", "Interstitial unavailable: " + error.getCode());
                    }
                });
    }
}
