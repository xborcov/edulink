package cz.muni.fi.pv239.features.tutoring.data.model

enum class TutoringPostType {
    REQUEST,
    OFFER;

    fun toggle() : TutoringPostType {
        return when (this) {
            REQUEST -> OFFER
            OFFER -> REQUEST
        }
    }
}