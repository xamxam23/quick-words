package m6world.quick.words;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import m6world.English;

import org.andengine.util.color.Color;
import org.andengine.util.color.ColorUtils;

public class GameFactory {
	static Random rand = new Random();
	private static float d, r;

	public static float RC = 3, CC = RC; // row,column count 5x5
	public static int COLOR_COUNT = 5; // default is 4

	static int black, blue, violet, red, white, green, yellow;
	public static Color[] colors = new Color[6];

	public static void init(GameActivity game) {
		black = game.getApplicationContext().getResources()
				.getColor(R.color.black);
		blue = game.getApplicationContext().getResources()
				.getColor(R.color.skyblue);
		violet = game.getApplicationContext().getResources()
				.getColor(R.color.purple);
		red = game.getApplicationContext().getResources().getColor(R.color.red);
		white = game.getApplicationContext().getResources()
				.getColor(R.color.white);
		green = game.getApplicationContext().getResources()
				.getColor(R.color.green);
		yellow = game.getApplicationContext().getResources()
				.getColor(R.color.yellow);
		int[] t = { red, green, blue, yellow, white };
		colors = new Color[t.length];
		for (int i = 0; i < t.length; i++) {
			colors[i] = ColorUtils.convertARGBPackedIntToColor(t[i]);
		}
	}

	public static int getRC() {
		return (int) RC;
	}

	public static int getCC() {
		return (int) CC;
	}

	static int bg() {
		// Red and green are reserved for feedback on selected letters.
		return LetterTileSource.UNSELECTED_TILE;
	}

	public static List<Item> createItems(GameActivity game, float w) {

		List<Item> items = new ArrayList<Item>();
		float x = 0, y = 0;
		float dx = 0, dy = 0;

		d = w / (CC);
		r = d / 2f;

		for (int i = 0; i < RC; i++)
			for (int j = 0; j < CC; j++) {
				x = d * j;
				y = d * i + r / 4 + d;
				if (i == 0 && j == 0)
					continue;
				if (i == 0 && j == CC - 1)
					continue;
				if (i == RC - 1 && j == 0)
					continue;
				if (i == RC - 1 && j == CC - 1)
					continue;
				items.add(new Item(80, game, 0, bg(), x, y, r));
			}
		setWord(items);
		return items;
	}

	public static List<Character> shuffle(String word) {
		List<Character> v = new ArrayList<Character>();
		for (char c : word.toCharArray())
			v.add(c);
		Collections.shuffle(v);
		return v;
	}

	static int test = 0;

	public static String setWord(List<Item> items) {
		String word = English.getRandomWord();
		//if (test++ < 5)
			//word = "ABCD";
		List<Character> v = shuffle(word);
		if (items != null)
			for (int i = 0, k = 0; i < items.size(); i++) {
				if (i == 2 && word.length() == 4) {
					items.get(i).setVisible(false);
					continue;
				}
				items.get(i).initScale();
				items.get(i).setText(v.get(k++) - 'A');
				items.get(i).setVisible(true);
				items.get(i).setSelected(false);

			}
		return word;
	}

	public static List<Item> createTops(GameActivity game, float w, int z) {
		List<Item> items = new ArrayList<Item>();
		float dt = w / z, rt = dt / 2f;
		for (int i = 0; i < z; i++)
			items.add(new Item(62, game, 0, 0, dt * i, rt / 20f, rt));

		return items;
	}

	public static int createNum() {
		return rand.nextInt(COLOR_COUNT);
	}
}
