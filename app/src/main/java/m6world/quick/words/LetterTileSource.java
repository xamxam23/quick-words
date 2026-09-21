package m6world.quick.words;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import org.andengine.opengl.texture.atlas.bitmap.source.EmptyBitmapTextureAtlasSource;

/** Code-drawn tiles stay crisp and share one small texture atlas. */
final class LetterTileSource extends EmptyBitmapTextureAtlasSource {
    static final int UNSELECTED_TILE = 2;
    private static final int TILE_SIZE = 128;
    // Keep red/green at indices 0/1: GameLogic uses them for prefix feedback.
    private static final int[] COLORS = {0xFFAD4A59, 0xFF26755E, 0xFF345D82, 0xFF66538C, 0xFF386F7B};

    LetterTileSource() { super(TILE_SIZE * COLORS.length, TILE_SIZE); }

    @Override public LetterTileSource deepCopy() { return new LetterTileSource(); }

    @Override public Bitmap onLoadBitmap(Bitmap.Config config) {
        Bitmap bitmap = Bitmap.createBitmap(TILE_SIZE * COLORS.length, TILE_SIZE, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int i = 0; i < COLORS.length; i++) {
            paint.setColor(COLORS[i]);
            canvas.drawRoundRect(new RectF(i * TILE_SIZE + 7, 7, (i + 1) * TILE_SIZE - 7, TILE_SIZE - 7),
                    24, 24, paint);
        }
        return bitmap;
    }
}
