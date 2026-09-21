package m6world.quick.words;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import m6world.MyAdmob;
import m6world.MyStore;
import m6world.scoring.GameOverActivity;

import org.andengine.engine.camera.Camera;
import org.andengine.engine.handler.IUpdateHandler;
import org.andengine.engine.options.EngineOptions;
import org.andengine.engine.options.ScreenOrientation;
import org.andengine.engine.options.resolutionpolicy.RatioResolutionPolicy;
import org.andengine.entity.primitive.Rectangle;
import org.andengine.entity.scene.IOnSceneTouchListener;
import org.andengine.entity.scene.Scene;
import org.andengine.entity.scene.background.Background;
import org.andengine.entity.scene.menu.MenuScene;
import org.andengine.entity.scene.menu.MenuScene.IOnMenuItemClickListener;
import org.andengine.entity.scene.menu.item.IMenuItem;
import org.andengine.entity.shape.IAreaShape;
import org.andengine.entity.sprite.Sprite;
import org.andengine.extension.physics.box2d.PhysicsConnector;
import org.andengine.extension.physics.box2d.PhysicsFactory;
import org.andengine.extension.physics.box2d.PhysicsWorld;
import org.andengine.extension.physics.box2d.util.Vector2Pool;
import org.andengine.input.sensor.acceleration.AccelerationData;
import org.andengine.input.sensor.acceleration.IAccelerationListener;
import org.andengine.input.touch.TouchEvent;
import org.andengine.opengl.font.Font;
import org.andengine.opengl.font.FontFactory;
import org.andengine.opengl.texture.ITexture;
import org.andengine.opengl.texture.TextureOptions;
import org.andengine.opengl.texture.atlas.bitmap.BitmapTextureAtlas;
import org.andengine.opengl.texture.atlas.bitmap.BitmapTextureAtlasTextureRegionFactory;
import org.andengine.opengl.texture.bitmap.BitmapTexture;
import org.andengine.opengl.texture.region.ITextureRegion;
import org.andengine.opengl.texture.region.TextureRegionFactory;
import org.andengine.ui.activity.LayoutGameActivity;
import org.andengine.util.adt.io.in.IInputStreamOpener;
import org.andengine.util.color.Color;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.Surface;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef.BodyType;
import com.badlogic.gdx.physics.box2d.FixtureDef;

