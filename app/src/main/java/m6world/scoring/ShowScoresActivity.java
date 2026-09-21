package m6world.scoring;

import m6world.MyStore;
import m6world.quick.words.R;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class ShowScoresActivity extends Activity {
	MyStore store;
	Button btimed, bmoves;
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_showscores);
		store = new MyStore(getApplicationContext());
		
		btimed = (Button) findViewById(R.id.btimed);
		btimed.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));

		bmoves = (Button) findViewById(R.id.bmoves);
		bmoves.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
		TextView tv = (TextView) findViewById(R.id.tvShowScores);
		tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
	}

	Object lock = new Object();
	Intent intent;

	public void showScores(View v) {
		
		if (intent == null) {
			store.setLastScore(-1);
			switch (v.getId()) {
			case R.id.btimed:
				store.setMode(0);
				break;
			case R.id.bmoves:
				store.setMode(1);
				break;
			}
			intent = new Intent(this, GameOverActivity.class);
			startActivityForResult(intent, 0);
			//overridePendingTransition(R.anim.push_down_in,
				//	R.anim.push_down_out);
			finish();
		}
	}
}