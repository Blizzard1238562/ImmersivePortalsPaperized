package org.envel.immersiveportalspaperized.bukkit.chunk.chunkloading;

import jakarta.inject.Singleton;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Chunk;
import org.envel.immersiveportalspaperized.bukkit.chunk.chunkpos.ChunkPosition;
import org.envel.immersiveportalspaperized.bukkit.util.SchedulerUtil;
import org.jetbrains.annotations.NotNull;

/**
 * ModernChunkLoader.
 */
@Singleton
public class ModernChunkLoader implements IChunkLoader {
   private final Set<ChunkPosition> loadedChunks = ConcurrentHashMap.newKeySet();

   @Override
   public void setForceLoaded(Chunk chunk) {
      // loadedChunks is updated synchronously (not inside the deferred task below) so that a
      // setNotForceLoaded() call for the same chunk in the same tick sees it as already loaded -
      // otherwise the two tasks could run out of order relative to this bookkeeping and leave the
      // chunk permanently force-loaded with no task left to undo it.
      this.loadedChunks.add(new ChunkPosition(chunk));
      SchedulerUtil.runTask(() -> chunk.setForceLoaded(true));
   }

   @Override
   public void setForceLoaded(ChunkPosition chunk) {
      this.loadedChunks.add(chunk);
      SchedulerUtil.runTask(() -> chunk.getWorld().setChunkForceLoaded(chunk.x, chunk.z, true));
   }

   @Override
   public void setNotForceLoaded(@NotNull ChunkPosition chunk) {
      if (this.loadedChunks.remove(chunk)) {
         SchedulerUtil.runTask(() -> chunk.getWorld().setChunkForceLoaded(chunk.x, chunk.z, false));
      }
   }

   @Override
   public boolean isForceLoaded(@NotNull ChunkPosition chunk) {
      return this.loadedChunks.contains(chunk);
   }
}


