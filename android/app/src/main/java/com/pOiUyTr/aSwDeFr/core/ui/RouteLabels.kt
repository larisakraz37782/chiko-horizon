package com.pOiUyTr.aSwDeFr.core.ui

import com.pOiUyTr.aSwDeFr.R

fun routeNameRes(routeId: Int): Int = when (routeId) {
    2 -> R.string.route_2_name
    3 -> R.string.route_3_name
    else -> R.string.route_1_name
}
