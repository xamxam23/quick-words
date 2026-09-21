package m6world.quick.words;

import java.util.Random;

import org.andengine.entity.sprite.TiledSprite;
import org.andengine.entity.text.Text;
import org.andengine.input.touch.TouchEvent;
import org.andengine.opengl.font.Font;
import org.andengine.opengl.texture.TextureOptions;
import org.andengine.opengl.texture.atlas.bitmap.BitmapTextureAtlas;
import org.andengine.opengl.texture.region.ITiledTextureRegion;
import org.andengine.util.color.Color;

import android.graphics.Typeface;

public class Item extends TiledSprite {
	private int value, bg;
	public boolean selected = false, istop;
	public int row, col;
	float dr, drc, br;
	int bri;

	private float r;

	public void setRC(int row, int col) {
		this.row = row;
		this.col = col;
	}

	public int manhattan(Item it) {
		return Math.abs(it.row - row) + Math.abs(it.col - col);
	}

	public static ITiledTextureRegion ittr;
	GameActivity game;

	public Item(int FontSize, GameActivity game, int value, int bg, float x,
			float y, float r) {
		super(x, y, 2 * r, 2 * r, ittr, game.getVertexBufferObjectManager());
		this.FontSize = FontSize;
		this.game = game;
		this.setX(x);
		this.setY(y);
		this.r = r;
		setCurrentTileIndex(this.bg = bg);
		movespeed = r / 6f;
		dr = r / 1.7f;// 1.75 / dr <= drc
		drc = r / 1.3f;// was 1.5
		bri = (int) (br = r / 2.5f);// was 2.75
		// setScale(0.7f);
		this.value = value;
		char v = (char) ('A' + value);
		text = new Text(0, 0, initFont(), v + "",
				game.getVertexBufferObjectManager());
		text.setColor(Color.WHITE);
		text.setPosition((this.getWidth() - text.getWidth()) / 2,
				(this.getHeight() - text.getHeight()) / 2);
		this.attachChild(setText(this.value = value));
	}

	Text text;

	static Random rand = new Random();

	public Text setText(int c) {
		text.setText("" + (char) ('A' + (this.value = c)));
		text.setPosition((this.getWidth() - text.getWidth()) / 2,
				(this.getHeight() - text.getHeight()) / 2);
		return text;
	}

	int FontSize = 100;

	BitmapTextureAtlas mFontTexture;
	Font mFont;

	private Font initFont() {
		if (mFontTexture == null) {
			mFontTexture = new BitmapTextureAtlas(game.getTextureManager(),
					1024, 1024, TextureOptions.BILINEAR_PREMULTIPLYALPHA);
			game.getTextureManager().loadTexture(mFontTexture);
		}
		if (mFont == null) {
			this.mFont = new Font(game.getFontManager(), mFontTexture,
					Typeface.create(Typeface.DEFAULT, Typeface.BOLD), FontSize,
					true, Color.WHITE);
			game.getFontManager().loadFont(this.mFont);
		}
		return mFont;
	}

	public void setSelected(boolean is) {
		this.selected = is;
	}

	// int iw, ih;

	float movespeed;
	float x, y;

	public void move(float $y) {
		y = getY();
		if (Math.abs(y - $y) > 0.1) {
			y += ($y - y) / Math.max(2, movespeed);
		} else {
			y = $y;
		}
		setY(y);
	}

	public boolean isTouching(float tx, float ty) {
		return contains(tx, ty);
	}

	@Override
	public boolean onAreaTouched(TouchEvent pSceneTouchEvent,
			float pTouchAreaLocalX, float pTouchAreaLocalY) {

		switch (pSceneTouchEvent.getAction()) {
		case TouchEvent.ACTION_DOWN:
		case TouchEvent.ACTION_MOVE:
			if (istop) {
				if (isVisible()) {
					game.logic.selectTop(this);
				} else {
					return false;
				}
			} else if (isVisible() && !selected && scale >= 1) {
				game.logic.select(this);
				selected = true;
			}
			break;
		case TouchEvent.ACTION_UP:
			game.nextWord();
			break;
		}
		return true;
	}

	public float scale = 1;
	public float scaletop = 0;

	public void choose() {
		setScale(scaletop = 0);
	}

	public void initScale() {
		setScale(scale = 0.5f);
	}

	@Override
	protected void onManagedUpdate(final float pSecondsElapsed) {
		if (istop) {
			if (scaletop < 1)
				setScale(scaletop += 0.1);
		} else if (selected) {
			scale -= 0.1;
			if (scale < 0)
				scale = 0;
			setScale(scale);
		} else {
			if (scale < 1) {
				setScale(scale += 0.04f);
			}
		}
		super.onManagedUpdate(pSecondsElapsed);
	}

	public boolean isSelected() {
		return selected;
	}

	public int getValue() {
		return value;
	}

	public int getBg() {
		return bg;
	}

	public void setValue(int n) {
		setCurrentTileIndex(this.value = n);
	}
}