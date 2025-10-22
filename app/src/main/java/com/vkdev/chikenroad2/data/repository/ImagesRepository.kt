package com.vkdev.chikenroad2.data.repository

import com.vkdev.chikenroad2.R
import javax.inject.Inject


class ImagesRepository @Inject constructor(){
    fun allImages(): List<Int> = listOf(
        R.drawable.ic_chicken,
        R.drawable.ic_farm,
        R.drawable.ic_egg,
        R.drawable.ic_pig,
        R.drawable.ic_vas,
        R.drawable.ic_tree,
        R.drawable.ic_mill,
        R.drawable.ic_hay,
        R.drawable.ic_eggs,
        R.drawable.ic_shovel,
        R.drawable.ic_water,
        R.drawable.ic_vegetables,
    )
    val targetImage: Int = R.drawable.ic_chicken
}