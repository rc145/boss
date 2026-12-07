package com.example.bossbeetle;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.npc.Villager;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

/**
 * Puts one Boss in every village (any biome). Every 5 seconds, for each player that is near
 * villagers: if those villagers are inside a village structure and there is no Boss within 120
 * blocks, a Boss spawns next to a villager.
 */
public class VillageSpawner {
    @SubscribeEvent
    public void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        if (level.getGameTime() % 100 != 0) return;

        for (ServerPlayer player : level.players()) {
            List<Villager> villagers = level.getEntitiesOfClass(Villager.class, player.getBoundingBox().inflate(48));
            for (Villager v : villagers) {
                if (!level.structureManager().getStructureWithPieceAt(v.blockPosition(), StructureTags.VILLAGE).isValid()) continue;
                if (!level.getEntitiesOfClass(BossEntity.class, v.getBoundingBox().inflate(120)).isEmpty()) break;
                BossEntity boss = BossBeetleMod.BOSS.get().create(level);
                if (boss == null) break;
                boss.moveTo(v.getX() + 1.0, v.getY(), v.getZ() + 1.0, level.random.nextFloat() * 360f, 0f);
                boss.setPersistenceRequired();
                level.addFreshEntity(boss);
                break;
            }
        }
    }
}
