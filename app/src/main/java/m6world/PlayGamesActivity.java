package m6world;

import android.app.Activity;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.games.AuthenticationResult;
import com.google.android.gms.games.PlayGames;
import com.google.android.gms.tasks.Task;
import m6world.quick.words.R;

/** Keeps authentication independent of the lifetime of Google's sign-in UI. */
public abstract class PlayGamesActivity extends Activity {
    private boolean requestInFlight;
    private boolean authenticated;
    private boolean failed;
    private Runnable pendingAction;

    @Override protected void onResume() {
        super.onResume();
        if (!requestInFlight) checkAuthentication();
        renderSignIn();
    }

    private void checkAuthentication() {
        requestInFlight = true;
        // Do not scope this listener to Activity.onStop: Google's sign-in UI stops us.
        PlayGames.getGamesSignInClient(this).isAuthenticated()
                .addOnCompleteListener(task -> finishAuthentication(task, false));
    }

    protected void beginUserInitiatedSignIn() {
        if (requestInFlight || authenticated) return;
        requestInFlight = true;
        failed = false;
        renderSignIn();
        PlayGames.getGamesSignInClient(this).signIn()
                .addOnCompleteListener(task -> finishAuthentication(task, true));
    }

    private void finishAuthentication(Task<AuthenticationResult> task, boolean interactive) {
        if (isDestroyed() || isFinishing()) return;
        requestInFlight = false;
        boolean wasAuthenticated = authenticated;
        authenticated = task.isSuccessful() && task.getResult().isAuthenticated();
        if (authenticated) {
            failed = false;
            if (!wasAuthenticated) onSignInSucceeded();
        } else {
            if (interactive || !task.isSuccessful()) failed = true;
            onSignInFailed();
            if (!task.isSuccessful()) logFailure(task.getException());
            else if (interactive) Log.w("QuickWordsGames",
                    "Profile selection returned unauthenticated; package=" + getPackageName());
            if (interactive) Toast.makeText(this, R.string.games_unavailable, Toast.LENGTH_LONG).show();
        }
        renderSignIn();
        Runnable action = pendingAction;
        pendingAction = null;
        if (authenticated && action != null) action.run();
    }

    private void renderSignIn() {
        Button button = findViewById(R.id.sign_in_button);
        if (button != null) {
            button.setVisibility(View.VISIBLE);
            button.setEnabled(!requestInFlight && !authenticated);
            button.setText(requestInFlight ? R.string.games_connecting : authenticated
                    ? R.string.games_connected : failed ? R.string.games_retry : R.string.play_games_sign_in);
        }
        TextView status = findViewById(R.id.gamesStatus);
        if (status != null) {
            status.setText(authenticated ? R.string.games_online_hint : failed
                    ? R.string.games_unavailable : R.string.games_optional);
        }
    }

    private void whenSignedIn(Runnable action) {
        if (authenticated) action.run();
        else {
            pendingAction = action;
            // A silent check can finish without authentication. Let the player explicitly retry.
            if (requestInFlight) Toast.makeText(this, R.string.games_connecting, Toast.LENGTH_SHORT).show();
            else beginUserInitiatedSignIn();
        }
    }

    protected void showLeaderboard() {
        whenSignedIn(() -> PlayGames.getLeaderboardsClient(this)
                .getLeaderboardIntent(getString(R.string.leaderboard_time_mode_high_scores))
                .addOnSuccessListener(this, intent -> startActivityForResult(intent, 12))
                .addOnFailureListener(this, this::showGamesFailure));
    }

    protected void showAchievements() {
        whenSignedIn(() -> PlayGames.getAchievementsClient(this).getAchievementsIntent()
                .addOnSuccessListener(this, intent -> startActivityForResult(intent, 10))
                .addOnFailureListener(this, this::showGamesFailure));
    }

    private void showGamesFailure(Exception error) {
        logFailure(error);
        Toast.makeText(this, R.string.games_unavailable, Toast.LENGTH_LONG).show();
    }

    private void logFailure(Exception error) {
        int status = error instanceof ApiException ? ((ApiException) error).getStatusCode() : -1;
        Log.w("QuickWordsGames", "Play Games failed: status=" + status + ", package=" + getPackageName(), error);
    }

    public abstract void onSignInSucceeded();
    public abstract void onSignInFailed();
}
