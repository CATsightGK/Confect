package io.github.catsightgk.confect.registry;

import com.google.gson.JsonObject;
import io.github.catsightgk.confect.Confect;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class CCCriteriaTriggers {
    public static final CCCriteriaTriggers.CandyTrigger EAT_BLOCK = register("eat_block");
    public static final CCCriteriaTriggers.CandyTrigger HEAL_CANDY_WOLF =
            register("heal_candy_wolf");
    public static final CCCriteriaTriggers.CandyTrigger STALL_CANDY_CREEPER =
            register("stall_candy_creeper");
    public static final CCCriteriaTriggers.CandyTrigger TAME_CANDY_WOLF =
            register("tame_candy_wolf");
    public static final CCCriteriaTriggers.CandyTrigger THROW_FORK = register("throw_fork");

    private CCCriteriaTriggers() {}

    public static void register() {}

    private static CCCriteriaTriggers.CandyTrigger register(String name) {
        return CriteriaTriggers.register(
                new CCCriteriaTriggers.CandyTrigger(
                        ResourceLocation.fromNamespaceAndPath(Confect.MODID, name)));
    }

    public static class CandyTrigger
            extends SimpleCriterionTrigger<CCCriteriaTriggers.CandyTrigger.Instance> {
        private final ResourceLocation id;

        CandyTrigger(ResourceLocation id) {
            this.id = id;
        }

        @Override
        public ResourceLocation getId() {
            return this.id;
        }

        protected CCCriteriaTriggers.CandyTrigger.Instance createInstance(
                JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
            return new CCCriteriaTriggers.CandyTrigger.Instance(this.id, player);
        }

        public void trigger(ServerPlayer player) {
            this.trigger(player, instance -> true);
        }

        public static class Instance extends AbstractCriterionTriggerInstance {
            Instance(ResourceLocation id, ContextAwarePredicate player) {
                super(id, player);
            }
        }
    }
}
