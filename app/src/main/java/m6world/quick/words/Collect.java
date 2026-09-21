package m6world.quick.words;

import java.util.Random;

import org.andengine.entity.sprite.Sprite;
import org.andengine.extension.physics.box2d.PhysicsConnector;
import org.andengine.extension.physics.box2d.PhysicsFactory;
import org.andengine.opengl.texture.region.ITextureRegion;

import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef.BodyType;
import com.badlogic.gdx.physics.box2d.FixtureDef;

public class Collect extends Sprite {
	private static final FixtureDef FIXTURE_DEF = PhysicsFactory
			.createFixtureDef(1, 0.4f, 0.5f);

	GameActivity game;

	public Body body;
	public PhysicsConnector physicsConnector;
	public static final int TCIRCLE = 0, TSQUAREE = 1;

	public Collect(GameActivity game, int type, float pX, float pY, float pWidth,
			float pHeight, ITextureRegion pTextureRegion) {
		super(pX, pY, pWidth, pHeight, pTextureRegion,
				game.getVertexBufferObjectManager());
		this.game = game;
		if (type == TCIRCLE)
			body = PhysicsFactory.createCircleBody(game.mPhysicsWorld, this,
					BodyType.DynamicBody, FIXTURE_DEF);
		else
			body = PhysicsFactory.createBoxBody(game.mPhysicsWorld, this,
					BodyType.DynamicBody, FIXTURE_DEF);
		if (body != null) {
			
			//body.setLinearVelocity(rand.nextBoolean()?rand.nextInt(10)+10:-rand.nextInt(10)-10, 5);
			body.setLinearVelocity(0, 10);
			body.setBullet(true);
			
			game.mPhysicsWorld.registerPhysicsConnector(new PhysicsConnector(
					this, body, true, true));
		}
		hw = getWidth() / 2;
		hh = getHeight() / 2;
	}
	static Random rand  = new Random();
	float hw, hh;

	public float getXC() {
		return getX() + hw;
	}

	public float getYC() {
		return getY() + hh;
	}
	float pv;
	public boolean isMoving() {
		float v = Math.abs(body.getLinearVelocity().y)+Math.abs(body.getLinearVelocity().x);
		boolean b = Math.abs(pv-v)>1;
		pv = v;
		return b;
	}
	public boolean isDead;
	public boolean isInside;
}
