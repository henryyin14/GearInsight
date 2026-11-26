package com.henry.gearinsight.calc;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.ArrayList;
import java.util.List;

/**
 * Extracts Minecraft 1.21.1 attribute modifiers and enchantments from {@link ItemStack}s
 * into dependency-free {@link CombatMath} input records.
 */
public final class GearExtractor {

    public static final double DEFAULT_PLAYER_ATTACK_DAMAGE = 1.0;
    public static final double DEFAULT_PLAYER_ATTACK_SPEED = 4.0;
    public static final double DEFAULT_REFERENCE_INCOMING_DAMAGE = 10.0;
    public static final double DEFAULT_PLAYER_MAX_HEALTH = 20.0;

    public static final EquipmentSlot[] PLAYER_ARMOR_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };

    /**
     * High-level classification of an item stack for GearInsight display.
     */
    public enum GearKind {
        WEAPON,
        ARMOR,
        NONE
    }

    /**
     * Extracted stats for a single armor piece plus its situational protection level.
     *
     * @param armor                 Armor points contributed by this piece.
     * @param toughness             Armor toughness contributed by this piece.
     * @param protectionLevel       General Protection enchantment level.
     * @param specializedProtLevel  Combined Fire/Blast/Projectile Protection level (situational).
     */
    public record ArmorPieceStats(
            double armor,
            double toughness,
            int protectionLevel,
            int specializedProtLevel
    ) {
    }

    private record AttributeEval(double value, boolean hasModifier) {
    }

    private GearExtractor() {
    }

    /**
     * Classifies an {@link ItemStack} as armor, weapon, or non-combat item.
     *
     * @param stack  The item stack to classify.
     * @param player Optional player context for base attribute values.
     * @return The detected {@link GearKind}.
     */
    public static GearKind classify(ItemStack stack, Player player) {
        if (stack == null || stack.isEmpty()) {
            return GearKind.NONE;
        }
        if (isArmor(stack)) {
            return GearKind.ARMOR;
        }
        if (isWeapon(stack, player)) {
            return GearKind.WEAPON;
        }
        return GearKind.NONE;
    }

    /**
     * Evaluates a single attribute on an {@link ItemStack} for the given {@link EquipmentSlot},
     * following vanilla {@link AttributeModifier.Operation} order.
     *
     * @param stack           Item stack to inspect.
     * @param slot            Equipment slot to query.
     * @param targetAttribute Target attribute holder.
     * @param baseValue       Base value before item modifiers.
     * @return Resulting effective attribute value.
     */
    public static double computeAttributeValue(
            ItemStack stack,
            EquipmentSlot slot,
            Holder<Attribute> targetAttribute,
            double baseValue
    ) {
        return evaluateAttribute(stack, slot, targetAttribute, baseValue).value();
    }

    private static AttributeEval evaluateAttribute(
            ItemStack stack,
            EquipmentSlot slot,
            Holder<Attribute> targetAttribute,
            double baseValue
    ) {
        double[] addValue = {0.0};
        double[] addMultipliedBase = {0.0};
        List<Double> addMultipliedTotal = new ArrayList<>();
        boolean[] hasModifier = {false};

        stack.forEachModifier(slot, (attribute, modifier) -> {
            if (!attribute.equals(targetAttribute) || !Double.isFinite(modifier.amount())) {
                return;
            }
            hasModifier[0] = true;
            switch (modifier.operation()) {
                case ADD_VALUE -> addValue[0] += modifier.amount();
                case ADD_MULTIPLIED_BASE -> addMultipliedBase[0] += modifier.amount();
                case ADD_MULTIPLIED_TOTAL -> addMultipliedTotal.add(modifier.amount());
            }
        });

        double val = baseValue + addValue[0];
        double result = val + val * addMultipliedBase[0];
        for (double mult : addMultipliedTotal) {
            result *= (1.0 + mult);
        }
        return new AttributeEval(Double.isFinite(result) ? result : baseValue, hasModifier[0]);
    }

    /**
     * Reads the level of a specific enchantment on an {@link ItemStack}.
     *
     * @param stack Item stack to inspect.
     * @param key   Enchantment registry key.
     * @return Enchantment level, or {@code 0} if absent.
     */
    public static int getEnchantmentLevel(ItemStack stack, ResourceKey<Enchantment> key) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        ItemEnchantments enchantments = stack.getEnchantments();
        if (enchantments == null || enchantments.isEmpty()) {
            return 0;
        }
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
            if (entry.getKey().is(key)) {
                return entry.getIntValue();
            }
        }
        return 0;
    }

    /**
     * Returns the humanoid armor slot for an item if it can be worn in one of the four player armor slots.
     *
     * @param stack Item stack to inspect.
     * @return The humanoid armor {@link EquipmentSlot}, or {@code null} if not player armor.
     */
    public static EquipmentSlot getPlayerArmorSlot(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        Equipable equipable = Equipable.get(stack);
        if (equipable == null) {
            return null;
        }
        EquipmentSlot slot = equipable.getEquipmentSlot();
        return slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR ? slot : null;
    }

    /**
     * Extracts defense attributes and protection enchantments for a single armor piece.
     *
     * @param stack Armor item stack.
     * @param slot  Target humanoid armor slot.
     * @return Extracted {@link ArmorPieceStats}.
     */
    public static ArmorPieceStats extractSingleArmorPiece(ItemStack stack, EquipmentSlot slot) {
        double armor = Math.max(0.0, computeAttributeValue(stack, slot, Attributes.ARMOR, 0.0));
        double toughness = Math.max(0.0, computeAttributeValue(stack, slot, Attributes.ARMOR_TOUGHNESS, 0.0));
        int protection = getEnchantmentLevel(stack, Enchantments.PROTECTION);
        int specializedProt = getEnchantmentLevel(stack, Enchantments.FIRE_PROTECTION)
                + getEnchantmentLevel(stack, Enchantments.BLAST_PROTECTION)
                + getEnchantmentLevel(stack, Enchantments.PROJECTILE_PROTECTION);
        return new ArmorPieceStats(armor, toughness, protection, specializedProt);
    }

    /**
     * Determines whether the given stack is a combat-relevant player armor piece.
     * Excludes non-protective equipables such as carved pumpkins, mob heads, and elytra.
     *
     * @param stack Item stack to inspect.
     * @return {@code true} if treated as armor.
     */
    public static boolean isArmor(ItemStack stack) {
        EquipmentSlot slot = getPlayerArmorSlot(stack);
        if (slot == null) {
            return false;
        }
        if (stack.getItem() instanceof ArmorItem) {
            return true;
        }
        ArmorPieceStats piece = extractSingleArmorPiece(stack, slot);
        return piece.armor() > 0.0
                || piece.toughness() > 0.0
                || piece.protectionLevel() > 0
                || piece.specializedProtLevel() > 0;
    }

    /**
     * Aggregates the player's 4-piece armor stats, optionally substituting a candidate piece
     * into {@code swapSlot} for nonlinear EHP / armor-toughness comparison.
     *
     * <p>General Protection is aggregated into {@link CombatMath.ArmorStats#protectionLevel()}, while
     * {@code specializedProtLevel} is kept at {@code 0} so situational protections do not inflate
     * general melee EHP.
     *
     * @param player    Player whose equipped armor forms the baseline.
     * @param swapSlot  Optional slot to replace with {@code swapStack}.
     * @param swapStack Optional candidate armor stack for {@code swapSlot}.
     * @return Combined {@link CombatMath.ArmorStats} across head, chest, legs, and feet.
     */
    public static CombatMath.ArmorStats extractFullArmorSet(
            Player player,
            EquipmentSlot swapSlot,
            ItemStack swapStack
    ) {
        double totalArmor = 0.0;
        double totalToughness = 0.0;
        int totalProtection = 0;

        for (EquipmentSlot slot : PLAYER_ARMOR_SLOTS) {
            ItemStack pieceStack = (slot == swapSlot && swapStack != null)
                    ? swapStack
                    : player.getItemBySlot(slot);
            if (pieceStack == null || pieceStack.isEmpty()) {
                continue;
            }
            ArmorPieceStats piece = extractSingleArmorPiece(pieceStack, slot);
            totalArmor += piece.armor();
            totalToughness += piece.toughness();
            totalProtection += piece.protectionLevel();
        }

        return new CombatMath.ArmorStats(totalArmor, totalToughness, totalProtection, 0);
    }

    /**
     * Extracts effective main-hand weapon damage, attack speed, and melee enchantments.
     *
     * @param stack  Weapon item stack.
     * @param player Optional player context for base attack damage and speed.
     * @return {@link CombatMath.WeaponStats} ready for {@link CombatMath}.
     */
    public static CombatMath.WeaponStats extractWeaponStats(ItemStack stack, Player player) {
        double baseDamage = safeBaseAttribute(player, Attributes.ATTACK_DAMAGE, DEFAULT_PLAYER_ATTACK_DAMAGE);
        double baseSpeed = safeBaseAttribute(player, Attributes.ATTACK_SPEED, DEFAULT_PLAYER_ATTACK_SPEED);

        double effectiveDamage = Math.max(0.0, computeAttributeValue(stack, EquipmentSlot.MAINHAND, Attributes.ATTACK_DAMAGE, baseDamage));
        double effectiveSpeed = Math.max(0.0, computeAttributeValue(stack, EquipmentSlot.MAINHAND, Attributes.ATTACK_SPEED, baseSpeed));

        int sharpness = getEnchantmentLevel(stack, Enchantments.SHARPNESS);
        int smite = getEnchantmentLevel(stack, Enchantments.SMITE);
        int bane = getEnchantmentLevel(stack, Enchantments.BANE_OF_ARTHROPODS);
        int fireAspect = getEnchantmentLevel(stack, Enchantments.FIRE_ASPECT);
        int impaling = getEnchantmentLevel(stack, Enchantments.IMPALING);

        return new CombatMath.WeaponStats(effectiveDamage, effectiveSpeed, sharpness, smite, bane, fireAspect, impaling);
    }

    /**
     * Determines whether an item stack acts as a melee weapon (either increases main-hand attack
     * damage above the player's base damage or carries melee damage enchantments).
     *
     * @param stack  Item stack to inspect.
     * @param player Optional player context for base attack damage.
     * @return {@code true} if treated as a melee weapon.
     */
    public static boolean isWeapon(ItemStack stack, Player player) {
        if (stack == null || stack.isEmpty() || isArmor(stack)) {
            return false;
        }
        double baseDamage = safeBaseAttribute(player, Attributes.ATTACK_DAMAGE, DEFAULT_PLAYER_ATTACK_DAMAGE);

        AttributeEval evalDamage = evaluateAttribute(stack, EquipmentSlot.MAINHAND, Attributes.ATTACK_DAMAGE, baseDamage);
        if (evalDamage.hasModifier() && evalDamage.value() > baseDamage) {
            return true;
        }

        return getEnchantmentLevel(stack, Enchantments.SHARPNESS) > 0
                || getEnchantmentLevel(stack, Enchantments.SMITE) > 0
                || getEnchantmentLevel(stack, Enchantments.BANE_OF_ARTHROPODS) > 0
                || getEnchantmentLevel(stack, Enchantments.IMPALING) > 0;
    }

    private static double safeBaseAttribute(Player player, Holder<Attribute> attr, double fallback) {
        if (player == null || player.getAttributes() == null || !player.getAttributes().hasAttribute(attr)) {
            return fallback;
        }
        double val = player.getAttributeBaseValue(attr);
        return Double.isFinite(val) ? val : fallback;
    }
}
