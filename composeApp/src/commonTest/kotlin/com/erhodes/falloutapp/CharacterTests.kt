package com.erhodes.falloutapp

import com.erhodes.falloutapp.data.ItemDataSource
import com.erhodes.falloutapp.data.ItemDataSource.ID_TALISMAN
import com.erhodes.falloutapp.data.PerkDataSource
import com.erhodes.falloutapp.model.Armor
import com.erhodes.falloutapp.model.BasicItem
import com.erhodes.falloutapp.model.Character
import com.erhodes.falloutapp.model.PlayerCharacter
import com.erhodes.falloutapp.model.FearLevel
import com.erhodes.falloutapp.model.Skills
import com.erhodes.falloutapp.model.StackableItem
import com.erhodes.falloutapp.model.Weapon
import com.erhodes.falloutapp.util.AppLogger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CharacterTests {

    @Test
    fun takeAndHealDamage() {
        val character = PlayerCharacter("Bob")
        assertEquals(0, character.damageTaken)
        character.takeDamage(3)
        assertEquals(3, character.damageTaken)
        character.healDamage(1)
        assertEquals(2, character.damageTaken)
    }

    @Test
    fun takeDamageWithArmor() {
        val character = PlayerCharacter("Bob")
        val armor = Armor(ItemDataSource.getItemTemplateById(ItemDataSource.ID_ARMOR_LEATHER), 0)

        assertEquals(0, armor.damageTaken)
        assertEquals(0, character.damageTaken)

        character.addItemToInventory(armor)
        character.equipItem(armor)

        assertEquals(armor, character.equippedArmor)

        character.takeDamage(1)
        assertEquals(1, armor.damageTaken)
        assertEquals(0, character.damageTaken)

        character.takeDamage(4)
        assertEquals(3, armor.damageTaken)
        assertEquals(2, character.damageTaken)
    }

    @Test
    fun takeDamageWithToughArmor() {
        val character = PlayerCharacter("Bob")
        val armor = Armor(ItemDataSource.getItemTemplateById(ItemDataSource.ID_PA_T45), 0)

        assertEquals(0, armor.damageTaken)
        assertEquals(0, character.damageTaken)

        character.addItemToInventory(armor)
        character.equipItem(armor)

        character.takeDamage(0)
        assertEquals(0, armor.damageTaken)
        assertEquals(0, character.damageTaken)

        AppLogger.d("Eric","toughness is ${armor.toughness}")

        character.takeDamage(1)
        assertEquals(0, armor.damageTaken)
        assertEquals(0, character.damageTaken)

        character.takeDamage(3)
        assertEquals(2, armor.damageTaken)
        assertEquals(0, character.damageTaken)

        character.takeDamage(5)
        assertEquals(5, armor.damageTaken)
        assertEquals(1, character.damageTaken)
    }

    @Test
    fun increaseRadiation() {
        val character = PlayerCharacter("Bob")

        assertEquals(0, character.getMinimumFatigue())

        character.modifyRadiation(11)
        assertEquals(11, character.radiation)
        assertEquals(1, character.fatigue)
        assertEquals(1, character.getMinimumFatigue())
    }

    @Test
    fun equipArmor() {
        val character = PlayerCharacter("Bob")
        val armor = Armor(ItemDataSource.getItemTemplateById(ItemDataSource.ID_PA_RAIDER), 0)

        assertEquals(0, character.loadoutWeight)
        assertEquals(0, character.inventoryWeight)
        character.addItemToInventory(armor)
        assertEquals(0, character.loadoutWeight)
        assertEquals(armor.load, character.inventoryWeight)
        character.equipItem(armor)
        assertEquals(1, character.loadoutWeight)
        assertEquals(0, character.inventoryWeight)
    }

    @Test
    fun armorAndCaps() {
        val character = PlayerCharacter("Bob")
        val armor = Armor(ItemDataSource.getItemTemplateById(ItemDataSource.ID_PA_RAIDER), 0)
        val caps = StackableItem(ItemDataSource.getItemTemplateById(ItemDataSource.ID_CAPS), 1)

        assertEquals(0, character.loadoutWeight)
        assertEquals(0, character.inventoryWeight)

        character.addItemToInventory(armor)
        character.addItemToInventory(caps)
        assertEquals(0, character.loadoutWeight)
        assertEquals(armor.load + caps.load, character.inventoryWeight)

        character.equipItem(armor)
        assertEquals(armor.getEquippedWeight(), character.loadoutWeight)
        character.equipItem(caps)
        assertEquals(armor.getEquippedWeight() + caps.load, character.loadoutWeight)
        assertEquals(0, character.inventoryWeight)

        character.decreaseStackCountForItem(caps, 1)
        assertEquals(armor.getEquippedWeight(), character.loadoutWeight)
    }

    @Test
    fun addAndRemoveItems() {
        val character = PlayerCharacter("Bob")
        val armor = Armor(ItemDataSource.getItemTemplateById(ItemDataSource.ID_PA_RAIDER), 0)
        val weapon = Weapon(ItemDataSource.getItemTemplateById(ItemDataSource.ID_ASSAULT_RIFLE), 0)

        assertEquals(0, character.loadoutWeight)
        assertEquals(0, character.inventoryWeight)

        character.addItemToInventory(armor)
        character.addItemToInventory(weapon)
        assertEquals(0, character.loadoutWeight)
        assertEquals(armor.load + weapon.load, character.inventoryWeight)

        character.equipItem(armor)
        assertEquals(1, character.loadoutWeight)
        assertEquals(weapon.load, character.inventoryWeight)

        character.removeItem(weapon)
        assertEquals(1, character.loadoutWeight)
        assertEquals(0, character.inventoryWeight)

        character.removeItem(armor)
        assertEquals(0, character.loadoutWeight)
        assertEquals(0, character.inventoryWeight)
    }

    @Test
    fun stackCounts() {
        val character = PlayerCharacter("Bob")
        val caps = StackableItem(ItemDataSource.getItemTemplateById(ItemDataSource.ID_CAPS), 1)

        assertEquals(1, caps.count)
        character.addItemToInventory(caps)

        character.decreaseStackCountForItem(caps, 1)
        assertEquals(0, caps.count)

        character.decreaseStackCountForItem(caps, 1)
        assertEquals(0, caps.count)

        // now for the weights
        assertEquals(0, character.inventoryWeight)

        character.increaseStackCountForItem(caps, 30)
        assertEquals(1, character.inventoryWeight)

        character.increaseStackCountForItem(caps, 50)
        assertEquals(2, character.inventoryWeight)
    }

    @Test
    fun weaponStackCounts() {
        val character = PlayerCharacter("Bob")
        val grenades = Weapon(ItemDataSource.getItemTemplateById(ItemDataSource.ID_FRAG_GRENADE), 1)
        val knives = Weapon(ItemDataSource.getItemTemplateById(ItemDataSource.ID_THROWING_KNIVES), 0)

        assertEquals(1, grenades.ammo)
        assertEquals(0, knives.ammo)

        character.addItemToInventory(grenades)
        character.addItemToInventory(knives)

        assertEquals(1, character.inventoryWeight)

        character.increaseStackCountForItem(grenades, 2)
        assertEquals(3, grenades.ammo)
        assertEquals(2, character.inventoryWeight)

        character.increaseStackCountForItem(knives, 1)
        assertEquals(1, knives.ammo)
        assertEquals(3, character.inventoryWeight)

        character.increaseStackCountForItem(knives, 1)
        assertEquals(2, knives.ammo)
        assertEquals(3, character.inventoryWeight)

        character.increaseStackCountForItem(knives, 2)
        assertEquals(4, knives.ammo)
        assertEquals(4, character.inventoryWeight)
    }

    @Test
    fun applyPerk() {
        val character = PlayerCharacter("Bob", agility = 2)

        assertEquals(2, character.agility)

        assertEquals(6, character.speed)
        character.gainPerk(PerkDataSource.getPerkById(12))
        assertEquals(8, character.speed)
    }

    @Test
    fun addFear() {
        val character = PlayerCharacter("Bob")
        val armor = Armor(ItemDataSource.getItemTemplateById(ItemDataSource.ID_PA_T45), 0)

        assertEquals(0, character.fear)
        assertEquals(FearLevel.STEADY, character.getFearLevel())
        assertEquals(1, character.getCourage())

        character.modifyFear(1)
        assertEquals(1, character.fear)
        assertEquals(FearLevel.SHAKEN, character.getFearLevel())

        character.addItemToInventory(armor)
        character.equipItem(armor)
        assertEquals(2, character.getCourage())
        assertEquals(FearLevel.STEADY, character.getFearLevel())

        character.modifyFear(1)
        assertEquals(2, character.fear)
        assertEquals(FearLevel.SHAKEN, character.getFearLevel())

        character.modifyFear(2)
        assertEquals(4, character.fear)
        assertEquals(FearLevel.PANICKED, character.getFearLevel())

        character.modifyFear(2)
        assertEquals(6, character.fear)
        assertEquals(FearLevel.BROKEN, character.getFearLevel())
    }

    @Test
    fun skillRequirements() {
        val character = PlayerCharacter("Bob")
        // 27 is Combust, which requires 5 guns or 5 melee
        val combust = PerkDataSource.getPerkById(27)

        assertFalse(character.qualifiesForPerk(combust))
        character.skills[Skills.GUNS.ordinal] = 5
        assertTrue(character.qualifiesForPerk(combust))
        character.skills[Skills.MELEE.ordinal] = 5
        assertTrue(character.qualifiesForPerk(combust))
        character.skills[Skills.GUNS.ordinal] = 1
        assertTrue(character.qualifiesForPerk(combust))
    }

    @Test
    fun gainMilestones() {
        val character = PlayerCharacter("Bob")

        assertEquals(1, character.level)
        assertEquals(0, character.milestones)

        character.gainMilestone()

        assertEquals(1, character.level)
        assertEquals(1, character.milestones)

        character.gainMilestone()
        character.gainMilestone()

        assertEquals(2, character.level)
        assertEquals(0, character.milestones)
    }

    @Test
    fun gainLevels() {
        val character = PlayerCharacter("Bob")

        assertEquals(1, character.level)
        assertEquals(Character.BASE_MAX_HEALTH, character.health)
        assertEquals(5, character.getMaxSkillValue())

        character.gainLevel()
        assertEquals(2, character.level)
        assertEquals(Character.BASE_MAX_HEALTH, character.health)
        assertEquals(6, character.getMaxSkillValue())

        character.gainLevel()
        character.gainLevel()
        assertEquals(4, character.level)
        assertEquals(Character.BASE_MAX_HEALTH + 1, character.health)
        assertEquals(7, character.getMaxSkillValue())
    }

    @Test
    fun equipItemWithEffect() {
        val character = PlayerCharacter("Bob", intelligence = 2)
        val talisman = BasicItem(ItemDataSource.getItemTemplateById(ID_TALISMAN))

        assertEquals(2, character.getCourage())
        character.addItemToInventory(talisman)
        character.equipItem(talisman)
        assertEquals(3, character.getCourage())
        character.unequipItem(talisman)
        assertEquals(2, character.getCourage())
    }
}