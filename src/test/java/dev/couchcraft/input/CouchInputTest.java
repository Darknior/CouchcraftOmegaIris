package dev.couchcraft.input;

import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;

public final class CouchInputTest {
	public static void main(String[] args) {
		var controller = new CouchInput(null);
		for (int x = -10; x <= 10; x++) {
			for (int y = -10; y <= 10; y++) {
				controller.keyPresses = Input.EMPTY;
				controller.applyStick(x / 10f, y / 10f, true);
				var expected = new Vec2(Math.abs(x) > 3 ? Integer.signum(x) : 0,
					Math.abs(y) > 3 ? Integer.signum(y) : 0).normalized();
				if (!controller.getMoveVector().equals(expected)) throw new AssertionError(x + "," + y);
			}
		}
		controller.keyPresses = new Input(false, true, false, false, true, true, true);
		controller.applyStick(.1f, .9f, true);
		var keys = controller.keyPresses;
		if (!controller.getMoveVector().equals(Vec2.ZERO) || !keys.jump() || !keys.shift() || !keys.sprint())
			throw new AssertionError("Mixed keyboard and controller input");
		controller.keyPresses = Input.EMPTY;
		controller.applyStick(.15f, .72f, false);
		if (!controller.getMoveVector().equals(new Vec2(.15f, .72f))) throw new AssertionError("Local analog input");
	}
}
