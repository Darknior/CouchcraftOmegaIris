package dev.couchcraft.profile;

import java.util.UUID;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import org.jspecify.annotations.Nullable;

/**
 * A couch guest's identity. The {@link #id} is fixed for the life of the profile, and it is what the world saves the
 * player's inventory, XP, advancements and spawn under, so renaming a profile keeps all of that.
 */
public final class Profile {
	final UUID id;
	String name;
	/** The controller this profile last played with, used to pre-select it when that controller joins again. */
	@Nullable String lastDevice;
	long lastPlayed;
	@Nullable Integer fov;
	private @Nullable OptionInstance<Integer> fieldOfView;

	/** The slider and the camera share one option bound to this profile, never to a slot. */
	public OptionInstance<Integer> fieldOfView(OptionInstance<Integer> host) {
		if (fieldOfView == null) {
			int initial = fov == null ? host.get() : fov;
			fieldOfView = new OptionInstance<Integer>("options.fov", OptionInstance.noTooltip(),
				Options::genericValueLabel, host.values(), host.codec(), initial,
				value -> Profiles.updateFov(this, value));
		}
		return fieldOfView;
	}

	Profile(final UUID id, final String name) {
		this.id = id;
		this.name = name;
	}

	public UUID id() {
		return this.id;
	}

	public String name() {
		return this.name;
	}

	public @Nullable String lastDevice() {
		return this.lastDevice;
	}

	public long lastPlayed() {
		return this.lastPlayed;
	}
}
