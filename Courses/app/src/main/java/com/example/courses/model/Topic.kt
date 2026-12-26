package com.example.courses.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/**
 * Тема курса: название, количество доступных курсов и обложка.
 */
data class Topic(
    @StringRes val name: Int,
    val availableCourses: Int,
    @DrawableRes val imageRes: Int
)
