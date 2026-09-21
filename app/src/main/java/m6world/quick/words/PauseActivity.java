package m6world.quick.words;

import m6world.MyStore;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Toast;

public class PauseActivity extends Activity {

	Button brestart, bresume, bexit;
	MyStore store;

	@Override
	public void onCreate(Bundle savedInstanceState) {

		super.onCreate(savedInstanceState);
		try {
			store = new MyStore(getApplicationContext());
			setContentView(R.layout.activity_pause);
			setVolumeControlStream(AudioManager.STREAM_MUSIC);
			// Set full screen view
			getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
					WindowManager.LayoutParams.FLAG_FULLSCREEN);

			brestart = (Button) findViewById(R.id.brestart);
			brestart.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));

			bresume = (Button) findViewById(R.id.bresume);
			bresume.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));

			bexit = (Button) findViewById(R.id.bexit);
			bexit.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	void toast(String str) {
		Toast.makeText(getBaseContext(), str, Toast.LENGTH_SHORT).show();
	}

	@Override
	protected void onDestroy() {
		// TODO Auto-generated method stub
		super.onDestroy();
	}

	public void restart(View v) {
		Bundle b = new Bundle();
		b.putInt("result", 0);
		Intent intent = new Intent();
		intent.putExtras(b);
		setResult(RESULT_OK, intent);
		finish();
	}

	public void resume(View v) {
		Bundle b = new Bundle();
		b.putInt("result", 1);
		Intent intent = new Intent();
		intent.putExtras(b);
		setResult(RESULT_OK, intent);
		finish();
	}

	public void exit(View v) {
		Bundle b = new Bundle();
		b.putInt("result", 2);
		Intent intent = new Intent();
		intent.putExtras(b);
		setResult(RESULT_OK, intent);
		finish();
		finish();
	}
}