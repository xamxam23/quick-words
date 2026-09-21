package m6world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import android.content.Context;
import android.content.SharedPreferences;

public class MyStore {
	// <--
	protected final String STORE = "STORE_01"; // production=13
	Context ctx;

	public MyStore(Context ctx) {
		this.ctx = ctx;
	}

	// --- general
	protected SharedPreferences getStore() {
		return ctx.getSharedPreferences(STORE, Context.MODE_PRIVATE);
	}

	// --- ints
	public void setInt(String key, int value) {
		getStore().edit().putInt(key, value).commit();
	}
	int getInt(String key) {
		return getStore().getInt(key, 0);
	}
	// -- strings
	public void setString(String key, String value) {
		getStore().edit().putString(key, value).commit();
	}
	String getString(String key) {
		return getStore().getString(key, "");
	}

	public int getMode() {
		return getStore().getInt("MODE", 0);
	}

	public void setMode(int mode) {
		setInt("MODE", mode);
	}

	public int getTheme() {
		return getStore().getInt("THEME", 0);
	}

	public void setTheme(int theme) {
		setInt("THEME", theme);
	}
	public boolean getAchieveScore(int score) {
		return getStore().getBoolean("ACHIEVESCORE" + score, false);
	}
	public void setAchieveScore(int score) {
		getStore().edit().putBoolean("ACHIEVESCORE" + score, true).commit();
	}
	public void setAudio() {
		setInt("AUDIO", getAudio() ? 0 : 1);
	}

	public boolean getAudio() {
		return getStore().getBoolean("AUDIO", false);
	}
	
	int MAX_TOP_SCORE_COUNT = 5;

	public void setScores(double value) {
		setLastScore(value);
		List<Double> v = getScores(ctx);
		v.add(value);
		Collections.sort(v);
		Collections.reverse(v);
		while (v.size() > MAX_TOP_SCORE_COUNT)
			v.remove(v.size() - 1);
		String vs = v + "";
		String s = vs.substring(1, vs.length() - 1).replace(" ", "");
		setString(getMode() + "SCORES", s);
	}

	public List<Double> getScores(Context ctx) {
		String s = getString(getMode() + "SCORES");
		List<Double> v = new ArrayList<Double>();
		if (!s.equals(""))
			try {
				for (String i : s.split(",")) {
					v.add(Double.parseDouble(i));
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		while (v.size() > MAX_TOP_SCORE_COUNT)
			v.remove(v.size() - 1);
		return v;
	}
	public int getBestScore(Context ctx){
		List<Double> v = getScores(ctx);
		if (!v.isEmpty()){
			int t = (int)(double)v.get(0);
			return t;
		}
		return 0;
	}

	public void setLastScore(double value) {
		setString(getMode() + "LASTSCORE", "" + value);
	}

	public double getLastScore() {
		try {
			return Double.parseDouble(getString(getMode() + "LASTSCORE"));
		} catch (Exception e) {
		}
		return 0;
	}
	public boolean getAutoLogin() {
		return getStore().getBoolean("AUTOLOGIN", false);
	}

	public void setAutoLogin(boolean is) {
		getStore().edit().putBoolean("AUTOLOGIN", is).commit();
	}
}

