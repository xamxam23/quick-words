package m6world.quick.words;

import java.io.BufferedReader;
import java.io.InputStreamReader;

import m6world.English;
import m6world.MyAdmob;
import m6world.MyStore;
import m6world.scoring.GameOverActivity;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.AssetManager;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.google.android.gms.games.PlayGames;
import m6world.PlayGamesActivity;

public class MainActivity extends PlayGamesActivity {
	public static boolean isGooglePlayStore = true;
	public static boolean isPlayGamesReady = true;
	public static boolean isSmasungGroupPlay = false;
	public static Context context;
	MyAdmob admob;
	Button bexit;

	MyStore store;

	@Override
	public void onCreate(Bundle savedInstanceState) {

		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);
		Log.d("x-x", "onCreate");
		try {
			context = getApplicationContext();
			store = new MyStore(getApplicationContext());
			setVolumeControlStream(AudioManager.STREAM_MUSIC);
			// Set full screen view
			getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
					WindowManager.LayoutParams.FLAG_FULLSCREEN);
		} catch (Exception e) {
		}
		admob = new MyAdmob(this, (LinearLayout) findViewById(R.id.admob));
		loadWords();

		if (!isSmasungGroupPlay)
			findViewById(R.id.bchord).setVisibility(View.GONE);

		setPlayGames();
	}

	@Override
	protected void onStart() {
		// TODO Auto-generated method stub
		super.onStart();
		Log.d("x-x", "onStart");
	}
	
	private void setPlayGames() {
        findViewById(R.id.sign_in_button).setOnClickListener(view -> beginUserInitiatedSignIn());
    }

	private void loadWords() {
		English.init();
		new Thread(new Runnable() {
			@Override
			public void run() {
				try {
					String dir = "words";
					AssetManager am = getAssets();
					String[] files = am.list(dir);
					for (String s : files) {
						BufferedReader br = new BufferedReader(
								new InputStreamReader(am.open(dir + "/" + s)));
						String line = "";
						while ((line = br.readLine()) != null)
							English.add(line);
						br.close();
					}
					English.shuffle();
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}).start();
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
		getMenuInflater().inflate(R.menu.menu, menu);

		return true;
	}

	public void startGame(View v) {
		boolean ischord = false;
		switch (v.getId()) {
		case R.id.btimed:
			store.setMode(0);
			break;
		case R.id.bmoves:
			store.setMode(1);
			break;
		case R.id.bchord:
			store.setMode(0);
			ischord = true;
			break;
		}

		synchronized (lock_dialogItent) {
			if (dialogIntent == null) {
				dialogIntent = new Intent(this, GameActivity.class);
				dialogIntent.putExtra("ischord", ischord);
				startActivityForResult(dialogIntent, 0);
			}
		}
	}

	public void notLoggedIn() {
		if (isPlayGamesReady)
			try {
				findViewById(R.id.sign_in_button).setVisibility(
						isPlayGamesReady ? View.VISIBLE : View.GONE);
				toast("Sign in to Google Play Games to continue");
			} catch (Exception e) {
			}
	}

	public void leader(View v) {
        showLeaderboard();
    }

	public void achieve(View v) {
        showAchievements();
    }

	public void showScores(View v) {

		synchronized (lock_dialogItent) {
			if (dialogIntent == null) {
				dialogIntent = new Intent(this, GameOverActivity.class);
				store.setLastScore(-1);
				startActivityForResult(dialogIntent, 0);
				// overridePendingTransition(R.anim.push_down_in,
				// R.anim.push_down_out);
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
		if (admob != null)
			admob.pause();
		super.onPause();
	}

	@Override
	protected void onResume() {
		super.onResume();
		if (admob != null)
			admob.resume();
		Log.d("x-x", "onResume");
	}

    @Override protected void onDestroy() {
        if (admob != null) admob.destroy();
        super.onDestroy();
    }

	int aa = 0;

	public void exit(View v) {
		finish();
	}

	@Override
	public void onSignInFailed() {
        // The shared activity displays the disconnected state; local play remains available.
    }

	@Override
	public void onSignInSucceeded() {
		try {
			if (isPlayGamesReady) {
				
				
				if (store.getScores(this).size() >= 0)
					PlayGames.getLeaderboardsClient(this).submitScore(
									getString(R.string.leaderboard_time_mode_high_scores),
									(int) store.getBestScore(this));
			}
		} catch (Exception e) {
		}
	}

}