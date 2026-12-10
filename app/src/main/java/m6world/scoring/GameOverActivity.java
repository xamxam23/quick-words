package m6world.scoring;

import m6world.MyAdmob;
import m6world.MyStore;
import m6world.quick.words.GameActivity;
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

public class GameOverActivity extends Activity {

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
		admob = new MyAdmob(this, null);
        admob.interstitial(3, false);
	}

    @Override protected void onDestroy() { if (admob != null) admob.destroy(); super.onDestroy(); }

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
}
