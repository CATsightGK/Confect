package io.github.catsightgk.confect.item;

import io.github.catsightgk.confect.registry.CCBlocks;
import io.github.catsightgk.confect.registry.CCItems;
import java.util.EnumMap;
import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.util.Lazy;

public enum CCArmorMaterials implements ArmorMaterial {
    HONEY(
            "honey",
            durability(12, 16, 15, 11),
            defense(2, 5, 6, 2),
            18,
            () -> Ingredient.of(CCItems.HONEY_SHARD.get())),
    LICORICE(
            "licorice",
            durability(15, 18, 16, 13),
            defense(2, 5, 6, 2),
            12,
            () -> Ingredient.of(CCBlocks.LICORICE_BLOCK.get())),
    PEZ(
            "pez",
            durability(18, 22, 20, 16),
            defense(3, 6, 8, 3),
            14,
            () -> Ingredient.of(CCBlocks.PEZ_BLOCK.get())),
    JELLY(
            "jelly",
            durability(11, 16, 15, 13),
            defense(2, 0, 0, 3),
            20,
            () -> Ingredient.of(CCBlocks.JELLY_ORE.get())),
    MASK("mask", durability(11, 16, 15, 13), defense(0, 0, 0, 1), 20, () -> Ingredient.EMPTY);

    private final String name;
    private final EnumMap<Type, Integer> durability;
    private final EnumMap<Type, Integer> defense;
    private final int enchantmentValue;
    private final Lazy<Ingredient> repairIngredient;

    private CCArmorMaterials(
            String name,
            EnumMap<Type, Integer> durability,
            EnumMap<Type, Integer> defense,
            int enchantmentValue,
            Supplier<Ingredient> repairIngredient) {
        this.name = name;
        this.durability = durability;
        this.defense = defense;
        this.enchantmentValue = enchantmentValue;
        this.repairIngredient = Lazy.of(repairIngredient);
    }

    @Override
    public int getDurabilityForType(Type type) {
        return this.durability.get(type);
    }

    @Override
    public int getDefenseForType(Type type) {
        return this.defense.get(type);
    }

    @Override
    public int getEnchantmentValue() {
        return this.enchantmentValue;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_GENERIC;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return this.repairIngredient.get();
    }

    @Override
    public String getName() {
        return "confect:" + this.name;
    }

    @Override
    public float getToughness() {
        return this == PEZ ? 1.0F : 0.0F;
    }

    @Override
    public float getKnockbackResistance() {
        return 0.0F;
    }

    private static EnumMap<Type, Integer> durability(
            int boots, int leggings, int chestplate, int helmet) {
        EnumMap<Type, Integer> values = new EnumMap<>(Type.class);
        values.put(Type.BOOTS, boots * 13);
        values.put(Type.LEGGINGS, leggings * 13);
        values.put(Type.CHESTPLATE, chestplate * 13);
        values.put(Type.HELMET, helmet * 13);
        return values;
    }

    private static EnumMap<Type, Integer> defense(
            int boots, int leggings, int chestplate, int helmet) {
        EnumMap<Type, Integer> values = new EnumMap<>(Type.class);
        values.put(Type.BOOTS, boots);
        values.put(Type.LEGGINGS, leggings);
        values.put(Type.CHESTPLATE, chestplate);
        values.put(Type.HELMET, helmet);
        return values;
    }
}
