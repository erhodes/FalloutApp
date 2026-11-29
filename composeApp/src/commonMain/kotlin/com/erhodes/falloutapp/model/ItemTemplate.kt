package com.erhodes.falloutapp.model

import com.erhodes.falloutapp.data.ItemTemplateSerializer
import com.erhodes.falloutapp.model.effect.Effect
import kotlinx.serialization.Serializable

@Serializable(with = ItemTemplateSerializer::class)
open class ItemTemplate(
    val name: String,
    val description: String,
    val load: Int,
    val tier: Int,
    val id: Int,
    val effect: Effect? = null,
) {
}
