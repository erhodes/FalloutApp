package com.erhodes.falloutapp.data

import com.erhodes.falloutapp.model.Perk
import com.erhodes.falloutapp.model.requirement.SkillRequirement
import com.erhodes.falloutapp.model.Skills
import com.erhodes.falloutapp.model.effect.SpeedEffect
import com.erhodes.falloutapp.model.requirement.StatRequirement
import com.erhodes.falloutapp.model.Stats
import com.erhodes.falloutapp.model.requirement.VariableSkillRequirement

object PerkDataSource {
    val perkMap: HashMap<Int, Perk> = HashMap()
    fun getPerkById(id: Int): Perk {
        return perkMap[id]!!
    }
    init {
        perkMap[0] = Perk(
            name = "Power Armor Training",
            description =  "You are able to properly use power armor",
            id = 0,
            tier = 1,
            effect = null,
        )
        perkMap[1] = Perk(
            name = "Hacker",
            description =  "When hacking, you gain 1/3/5 guesses instead of 0/1/2",
            id = 1,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.INTELLIGENCE, 2), SkillRequirement(Skills.SCIENCE, 5))
        )
        perkMap[2] = Perk(
            name = "Deadeye",
            description = "+0/0/1 damage when benefiting from Accurate.",
            id = 2,
            tier = 2,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.AGILITY, 2), SkillRequirement(Skills.GUNS, 5))
        )
        perkMap[3] = Perk(
            name = "Scavenger",
            description = "Add 1/1/2 to Scavenge rolls.",
            id = 3,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.PERCEPTION, 2), SkillRequirement(Skills.SURVIVAL, 5))
        )
        perkMap[4] = Perk(
            name = "Grenadier",
            description = "2 Stress: Add +1 to the radius of your next Blast attack.",
            id = 4,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.AGILITY, 2), SkillRequirement(Skills.GUNS, 5))
        )
        perkMap[5] = Perk(
            name = "Trigger Discipline",
            description = "Lower the ammo cost of using Burst by 1.",
            id = 5,
            tier = 2,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.AGILITY, 3), SkillRequirement(Skills.GUNS, 7))
        )
        perkMap[6] = Perk(
            name = "Incinerator",
            description = "When an enemy within 20 would suffer Burn, it triggers twice instead.",
            id = 6,
            tier = 2,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.AGILITY, 2), SkillRequirement(Skills.GUNS, 5))
        )
        perkMap[7] = Perk(
            name = "Followup",
            description = "Move X after triggering Knockback X.",
            id = 7,
            tier = -1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.STRENGTH, 2), SkillRequirement(Skills.MELEE, 5))
        )
        perkMap[8] = Perk(
            name = "Hindrance",
            description = "When a creature with Vulnerability attacks you, you may spend one stack to force them to reroll a successful die (once per die).",
            id = 8,
            tier = -1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.AGILITY, 2), SkillRequirement(Skills.GUNS, 5))
        )
        perkMap[9] = Perk(
            name = "Zephyr",
            description = "Increase the range of Storm weapons by 2.",
            id = 9,
            tier = 2,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.AGILITY, 2), SkillRequirement(Skills.GUNS, 5))
        )
        perkMap[10] = Perk(
            name = "Cover Fire",
            description = "After you Suppress one or more enemies, a ready ally within 10 may take their turn after yours.",
            id = 10,
            tier = -1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.AGILITY, 2), SkillRequirement(Skills.GUNS, 5))
        )
        perkMap[11] = Perk(
            name = "Going the Distance",
            description = "Move 2 extra spaces when charging with a Windup weapon.",
            id = 11,
            tier = -1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.STRENGTH, 2), SkillRequirement(Skills.MELEE, 5))
        )
        perkMap[12] = Perk(
            name = "Sprinter",
            description = "Increase your speed by 2.",
            id = 12,
            tier = 1,
            effect = SpeedEffect(),
            requirements = arrayOf(SkillRequirement(Skills.ATHLETICS, 5))
        )
        perkMap[13] = Perk(
            name = "Engineer",
            description = "2 Stress and 1 AP: You may immediately craft a gadget using parts from your inventory This gadget expires at the end of your turn.",
            id = 13,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.INTELLIGENCE, 2), SkillRequirement(Skills.ENGINEERING, 5))
        )
        perkMap[14] = Perk(
            name = "Field Surgeon",
            description = "When you perform the First Aid activity, you may spend up to 2/4/6 supplies, and you may split the healing among multiple patients.",
            id = 14,
            tier = -1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.INTELLIGENCE, 2), SkillRequirement(Skills.MEDICINE, 5))
        )
        perkMap[15] = Perk(
            name = "Locksmith",
            description = "When lockpicking, you have 1/3/5 guesses.",
            id = 15,
            tier = -1,
            effect = null,
            requirements = arrayOf(SkillRequirement(Skills.SABOTAGE, 5))
        )
        perkMap[16] = Perk(
            name = "Chemist",
            description = "2 Stress and 1 AP: You may immediately craft a chem using supplies from your inventory. This chem expires at the end of your turn.",
            id = 16,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.INTELLIGENCE, 2), SkillRequirement(Skills.SCIENCE, 5))
        )
        perkMap[17] = Perk(
            name = "Ghost",
            description = "Add 1/1/2 to Hide checks.",
            id = 17,
            tier = -1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.AGILITY, 2), SkillRequirement(Skills.SNEAK, 5))
        )
        perkMap[18] = Perk(
            name = "Insightful",
            description = "After making a persuasion test against someone in which you scored at least 1 success, learn one of their motivations.",
            id = 18,
            tier = -1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.CHARISMA, 2), SkillRequirement(Skills.SPEECH, 5))
        )
        perkMap[19] = Perk(
            name = "Pierce",
            description = "2 Stress: Attack, then remove 2 Shredded to give target -1 Toughness until the end of your next turn.",
            id = 19,
            tier = 1,
            effect = null,
            requirements = arrayOf(VariableSkillRequirement(Skills.MELEE, Skills.GUNS, 5))
        )
        perkMap[20] = Perk(
            name = "Frequent Flyer",
            description = "Lower Fatigue inflicted by Chems by 1.",
            id = 20,
            tier = 2,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.ENDURANCE, 3), SkillRequirement(Skills.SURVIVAL, 7))
        )
        perkMap[21] = Perk(
            name = "Lucky Find",
            description = "Add 1 to any Loot rolls.",
            id = 21,
            tier = -1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.LUCK, 2))
        )
        perkMap[22] = Perk(
            name = "Day Tripper",
            description = "Chems in your system last twice as long as normal.",
            id = 22,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.ENDURANCE, 2), SkillRequirement(Skills.SURVIVAL, 5))
        )
        perkMap[23] = Perk(
            name = "Inspirational",
            description = "Spend 1AP: Until the start of your next turn, you may use Aid without spending a Reaction.",
            id = 23,
            tier = -1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.CHARISMA, 2), SkillRequirement(Skills.SPEECH, 5))
        )
        perkMap[24] = Perk(
            name = "Wrecking Ball",
            description = "Deal +0/0/1 damage when charging with a Windup weapon.",
            id = 24,
            tier = 2,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.STRENGTH, 3), SkillRequirement(Skills.MELEE, 7))
        )
        perkMap[25] = Perk(
            name = "Patient Shot",
            description = "2 Stress and 1AP: As a reaction to a creature ending an action, you can make a free Attack against any target. This attack benefits from Aim",
            id = 25,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.PERCEPTION, 2), SkillRequirement(Skills.GUNS, 5))
        )
        perkMap[26] = Perk(
            name = "Bulletstorm",
            description = "2 Stress. As a reaction to a character ending their turn, make an Attack against them with a Burst weapon.",
            id = 26,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.AGILITY, 2), SkillRequirement(Skills.GUNS, 5))
        )
        perkMap[27] = Perk(
            name = "Combust",
            description = "2 Stress and 1 AP: Make an Attack with an Ignite weapon. If the target has 5+ Burn at the end of the attack, consume 5 Burn to deal 3 damage to them.",
            id = 27,
            tier = 1,
            effect = null,
            requirements = arrayOf(VariableSkillRequirement(Skills.GUNS, Skills.MELEE, 5))
        )
        perkMap[28] = Perk(
            name = "Power Slam",
            description = "2 Stress and 1 AP: Attack with +1 Knockback. If the Knockback is equal to the target's Strength, they are knocked prone.",
            id = 28,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.STRENGTH, 2), VariableSkillRequirement(Skills.GUNS, Skills.MELEE, 5))
        )
        perkMap[29] = Perk(
            name = "Tempest",
            description = "2 Stress and 1 AP: Make an Attack with a Storm weapon. This attack targets 1 additional creature within 3 of the primary target.",
            id = 29,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.AGILITY, 2), SkillRequirement(Skills.GUNS, 5))
        )
        perkMap[30] = Perk(
            name = "Covering Fire",
            description = "2 Stress and 1 AP: Make an Attack with a Frighten weapon. This attack targets 1 additional creature, has -1 damage and +1 Frighten. A target who is Shaken after this attack cannot make Reactions this round.",
            id = 30,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.AGILITY, 2), SkillRequirement(Skills.GUNS, 5))
        )
        perkMap[31] = Perk(
            name = "Unstoppable",
            description = "2 Stress and 1 AP: Charge with +2 speed. During this charge, you can make a free Athletics to remove an obstacle by pushing it aside or smashing through it. Requires a Windup weapon.",
            id = 31,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.STRENGTH, 2), SkillRequirement(Skills.MELEE, 5))
        )
        perkMap[32] = Perk(
            name = "Teamwork",
            description = "1 Stress: As a reaction to an ally ending their turn, another ally may immediately take their turn (if they haven't already this round).",
            id = 32,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.CHARISMA, 2), SkillRequirement(Skills.SPEECH, 5))
        )
        perkMap[33] = Perk(
            name = "Silent Running",
            description = "Run becomes Silent.",
            id = 33,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.AGILITY, 2), SkillRequirement(Skills.SNEAK, 5))
        )
        perkMap[34] = Perk(
            name = "Just One More Thing",
            description = "After a character you are negotiating with reaches maximum Patience, you may spend 2 Stress to make one last check.",
            id = 34,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.CHARISMA, 2), SkillRequirement(Skills.SPEECH, 5))
        )
        perkMap[35] = Perk(
            name = "Quick Trap",
            description = "2 Stress and 2 AP: Dash and Set a Trap, in any order.",
            id = 35,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.AGILITY, 2), SkillRequirement(Skills.SNEAK, 5))
        )
        perkMap[36] = Perk(
            name = "Riposte",
            description = "After using the Parry ability, you may suffer 2 Stress to make a melee attack with a Defensive weapon as a free Reaction.",
            id = 36,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.AGILITY, 2), SkillRequirement(Skills.MELEE, 5))
        )
        perkMap[37] = Perk(
            name = "Doom Speaker",
            description = "Demoralize inflicts +1 Fear to targets with armor damage, or + CHA Fear instead if they have health damage.",
            id = 37,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.CHARISMA, min = 2), SkillRequirement(Skills.SPEECH, 5))
        )
        perkMap[38] = Perk(
            name = "Cautious Advance",
            description = "Dash, then Hunker Down",
            id = 38,
            tier = -1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.AGILITY, min = 3))
        )
        perkMap[39] = Perk(
            name = "Assassin",
            description = "Inflict +1 damage to enemies you are hidden from",
            id = 39,
            tier = 2,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.AGILITY, 3), SkillRequirement(Skills.SNEAK, 7))
        )
        perkMap[40] = Perk(
            name = "Go Go Go!",
            description = "1 Stress and 1 AP: You and any number of allies within CHA may use their reaction to Dash.",
            id = 40,
            tier = 2,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.CHARISMA, 3), SkillRequirement(Skills.SPEECH, 7))
        )
        perkMap[41] = Perk(
            name = "Open Fire!",
            description = "1 Stress and 1 AP: You and any number of allies within CHA may use their reaction to Snapshot.",
            id = 41,
            tier = 3,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.CHARISMA, 4), SkillRequirement(Skills.SPEECH, 9))
        )
        perkMap[42] = Perk(
            name = "Reassuring Presence",
            description = "When you Rally, clear Fear equal to double your CHA instead.",
            id = 42,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.CHARISMA, 2), SkillRequirement(Skills.SPEECH, 5))
        )
        perkMap[43] = Perk(
            name = "Ghost",
            description = "Gain an additional Success when you Hide.",
            id = 43,
            tier = 2,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.AGILITY, 3), SkillRequirement(Skills.SNEAK, 7))
        )
        perkMap[44] = Perk(
            name = "Stabilized",
            description = "While wearing Power Armor, you may ignore the Heavy property of weapons.",
            id = 44,
            tier = 2,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.STRENGTH, 3), SkillRequirement(Skills.ATHLETICS, 7))
        )
        perkMap[45] = Perk(
            name = "House Call",
            description = "1AP: Dash and use a Chem.",
            id = 45,
            tier = 2,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.INTELLIGENCE, 3), SkillRequirement(Skills.MEDICINE, 7))
        )
        perkMap[46] = Perk(
            name = "Lucky Find",
            description = "When Scavenging, each Lucky dice grants an extra success.",
            id = 46,
            tier = 1,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.LUCK, 3))
        )
        perkMap[47] = Perk(
            name = "Bloody Mess",
            description = "When attacking, each Lucky dice increases the attack damage by 1. If the target is Bloodied after the attack, inflict another 2 damage. If the target dies to this attack, they die bloodily.",
            id = 47,
            tier = 2,
            effect = null,
            requirements = arrayOf(StatRequirement(Stats.LUCK, 3))
        )
    }
}