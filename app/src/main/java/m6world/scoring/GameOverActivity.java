package m6world.scoring;

import com.google.android.gms.games.PlayGames;
import m6world.PlayGamesActivity;

import m6world.MyAdmob;
import m6world.MyStore;
import m6world.quick.words.GameActivity;
import m6world.quick.words.MainActivity;
import m6world.quick.words.R;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class GameOverActivity extends PlayGamesActivity {

	public static Context context;
	Button btimed, bmoves;
	ScoreView scoreView;
	TextView tvYouScored;
	MyStore store;
    private MyAdmob admob;
	LinearLayout llscores;
	long lastscore;
	boolean iswifigame;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		store = new MyStore(getApplicationContext());
		setContentView(R.layout.activity_gameover);
		
		try {
			context = getApplicationContext();
			setVolumeControlStream(AudioManager.STREAM_MUSIC);
			// Set full screen view
			getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
					WindowManager.LayoutParams.FLAG_FULLSCREEN);
			btimed = (Button) findViewById(R.id.btimed);
			btimed.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
			bmoves = (Button) findViewById(R.id.bmoves);
			bmoves.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
			TextView tvGameOver = (TextView) findViewById(R.id.tvGameOver);
			tvGameOver.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
			tvYouScored = (TextView) findViewById(R.id.tvYouScored);
			lastscore = (int) store.getLastScore();
			if (lastscore >= 0)
				tvYouScored.setText(getString(R.string.round_score, lastscore));
			else {
				tvYouScored.setVisibility(View.GONE);
				tvGameOver.setVisibility(View.GONE);
			}
			
			scoreView = new ScoreView(this);
			llscores = (LinearLayout) findViewById(R.id.llscores);
			llscores.addView(scoreView.getView());

		} catch (Exception e) {
		}
		try {
			iswifigame = getIntent().getExtras().getBoolean("iswifigame");
			if (iswifigame) {
				int score_peer = getIntent().getExtras().getInt("score_peer");
				String username_peer = getIntent().getExtras().getString(
						"username_peer");

				TextView tvScore_peer = (TextView) findViewById(R.id.tvScore_peer);
				tvScore_peer.setText(username_peer + " " + score_peer);
				tvScore_peer.setVisibility(View.VISIBLE);

				TextView tvVs = (TextView) findViewById(R.id.tvVsOver);
				tvVs.setVisibility(View.VISIBLE);

				if (lastscore > score_peer) {
					tvYouScored.setText("You win " + lastscore);
					tvYouScored.setTextColor(getResources().getColor(
							R.color.limegreen));
				} else if (lastscore < score_peer) {
					tvYouScored.setText("You lose " + lastscore);
					tvYouScored.setTextColor(getResources().getColor(
							R.color.red));
				} else {
					tvYouScored.setText("You draw " + lastscore);
					tvYouScored.setTextColor(getResources().getColor(
							R.color.white));
				}
			}
		} catch (Exception e) {
		}
		setPlayGames();
		admob = new MyAdmob(this, null);
        admob.interstitial(3, false);
	}

    @Override protected void onDestroy() { if (admob != null) admob.destroy(); super.onDestroy(); }

	private void setPlayGames() {
        findViewById(R.id.sign_in_button).setOnClickListener(view -> beginUserInitiatedSignIn());
    }

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
		getMenuInflater().inflate(R.menu.menu, menu);

		return true;
	}

	@Override
	protected void onStart() {
		
		
		super.onStart();
	}

	public void startGame(View v) {
		switch (v.getId()) {
		case R.id.btimed:
			break;
		case R.id.bmoves:
			break;
		}
		synchronized (lock_dialogItent) {
			if (dialogIntent == null) {
				dialogIntent = new Intent(this, GameActivity.class);
				dialogIntent.putExtra("iswifigame", iswifigame);
				startActivityForResult(dialogIntent, 0);
				finish();
			}
		}
	}

	public void apps(View v) {
		try {
			Intent intent = new Intent(Intent.ACTION_VIEW);
			String publisher_name = "Maxime Mbabele";
			intent.setData(Uri.parse("market://search?q=pub:" + publisher_name));
			startActivity(intent);
		} catch (Exception e) {
			error_market();
		}
	}

	private void error_market() {
		Toast.makeText(this, "Error: Couldn't launch the market",
				Toast.LENGTH_SHORT).show();
	}

	public void share(View v) {
		String appName = getString(R.string.app_name);
		String pkName = this.getClass().getPackage().getName();
		String amazon = "http://www.amazon.com/gp/mas/dl/android/";
		String google = "http://play.google.com/store/apps/details?id=";
		String samsung = "http://apps.samsung.com/mars/appquery/appDetail.as?appId=";
		String url = google + (pkName);
		Intent intent = new Intent(Intent.ACTION_SEND);
		intent.putExtra(Intent.EXTRA_TEXT, url);
		intent.setType("text/plain");
		this.startActivity(Intent.createChooser(intent, "Share " + appName));
	}

	public void review(View v) {
		try {
			Intent intent = new Intent(Intent.ACTION_VIEW);
			String pkname = this.getClass().getPackage().getName();
			intent.setData(Uri.parse("market://details?id=" + pkname));
			startActivity(intent);
		} catch (Exception e) {
			error_market();
		}
	}

	public void exit(View v) {
		finish();
	}

	@Override
	public boolean onOptionsItemSelected(android.view.MenuItem item) {
		synchronized (lock_dialogItent) {
			switch (item.getItemId()) {
			case R.id.action_setting:
				break;
			case R.id.action_modes:
				if (dialogIntent == null) {
					dialogIntent = new Intent(this, GameActivity.class);
					startActivityForResult(dialogIntent, 0);
				}
				break;
			case R.id.action_apps:
				apps(null);
				break;
			case R.id.action_review:
				review(null);
				break;
			case R.id.action_share:
				share(null);
				break;
			case R.id.action_exit:
				finish();
				overridePendingTransition(R.anim.push_down_in,
						R.anim.push_down_out);
				break;
			case R.id.action_about:
				break;
			}
			return false;
		}
	}

	Intent dialogIntent;
	Object lock_dialogItent = new Object();
	final int REQUEST_CODE_GOTOVIEW = 0, REQUEST_CODE_ABOUT = 1;

	@Override
	protected void onActivityResult(int requestCode, int resultCode,
			Intent intent) {
		super.onActivityResult(requestCode, resultCode, intent);
		if (resultCode == Activity.RESULT_OK) {
			switch (requestCode) {

			case REQUEST_CODE_GOTOVIEW:
				break;
			}
		}
		synchronized (lock_dialogItent) {
			dialogIntent = null;
		}
	}

	void toast(String str) {
		Toast.makeText(getBaseContext(), str, Toast.LENGTH_SHORT).show();
	}

	@Override
	protected void onPause() {
        if (admob != null) admob.pause();
		super.onPause();
	}

	@Override
	protected void onResume() {
        if (admob != null) admob.resume();

		super.onResume();
	}

	int aa = 0;

	@Override
	public boolean onTouchEvent(MotionEvent event) {
		if (event.getAction() == event.ACTION_DOWN && ++aa % 3 == 0) {
			
			
		}
		return super.onTouchEvent(event);
	}

	public void updateAchieve(int score) {
		int[] r = { R.string.achievement_10, R.string.achievement_20,
				R.string.achievement_30, R.string.achievement_40,
				R.string.achievement_50, R.string.achievement_60, };
		for (int i = 0, step = 10; i < r.length; i++) {
			if (score >= (i + 1) * step
					&& (store.getAchieveScore((i + 2) * step) || score < (i + 2)
							* step)) {
				PlayGames.getAchievementsClient(this).unlock( getString(r[i]));
				store.setAchieveScore((i + 1) * step);
			}
		}
		if (score >= 100) {
			PlayGames.getAchievementsClient(this).unlock(
					getString(R.string.achievement_100));
			store.setAchieveScore(100);
		}
	}

	public void notLoggedIn() {
		try {
			findViewById(R.id.sign_in_button).setVisibility(
					MainActivity.isPlayGamesReady ? View.VISIBLE : View.GONE);
			toast("Sign in to Google Play Games to continue");
		} catch (Exception e) {
		}
	}

	public void leader(View v) {
        showLeaderboard();
    }

	public void updateScore(long score) {
		try {
			if (score >= 0)
				PlayGames.getLeaderboardsClient(this).submitScore(
						getString(R.string.leaderboard_time_mode_high_scores),
						score);
		} catch (Exception e) {
		}
	}

	public void achieve(View v) {
        showAchievements();
    }

	@Override
	public void onSignInFailed() {
        // The shared activity displays the disconnected state; local play remains available.
    }

	@Override
	public void onSignInSucceeded() {
		try {
			if (MainActivity.isPlayGamesReady) {
				
				
				updateAchieve((int) lastscore);
				updateScore((int) lastscore);
			}
		} catch (Exception e) {
		}
	}
}