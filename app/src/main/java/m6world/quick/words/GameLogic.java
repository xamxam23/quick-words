package m6world.quick.words;

import java.util.List;
import java.util.Stack;

import m6world.English;

public class GameLogic {
	double score = 0;
	public boolean gameover, next;
	private boolean playing;
	List<Item> items, items4, items5, itemstop;
	Stack<Item> sitems = new Stack<Item>();
	GameActivity main;
	Object lock = new Object(), lock_top = new Object();
	String word_ans;

	public GameLogic(GameActivity gameActivity) {
		this.main = gameActivity;
	}

	public void startGame() {
		synchronized (this) {
			main.elapsed = 0;
			playing = !(gameover = false);
			System.out.println("> " + playing);
		}
	}

	public boolean isPlaying() {
		return playing;
	}

	public void initItems() {
		synchronized (this) {
			items = GameFactory.createItems(main, main.camera.getWidth());
			items4 = GameFactory.createTops(main, main.camera.getWidth(), 4);
			items5 = GameFactory.createTops(main, main.camera.getWidth(), 5);
			for (Item it : items)
				regItem(it);
			initTop(items4);
			initTop(items5);
			sitems.clear();
			setWord();
		}
	}

	private void regItem(Item it) {
		main.scene.attachChild(it);
		main.scene.registerTouchArea(it);
	}

	private void initTop(List<Item> v) {
		for (Item it : v) {
			it.setVisible(false);
			it.istop = true;
			it.setScale(0);
			regItem(it);
		}
	}

	public void setWord() {
		synchronized (sitems) {
			sitems.clear();
		}
		synchronized (lock_top) {
			if (itemstop != null)
				for (Item it : itemstop)
					it.setVisible(false);
			word_ans = GameFactory.setWord(items);
			itemstop = (word_ans.length() == 4) ? items4 : items5;
			next = false;
            main.showWordPrompt(word_ans.length());
		}
	}

	public boolean nextWord() {
		synchronized (lock_top) {
			if (next) {
                StringBuilder completedWord = new StringBuilder();
                for (Item selected : sitems) completedWord.append((char) ('A' + selected.getValue()));
                main.showWordSuccess(completedWord.toString());
				setWord();
				main.pbar.setProgress(main.pbar.getProgress() + 23
						- Math.min(10, (int) (score / 10)));
				return true;
			}
		}
		return false;

	}

	public void selectTop(Item it) {
		synchronized (lock_top) {
			int x = -1;
			if (itemstop != null)
				for (int i = 0; i < itemstop.size(); i++)
					if (it.equals(itemstop.get(i)))
						x = i;
			if (x >= 0 && x + 1 == sitems.size() && !next) {
				Item t = sitems.pop();
				it.setVisible(t.selected = false);
                main.clearWordFeedback();
			}
		}
	}

	public int isGood() {
		List<String> v = English.getWordslike(word_ans);
		String se = "";
		for (Item t : sitems)
			se += (char) (t.getValue() + 'A');
		for (String w : v)
			if (w.indexOf(se) == 0)
				return 1;
		return 0;
	}

	public void select(Item it) {
		synchronized (sitems) {
			if (next || sitems.size() >= word_ans.length()) return;
            int x = sitems.size();
			sitems.push(it);
			itemstop.get(x).setCurrentTileIndex(isGood());
			itemstop.get(x).setText(it.getValue());
			itemstop.get(x).setVisible(true);
			itemstop.get(x).choose();
			if (sitems.size() == word_ans.length()) {
				boolean good = true;
				for (Item t : itemstop)
					if (t.getCurrentTileIndex() != 1) // 1=green/good, 0=red/bad
						good = false;
				next = good;
                if (!good) main.showWordRetry();
			}
		}
	}

	public void unselect() {
		sitems.pop();
		itemstop.get(sitems.size()).setVisible(false);
	}
}