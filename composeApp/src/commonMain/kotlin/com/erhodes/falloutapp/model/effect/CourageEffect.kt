package com.erhodes.falloutapp.model.effect

import com.erhodes.falloutapp.model.Character

class CourageEffect(val value: Int): Effect() {
    override fun apply(character: Character) {
        character.bonusCourage+=value
    }

    override fun remove(character: Character) {
        character.bonusCourage-=value
    }
}