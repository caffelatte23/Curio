package io.github.caffelatte23.curio.item

/** 案の状態。[wire] は、保存するときとサーバーとやり取りするときの名前。 */
enum class ItemState(val wire: String) {
    Proposed("proposed"),
    Skipped("skipped"),
    Box("box"),
    Started("started"),
    Designing("designing"),
    Building("building"),
    Done("done"),
    ;

    /** ここから移れる状態。docs/design.md の図と同じであることをテストで確かめている。 */
    val next: Set<ItemState>
        get() = when (this) {
            Proposed -> setOf(Box, Skipped)
            Box -> setOf(Started)
            Started -> setOf(Designing, Box)
            Designing -> setOf(Building, Box)
            Building -> setOf(Done, Box)
            Skipped, Done -> emptySet()
        }

    val isInProgress: Boolean
        get() = this == Started || this == Designing || this == Building
}

enum class ItemSource(val wire: String) {
    Claude("claude"),
    Share("share"),
    Manual("manual"),
}

enum class ItemSize(val wire: String) {
    Weekend("weekend"),
    TwoWeekends("two_weekends"),
    Month("month"),
}
