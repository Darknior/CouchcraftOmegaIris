package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.couchcraft.context.ViewWork;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.executor.ChunkJobQueue", remap = false)
public abstract class SodiumQueueMixin {
	@Unique private final AtomicInteger couchcraft$next = new AtomicInteger();
	@Unique private final ThreadLocal<Integer> couchcraft$index = ThreadLocal.withInitial(couchcraft$next::getAndIncrement);
	@Unique private volatile boolean couchcraft$stopping;

	@Unique private volatile ViewWork couchcraft$lane = ViewWork.current();

	@Inject(method = "add", at = @At("HEAD"))
	private void couchcraft$submit(CallbackInfo ci) {
		ViewWork current = ViewWork.current();
		if (current != couchcraft$lane) couchcraft$lane = current;
		current.submitted();
	}

	// Park spare workers without destroying the renderer, dropping jobs or holding a queue permit.
	@WrapOperation(method = "waitForNextJob", at = @At(value = "INVOKE", target = "Ljava/util/concurrent/Semaphore;acquire()V"))
	private void couchcraft$awaitWork(Semaphore jobs, Operation<Void> acquire) throws InterruptedException {
		int index = couchcraft$index.get();
		while (true) {
			if (index >= couchcraft$lane.limit()) {
				synchronized (ViewWork.class) {
					while (!couchcraft$stopping && index >= couchcraft$lane.limit()) ViewWork.class.wait();
				}
			}
			acquire.call(jobs);
			if (couchcraft$stopping || index < couchcraft$lane.limit()) return;
			// A player joined while this worker was already asleep inside acquire().
			jobs.release();
		}
	}

	@Inject(method = "shutdown", at = @At("HEAD"))
	private void couchcraft$wakeAll(CallbackInfoReturnable<?> ci) {
		synchronized (ViewWork.class) {
			couchcraft$stopping = true;
			ViewWork.class.notifyAll();
		}
	}
}
