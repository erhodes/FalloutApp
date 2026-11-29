package com.erhodes.falloutapp.data

import com.erhodes.falloutapp.model.Trait

object TraitDataSource {
    const val ID_IMMOBILE = 0
    const val ID_GET_HIM = 1
    const val ID_POSITIVE_CHARGE = 2
    const val ID_SWARM_TACTICS = 3
    const val ID_COORDINATED_ASSAULT = 4
    const val ID_INFLEXIBLE_PROGRAMMING = 5
    const val ID_LEAPING_CHARGE = 6
    const val ID_EVASION = 7
    const val ID_STEALTHY = 8
    const val ID_ASSASSIN = 9
    const val ID_FEAR_EXPLOITER = 10
    const val ID_STEADY = 11
    const val ID_RAD_BURST = 12

    val traitMap: HashMap<Int, Trait> = HashMap()
    fun getTraitById(id: Int): Trait {
        return traitMap[id]!!
    }
    init {
        traitMap[0] = Trait(
            name = "Immobile",
            description = "Cannot move.",
            id = 0,
        )
        traitMap[1] = Trait(
            name = "Get Him!",
            description = "After attacking an enemy, allies roll 1 more dice when attacking it until the end of this character's next turn",
            id = 1,
        )
        traitMap[2] = Trait(
            name = "Positive Charge",
            description = "Lightning Arc increases in power with more allies within 3. 1: +5 range. 2: +1 dice. 3: +1 arc. 4: +1 damage",
            id = 2,
        )
        traitMap[3] = Trait(
            name = "Swarm Tactics",
            description = "As a reaction to another ghoul ending its turn, take your turn (if you are ready). Swarm Tactics cannot be used in reaction to a turn granted by Swarm Tactics.",
            id = 3,
        )
        traitMap[4] = Trait(
            name = "Coordinated Assault",
            description = "Gain an additional die when attacking an enemy that is engaged by another ally.",
            id = 4,
        )
        traitMap[5] = Trait(
            name = "Inflexible Programming",
            description = "After finishing a free turn, the next turn is a fixed turn in which this char must take the same actions.",
            id = 5,
        )
        traitMap[6] = Trait(
            name = "Leaping Charge",
            description = "Roll a second dice on melee attacks made as part of a charge.",
            id = 6,
        )
        traitMap[7] = Trait(
            name = "Evasion",
            description = "As a reaction, gain Defence 2 against a single attack this creature is aware of.",
            id = 7,
        )
        traitMap[8] = Trait(
            name = "Stealthy",
            description = "Roll an additional dice on Hide checks.",
            id = 8,
        )
        traitMap[9] = Trait(
            name = "Assassin",
            description = "Roll an additional dice when attacking creatures this creature is hidden from.",
            id = 9,
        )
        traitMap[10] = Trait(
            name = "Fear Exploiter",
            description = "Gain Advantage on attacks against enemies who are Panicked or Broken.",
            id = 10,
        )
        traitMap[11] = Trait(
            name = "Steady",
            description = "Gain Advantage on attacks if you do not move this turn.",
            id = 11,
        )
        traitMap[ID_RAD_BURST]= Trait(
            name = "Rad Burst",
            description = "1AP: Roll 2 dice vs 12. Inflict 4/8/12 rads on all creatures within 10. All ghouls afflicted heal 1/2/3. 3 turn cooldown.",
            id = ID_RAD_BURST,
        )
     }
}
