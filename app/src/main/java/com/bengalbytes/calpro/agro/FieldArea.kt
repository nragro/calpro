package com.bengalbytes.calpro.agro

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

data class LatLng(val lat: Double, val lng: Double)

object FieldArea {
    private const val EARTH_RADIUS_M = 6_371_000.0

    /** Area in square metres of a closed boundary walked with GPS. Uses a local flat projection. */
    fun squareMetres(boundary: List<LatLng>): Double {
        if (boundary.size < 3) return 0.0
        val cosLat = cos(boundary.map { it.lat }.average().toRad())
        val xy = boundary.map { p ->
            (p.lng.toRad() * EARTH_RADIUS_M * cosLat) to (p.lat.toRad() * EARTH_RADIUS_M)
        }
        var twiceArea = 0.0
        for (i in xy.indices) {
            val (x1, y1) = xy[i]
            val (x2, y2) = xy[(i + 1) % xy.size]
            twiceArea += x1 * y2 - x2 * y1
        }
        return abs(twiceArea) / 2.0
    }

    fun hectares(boundary: List<LatLng>): Double = squareMetres(boundary) / 10_000.0
    fun acres(boundary: List<LatLng>): Double = squareMetres(boundary) / 4_046.8564224

    private fun Double.toRad(): Double = this * PI / 180.0
}
