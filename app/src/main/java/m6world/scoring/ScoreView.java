package m6world.scoring;

import java.util.List;

import m6world.MyStore;
import m6world.quick.words.R;
import android.app.Activity;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

public class ScoreView {
	ScoreBoardAdapter sbAdapter;
	Activity main;
	View view;
	public TextView tvYouScored;
	MyStore store;
	ScoreBoardAdapter adp;
	
	public ScoreView(Activity main) {
		this.main = main;
		store = new MyStore(main.getApplicationContext());
		view = main.getLayoutInflater().inflate(R.layout.score_view, null);
		ListView lvScoreBox = (ListView) view.findViewById(R.id.lvScoreBox);
		TextView tvTitle = (TextView) view.findViewById(R.id.tvTitle);
		int mode = store.getMode();
		tvTitle.setText(R.string.your_scores);
		adp = new ScoreBoardAdapter(main, lvScoreBox,
				store.getScores(main));
		lvScoreBox.setAdapter(adp);
		update(store.getLastScore());
	}

	public View getView() {
		return view;
	}
	public void update(){
		update(store.getLastScore());
	}
	public void update(double score) {
		List<Double> t = store.getScores(main.getApplicationContext());
		adp.update(t, (int)score);
	}
}