public class GameActivity extends LayoutGameActivity implements 
		IAccelerationListener, IOnSceneTouchListener, IOnMenuItemClickListener {
	private static final int CAMERA_WIDTH = 480, CAMERA_HEIGHT = 700;
	private ITextureRegion trbg;
	ITextureRegion trBarH, trBarV, trbGreen, trbRed, trbBlue, trsGreen, trsRed,
			trsBlue;
	ITextureRegion trbYellow, trbWhite;
	Camera camera;
	public Scene scene;
	List<Collect> collects = new ArrayList<Collect>();
	Item[][] items;
	Body b1;
	Sprite s1;
	GameLogic logic;
	private m6world.MyAdmob admob;
	private TextView tvScore;
    private TextView wordPrompt, wordFeedback;
    private final android.os.Handler feedbackHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable resetFeedback = () -> {
        if (wordFeedback == null) return;
        wordFeedback.animate().cancel();
        wordFeedback.setAlpha(1f);
        wordFeedback.setTranslationY(0f);
        wordFeedback.setTextColor(getColor(R.color.qw_muted));
        wordFeedback.setText(R.string.undo_hint);
    };
	ProgressBar pbar;

	@Override
	public EngineOptions onCreateEngineOptions() {
		camera = new Camera(0, 0, CAMERA_WIDTH, CAMERA_HEIGHT);

		return new EngineOptions(true, ScreenOrientation.PORTRAIT_FIXED,
				new RatioResolutionPolicy(CAMERA_WIDTH, CAMERA_HEIGHT), camera);

	}

	public int getDeviceDefaultOrientation() {
		WindowManager windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
		Configuration config = getResources().getConfiguration();
		int rotation = windowManager.getDefaultDisplay().getRotation();
		if (((rotation == Surface.ROTATION_0 || rotation == Surface.ROTATION_180) && config.orientation == Configuration.ORIENTATION_LANDSCAPE)
				|| ((rotation == Surface.ROTATION_90 || rotation == Surface.ROTATION_270) && config.orientation == Configuration.ORIENTATION_PORTRAIT))
			return Configuration.ORIENTATION_LANDSCAPE;
		else
			return Configuration.ORIENTATION_PORTRAIT;
	}

	MyStore store;
	boolean ischord;


	@Override
	protected void onCreate(Bundle pSavedInstanceState) {
		super.onCreate(pSavedInstanceState);
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::pause);
        }
		tvScore = (TextView) findViewById(R.id.tvScore);
        wordPrompt = findViewById(R.id.wordPrompt);
        wordFeedback = findViewById(R.id.wordFeedback);
		store = new MyStore(getApplicationContext());
		GameFactory.init(this);
		logic = new GameLogic(this);
		admob = new MyAdmob(this, (LinearLayout) findViewById(R.id.admob));
		mode = store.getMode();
		pbar = (ProgressBar) findViewById(R.id.progressBar);

	}

	@Override
	protected void onPause() {
		if (admob != null) admob.pause();
		super.onPause();
	}

	@Override
	protected synchronized void onResume() {
		super.onResume();
		if (admob != null) admob.resume();

		
	}

	public ITextureRegion getTextureRegion(final String filepath) {
		try {
			ITexture _itext = new BitmapTexture(this.getTextureManager(),
					new IInputStreamOpener() {
						@Override
						public InputStream open() throws IOException {
							return getAssets().open(filepath);
						}
					});
			_itext.load();
			return TextureRegionFactory.extractFromTexture(_itext);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	@Override
	public void onCreateResources(
			OnCreateResourcesCallback pOnCreateResourcesCallback)
			throws Exception {
		// BitmapTextureAtlasTextureRegionFactory.setAssetBasePath("gfx/");
		BitmapTextureAtlas bta = new BitmapTextureAtlas(getTextureManager(),
				1024, 128, TextureOptions.BILINEAR_PREMULTIPLYALPHA);
		Item.ittr = BitmapTextureAtlasTextureRegionFactory
				.createTiledFromSource(bta, new LetterTileSource(), 0, 0, 5, 1);
		this.mEngine.getTextureManager().loadTexture(bta);
		/* TextureRegions. */
		trBarH = getTextureRegion("gfx/woodh.png");
		trBarV = getTextureRegion("gfx/woodv.png");
		trbg = getTextureRegion("gfx/bg1.jpg");

		trbBlue = getTextureRegion("gfx/ballblue.png");
		trbRed = getTextureRegion("gfx/ballred.png");
		trbGreen = getTextureRegion("gfx/ballgreen.png");
		trbYellow = getTextureRegion("gfx/ballyellow.png");
		trbWhite = getTextureRegion("gfx/ballwhite.png");

		trsRed = getTextureRegion("gfx/squarered.png");
		trsBlue = getTextureRegion("gfx/squareblue.png");
		trsGreen = getTextureRegion("gfx/squaregreen.png");
		trsGreen = getTextureRegion("gfx/squaregreen.png");

		trbg = getTextureRegion("gfx/bg2.jpg");

		creatFont();
		pOnCreateResourcesCallback.onCreateResourcesFinished();
	}

	public float elapsed;
	public int max_moves = 50;

	Rectangle rect;
	Sprite swood;
	float swood_scale = 1;
	int mode;

	@Override
	public void onCreateScene(OnCreateSceneCallback pOnCreateSceneCallback)
			throws Exception {
		this.scene = new Scene();

		scene.setBackground(new Background(16f / 255f, 25f / 255f, 35f / 255f));
		this.scene.setOnSceneTouchListener(this);

		this.mPhysicsWorld = new PhysicsWorld(new Vector2(0,
				SensorManager.GRAVITY_EARTH), false);
		final IAreaShape ground = new Rectangle(0, CAMERA_HEIGHT - 2,
				CAMERA_WIDTH, 2, getVertexBufferObjectManager());
		ground.setColor(Color.BLACK);
		final IAreaShape roof = new Rectangle(0, 0, CAMERA_WIDTH, 2,
				getVertexBufferObjectManager());
		roof.setColor(Color.BLACK);
		final IAreaShape left = new Rectangle(0, 0, 2, CAMERA_HEIGHT,
				getVertexBufferObjectManager());
		left.setColor(Color.BLACK);
		final IAreaShape right = new Rectangle(CAMERA_WIDTH - 2, 0, 2,
				CAMERA_HEIGHT, getVertexBufferObjectManager());
		right.setColor(Color.BLACK);
		final FixtureDef wallFixtureDef = PhysicsFactory.createFixtureDef(0,
				0.5f, 0.5f);
		PhysicsFactory.createBoxBody(this.mPhysicsWorld, ground,
				BodyType.StaticBody, wallFixtureDef);

		PhysicsFactory.createBoxBody(this.mPhysicsWorld, roof,
				BodyType.StaticBody, wallFixtureDef);

		PhysicsFactory.createBoxBody(this.mPhysicsWorld, left,
				BodyType.StaticBody, wallFixtureDef);

		PhysicsFactory.createBoxBody(this.mPhysicsWorld, right,
				BodyType.StaticBody, wallFixtureDef);

		// Invisible physics boundary: ground.
		// Invisible physics boundary: roof.
		// Invisible physics boundary: left.
		// Invisible physics boundary: right.

		float tlength = 256, theight = 64;
		// <-- bar1
		swood = new Sprite(CAMERA_WIDTH / 2 - tlength / 2, CAMERA_HEIGHT - 50
				- theight, tlength, 20 + theight, trBarH,
				getVertexBufferObjectManager()) {
			@Override
			public boolean onAreaTouched(TouchEvent event,
					float pTouchAreaLocalX, float pTouchAreaLocalY) {
				switch (event.getAction()) {
				case TouchEvent.ACTION_DOWN:
					swood_scale = 1.25f;
					return false;
				}
				return true;
			}
		};
		s1 = swood;
		setText();
		setTextTouchToStart();
		Body body = PhysicsFactory.createBoxBody(this.mPhysicsWorld, swood,
				BodyType.KinematicBody, FIXTURE_DEF);
		b1 = body;

		// this.scene.attachChild(swood);
		// this.scene.registerTouchArea(swood);

		PhysicsConnector pc = new PhysicsConnector(swood, body, true, true);
		pc.setUpdatePosition(true);
		this.mPhysicsWorld.registerPhysicsConnector(pc);
		// -->
		rect = new Rectangle(swood.getX() + swood.getHeight(), swood.getY()
				- swood.getWidth(), tlength - 2 * swood.getHeight(), tlength,
				getVertexBufferObjectManager());
		rect.setColor(Color.TRANSPARENT);
		// scettachChild(rect);

		this.scene.registerUpdateHandler(this.mPhysicsWorld);
		final float dx = setWoodMove();

		this.scene.registerUpdateHandler(new IUpdateHandler() {
			float s = 1;
			int g = 0;
			boolean toggle;

			@Override
			public void onUpdate(float pSecondsElapsed) {
				try {
					if (logic.isPlaying()) {
						elapsed += pSecondsElapsed;
						if (elapsed >= 0.2) {
							int t = pbar.getProgress() - 1;
							if (t >= 0)
								pbar.setProgress(t);
							elapsed = 0;
						}
						if (pbar.getProgress() <= 0)
							logic.gameover = true;
					} else
						return;

					synchronized (collects) {
						if (collects.size() > 10) {
							Collect dead = collects.remove(0);
							collects.remove(dead);
							removeItem(dead);
						}
					}
					if (logic.gameover) {
						scene.setIgnoreUpdate(true);
						store.setScores(logic.score);

						if (ischord) {
							gameOver_Chord();
						} else {
							Intent it = new Intent(getApplicationContext(),
									GameOverActivity.class);
							it.putExtra("ischord", ischord);
							startActivity(it);
							finish();
						}
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}

			@Override
			public void reset() {
			}
		});
		mEngine.registerUpdateHandler(new IUpdateHandler() {

			@Override
			public void reset() {
				// TODO Auto-generated method stub

			}

			@Override
			public void onUpdate(float pSecondsElapsed) {
				// TODO Auto-generated method stub
				rect.setPosition(swood.getX() + swood.getHeight(), swood.getY()
						- swood.getWidth());
			}
		});

		pOnCreateSceneCallback.onCreateSceneFinished(scene);
	}

	private void gameOver_Chord() {
		new Thread(new Runnable() {

			@Override
			public void run() {
				try {
					Thread.sleep(200);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
		}).start();
	}

	public void setTimeLeft(double t) {
		timeLeft = t;
	}

	double timeLeft;

	public float setWoodMove() {
		final float dx = 2f;
		b1.setLinearVelocity(dx, 0);
		return dx;
	}

	@Override
	public void onPopulateScene(Scene scene,
			OnPopulateSceneCallback pOnPopulateSceneCallback) throws Exception {
		pOnPopulateSceneCallback.onPopulateSceneFinished();
		logic.initItems();
		if (!ischord)
			startGame(null);
	}

	void setText() {
		BitmapTextureAtlas tFontTexture = new BitmapTextureAtlas(
				getTextureManager(), 256, 256,
				TextureOptions.BILINEAR_PREMULTIPLYALPHA);
		Font tFont = new Font(getFontManager(), tFontTexture, Typeface.create(
				Typeface.DEFAULT, Typeface.BOLD), 50, true, Color.WHITE);

		getTextureManager().loadTexture(tFontTexture);
		getFontManager().loadFont(tFont);
	}

	void setTextTouchToStart() {
		try {
			// touch to start
			BitmapTextureAtlas tFontTexture2 = new BitmapTextureAtlas(
					getTextureManager(), 256, 256,
					TextureOptions.BILINEAR_PREMULTIPLYALPHA);
			Font tFont2 = new Font(getFontManager(), tFontTexture2,
					Typeface.create(Typeface.DEFAULT, Typeface.BOLD), 60, true,
					Color.WHITE);

			getTextureManager().loadTexture(tFontTexture2);
			getFontManager().loadFont(tFont2);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private Font mFont;

	private void creatFont() {
		// default example, is overwritten with the next code
		this.mFont = FontFactory.create(this.getFontManager(),
				this.getTextureManager(), 256, 256,
				Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD), 50);
		ITexture mFontTexture = new BitmapTextureAtlas(getTextureManager(),
				256, 256, TextureOptions.BILINEAR_PREMULTIPLYALPHA);

		this.mFont = FontFactory.createFromAsset(getFontManager(),
				mFontTexture, getAssets(), "font/AltamonteNF.ttf", 100f, true,
				getResources().getColor(R.color.cyan));
		this.mEngine.getTextureManager().loadTexture(mFontTexture);
		this.mFont.load();
	}

	protected static final int MENU_RESTART = 0;
	protected static final int MENU_RESUME = MENU_RESTART + 1;
	protected static final int MENU_EXIT = MENU_RESUME + 1;

	@Override
	public boolean onMenuItemClicked(final MenuScene pMenuScene,
			final IMenuItem pMenuItem, final float pMenuItemLocalX,
			final float pMenuItemLocalY) {
		switch (pMenuItem.getID()) {
		case MENU_RESTART:
			// resume();
			// restartGame(null);
		case MENU_RESUME:
			resume();
			return true;
		case MENU_EXIT:
			/* End Activity. */
			this.finish();
			// overridePendingTransition(R.anim.push_down_in,
			// R.anim.push_down_out);
			return true;
		default:
			return false;
		}
	}

	private void resume() {
		scene.setIgnoreUpdate(false);
	}

	@Override
	protected int getLayoutID() {
		return R.layout.activity_game;
	}

	@Override
	protected int getRenderSurfaceViewID() {
		return R.id.SurfaceViewId;
	}

	public void toast(String text) {
		Toast.makeText(getApplicationContext(), text, Toast.LENGTH_SHORT)
				.show();
	}

	@Override
	public boolean onSceneTouchEvent(final Scene pScene, final TouchEvent event) {
		switch (event.getAction()) {
		case TouchEvent.ACTION_DOWN:
		case TouchEvent.ACTION_MOVE:
			break;
		case TouchEvent.ACTION_UP:
			nextWord();
			break;
		}
		return true;
	}

	public void nextWord() {
		new Thread(new Runnable() {

			@Override
			public void run() {
				try {
					Thread.sleep(50);
				} catch (Exception e) {
					// TODO: handle exception
				}
				mEngine.runOnUpdateThread(new Runnable() {
					@Override
					public void run() {
						if (logic.nextWord()) {
							setScore(++logic.score);
						}
					}
				});
			}
		}).start();
	}

	@Override
	public void onAccelerationChanged(AccelerationData ad) {
		final Vector2 gravity = Vector2Pool.obtain(ad.getX() * 10, 20);
		this.mPhysicsWorld.setGravity(gravity);
		Vector2Pool.recycle(gravity);
	}

	boolean isInit = true;

	@Override
	public void onResumeGame() {
		super.onResumeGame();
		this.enableAccelerationSensor(this);
		
	}

	@Override
	public void onPauseGame() {
		super.onPauseGame();
		this.disableAccelerationSensor();
	}

	private static final FixtureDef FIXTURE_DEF = PhysicsFactory
			.createFixtureDef(1, 0.36f, 0.5f);
	public PhysicsWorld mPhysicsWorld;
	public static float w = 44f, h = 44f;

	public void addCollect(int value, final float pX, final float pY) {
		Collect it = null;
		if (value == 0) {
			it = new Collect(this, Collect.TCIRCLE, pX, pY, w, h, trbRed);
		} else if (value == 1) {
			it = new Collect(this, Collect.TCIRCLE, pX, pY, w, h, trbGreen);
		} else if (value == 2) {
			it = new Collect(this, Collect.TCIRCLE, pX, pY, w, h, trbBlue);
		} else if (value == 3) {
			it = new Collect(this, Collect.TCIRCLE, pX, pY, w, h, trbYellow);
		} else if (value == 4) {
			it = new Collect(this, Collect.TCIRCLE, pX, pY, w, h, trbWhite);
		}
		if (it != null) {
			scene.attachChild(it);
			synchronized (collects) {
				collects.add(it);
			}
		}
	}

	public void setScore(final double score) {
		tvScore.post(new Runnable() {

			@Override
			public void run() {
                tvScore.animate().cancel();
                tvScore.setScaleX(1.12f);
                tvScore.setScaleY(1.12f);
                tvScore.animate().scaleX(1f).scaleY(1f).setDuration(180).start();
				tvScore.setText(String.format("%s", (int) score));
			}
		});
	}

	public void showWordPrompt(int length) {
        runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) wordPrompt.setText(getString(R.string.word_length_prompt, length));
        });
    }

    public void showWordSuccess(String word) {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            feedbackHandler.removeCallbacks(resetFeedback);
            wordFeedback.animate().cancel();
            wordFeedback.setTextColor(getColor(R.color.qw_accent));
            wordFeedback.setText(getString(R.string.word_success, word));
            wordFeedback.setAlpha(0f);
            wordFeedback.setTranslationY(12 * getResources().getDisplayMetrics().density);
            wordFeedback.animate().alpha(1f).translationY(0f).setDuration(220).start();
            feedbackHandler.postDelayed(resetFeedback, 2000);
        });
    }

    public void showWordRetry() {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            feedbackHandler.removeCallbacks(resetFeedback);
            wordFeedback.animate().cancel();
            wordFeedback.setAlpha(1f);
            wordFeedback.setTranslationY(0f);
            wordFeedback.setTextColor(getColor(R.color.qw_muted));
            wordFeedback.setText(R.string.word_retry);
        });
    }

    public void clearWordFeedback() {
        runOnUiThread(() -> {
            feedbackHandler.removeCallbacks(resetFeedback);
            resetFeedback.run();
        });
    }

	public void startGame(View v) {
		logic.startGame();
		pbar.setProgress(pbar.getMax());
		store.setScores(logic.score = 0);
		setScore(logic.score);
		if (scene != null)
			scene.setIgnoreUpdate(false);

		/*if (ischord && chord != null) {
			logic.setWord();
			findViewById(R.id.llgame_placeholder).startAnimation(
					AnimationUtils.loadAnimation(this, R.anim.show_game));
			chord.sendStartGame();
			chord.hideChordViewAnimate();
			sendScoreChrod();
		}*/
		findViewById(R.id.llgame_placeholder).setVisibility(View.VISIBLE);
	}

	public void removeItem(final Collect item) {
		if (item != null)
			mEngine.runOnUpdateThread(new Runnable() {
				@Override
				public void run() {
					try {
						mPhysicsWorld
								.unregisterPhysicsConnector(item.physicsConnector);
						item.body.setActive(false);
						mPhysicsWorld.destroyBody(item.body);
						scene.detachChild(item);
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			});
	}

	@Override
	public void onAccelerationAccuracyChanged(AccelerationData pAccelerationData) {
	}

	public void showMenu(View v) {
		pause();
	}

	Object lock_dialogItent = new Object();
	Intent dialogIntent;

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (keyCode == KeyEvent.KEYCODE_MENU) {
			synchronized (lock_dialogItent) {
				pause();
			}
			return true;
		}
		// let the system handle all other key events
		return super.onKeyDown(keyCode, event);
	}

	// API 33+ uses the registered OnBackInvokedCallback; retain this for API 24-32.
    @android.annotation.SuppressLint("GestureBackNavigation")
	@Override
	public void onBackPressed() {
		synchronized (lock_dialogItent) {
			pause();
		}
	}

	private void pause() {
		if (dialogIntent == null) {
			dialogIntent = new Intent(this, PauseActivity.class);
			startActivityForResult(dialogIntent, OK_PAUSE_ACTIVITY);
		}
	}

	public static final int OK_PAUSE_ACTIVITY = 10, GAMEOVER_ACTIVITY = 20;

	@Override
	protected void onActivityResult(int requestCode, int resultCode,
			Intent intent) {
		super.onActivityResult(requestCode, resultCode, intent);
		if (resultCode == Activity.RESULT_OK) {
			switch (requestCode) {
			case OK_PAUSE_ACTIVITY:
				int t = intent.getExtras().getInt("result");
				switch (t) {
				case 0: // restart
					break;
				case 1:// resume
					break;
				case 2: // exit
					finish();
					break;
				}
				break;
			case GAMEOVER_ACTIVITY:
				t = intent.getExtras().getInt("result");
				switch (t) {
				case 0: // restart
					// /startGame();
					break;
				case 1: // exit
					finish();
					break;
				}
				break;
			}

		} // Dismissing the pause dialog with Back simply resumes the game.
		synchronized (lock_dialogItent) {
			dialogIntent = null;
		}
	}

	@Override
	protected void onDestroy() {
        feedbackHandler.removeCallbacksAndMessages(null);
        if (wordFeedback != null) wordFeedback.animate().cancel();
        if (admob != null) admob.destroy();
		super.onDestroy();
	}

	@Override
	public void finish() {
		super.finish();
	}


}