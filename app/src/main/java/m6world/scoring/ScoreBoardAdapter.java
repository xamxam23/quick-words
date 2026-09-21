package m6world.scoring;

import java.util.List;

import m6world.quick.words.R;
import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;

public class ScoreBoardAdapter extends BaseAdapter {
	private List<Double> scores;
	private int selectedPos = -1;
	Activity activity;
	ListView lv;
	public int lastscore;

	public ScoreBoardAdapter(Activity activity, ListView lv, List<Double> scores) {
		this.activity = activity;
		this.scores = scores;
		this.lv = lv;
	}

	public void setSelectedPosition(int pos) {
		selectedPos = pos;
		notifyDataSetChanged();
	}

	public int getSelectedPosition() {
		return selectedPos;
	}

	int last;

	public void update(List<Double> data, int lastscore) {
		scores = data;
		this.lastscore = lastscore;
		last = 0;
		notifyDataSetChanged();
	}

	@Override
	public int getCount() {
		return scores.size();
	}

	@Override
	public Object getItem(int index) {
		return scores.get(index);
	}

	@Override
	public long getItemId(int index) {
		return index;
	}

	@Override
	public View getView(final int position, View convertView, ViewGroup parent) {
		// View v = new CallLog_AdapterView(this.context, log);
		final View v = activity.getLayoutInflater().inflate(
				R.layout.score_item, null);
		if (scores.isEmpty())
			return v;
		double d = scores.get(position);
		final int score = (int) d;

		TextView tvRank = (TextView) v.findViewById(R.id.tvRank);
		TextView tvScore = (TextView) v.findViewById(R.id.tvScore);
	
		tvRank.setText((position + 1) + ": ");
		tvScore.setText("" + score);
		if (position == 0 ) last = 0;
		boolean islast = last == 0 && score == lastscore;
		if (islast) {
			last++;
        }
        v.setBackgroundResource(R.drawable.style_bt_start);
        if (islast) tvScore.setTextColor(activity.getColor(R.color.qw_accent));
		return v;
	}
}