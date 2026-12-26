package dev.couchcraft.input;

import dev.couchcraft.CouchConfig;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;

/** Local play keeps analog speed. Online movement follows the same direction keys as vanilla. */
public final class CouchInput extends KeyboardInput {
	private static final float DIGITAL_THRESHOLD = 0.3F;

	public CouchInput(final Options options) {
		super(options);
	}

	@Override
	public void tick() {
		super.tick();
		PlayerContext context = Couch.current();
		if (context == null || context.pad == null || Minecraft.getInstance().gui.screen() != null) {
			return;
		}

		float[] stick = PadMath.radial(context.pad.leftX(), context.pad.leftY(), CouchConfig.get().stickDeadzone);
		float left = -stick[0];
		float forward = -stick[1];
		if (left == 0.0F && forward == 0.0F) {
			return;
		}

		var client = Minecraft.getInstance();
		var server = client.getCurrentServer();
		applyStick(left, forward, !client.hasSingleplayerServer() && server != null && !server.isLan());
	}

	void applyStick(float left, float forward, boolean online) {
		Input keys = this.keyPresses;
		this.keyPresses = new Input(
			keys.forward() || forward > DIGITAL_THRESHOLD,
			keys.backward() || forward < -DIGITAL_THRESHOLD,
			keys.left() || left > DIGITAL_THRESHOLD,
			keys.right() || left < -DIGITAL_THRESHOLD,
			keys.jump(),
			keys.shift(),
			keys.sprint()
		);
		if (online) {
			Input input = this.keyPresses;
			this.moveVector = new Vec2(Boolean.compare(input.left(), input.right()),
				Boolean.compare(input.forward(), input.backward())).normalized();
		} else {
			this.moveVector = new Vec2(left, forward);
		}
	}
}
