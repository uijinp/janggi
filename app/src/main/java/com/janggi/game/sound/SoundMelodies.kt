package com.janggi.game.sound

internal data class BgmNote(val freq: Double, val beats: Double)

internal data class Melody(val name: String, val bpm: Int, val notes: List<BgmNote>)

internal object SoundMelodies {
    fun defaultPlaylist(): List<Melody> =
        listOf(arirangMelody(), miryangArirangMelody(), dorajiMelody())

    private fun arirangMelody(): Melody {
        val G4 = 392.00
        val A4 = 440.00
        val C5 = 523.25
        val D5 = 587.33
        val E5 = 659.25
        val REST = 0.0
        return Melody("아리랑", 80, listOf(
            BgmNote(A4, 1.5), BgmNote(A4, 0.5), BgmNote(G4, 1.0),
            BgmNote(A4, 1.5), BgmNote(A4, 0.5), BgmNote(G4, 1.0),
            BgmNote(C5, 1.0), BgmNote(C5, 1.0), BgmNote(A4, 1.0), BgmNote(G4, 1.0),
            BgmNote(REST, 0.5),
            BgmNote(A4, 1.5), BgmNote(A4, 0.5), BgmNote(G4, 1.0),
            BgmNote(A4, 0.75), BgmNote(C5, 0.75), BgmNote(D5, 0.5),
            BgmNote(E5, 1.0), BgmNote(D5, 1.0), BgmNote(C5, 1.0), BgmNote(A4, 1.0),
            BgmNote(REST, 0.5),
            BgmNote(E5, 1.0), BgmNote(E5, 0.5), BgmNote(D5, 0.5), BgmNote(C5, 0.5), BgmNote(A4, 0.5),
            BgmNote(G4, 1.0), BgmNote(A4, 0.5), BgmNote(C5, 0.5), BgmNote(D5, 1.0), BgmNote(C5, 1.0),
            BgmNote(REST, 0.5),
            BgmNote(A4, 1.0), BgmNote(A4, 0.5), BgmNote(G4, 0.5),
            BgmNote(A4, 0.75), BgmNote(C5, 0.75), BgmNote(D5, 0.5),
            BgmNote(C5, 1.0), BgmNote(A4, 1.0), BgmNote(G4, 1.0), BgmNote(A4, 1.5),
            BgmNote(REST, 1.0)
        ))
    }

    private fun miryangArirangMelody(): Melody {
        val G4 = 392.00
        val A4 = 440.00
        val C5 = 523.25
        val D5 = 587.33
        val E5 = 659.25
        val G5 = 783.99
        val REST = 0.0
        return Melody("밀양아리랑", 110, listOf(
            BgmNote(C5, 0.5), BgmNote(D5, 0.5), BgmNote(E5, 1.0),
            BgmNote(C5, 0.5), BgmNote(D5, 0.5), BgmNote(E5, 1.0),
            BgmNote(G5, 0.5), BgmNote(E5, 0.5), BgmNote(D5, 0.5), BgmNote(C5, 0.5), BgmNote(A4, 1.0),
            BgmNote(REST, 0.5),
            BgmNote(C5, 0.5), BgmNote(D5, 0.5), BgmNote(E5, 0.5), BgmNote(G5, 0.5),
            BgmNote(E5, 0.5), BgmNote(D5, 0.5), BgmNote(C5, 1.0),
            BgmNote(D5, 0.5), BgmNote(C5, 0.5), BgmNote(A4, 0.5), BgmNote(G4, 1.5),
            BgmNote(REST, 1.0),
            BgmNote(E5, 0.5), BgmNote(E5, 0.5), BgmNote(D5, 0.5), BgmNote(C5, 1.0),
            BgmNote(D5, 0.5), BgmNote(D5, 0.5), BgmNote(C5, 0.5), BgmNote(A4, 1.0),
            BgmNote(G4, 0.5), BgmNote(A4, 0.5), BgmNote(C5, 0.5), BgmNote(D5, 0.5), BgmNote(C5, 1.0),
            BgmNote(REST, 0.5),
            BgmNote(E5, 0.5), BgmNote(D5, 0.5), BgmNote(C5, 0.5), BgmNote(A4, 0.5), BgmNote(G4, 1.0),
            BgmNote(A4, 0.5), BgmNote(C5, 0.5), BgmNote(D5, 0.5), BgmNote(C5, 0.5), BgmNote(A4, 1.5),
            BgmNote(REST, 1.5)
        ))
    }

    private fun dorajiMelody(): Melody {
        val G4 = 392.00
        val A4 = 440.00
        val C5 = 523.25
        val D5 = 587.33
        val E5 = 659.25
        val G5 = 783.99
        val REST = 0.0
        return Melody("도라지", 95, listOf(
            BgmNote(G4, 0.5), BgmNote(A4, 0.5), BgmNote(C5, 1.0),
            BgmNote(G4, 0.5), BgmNote(A4, 0.5), BgmNote(C5, 1.0),
            BgmNote(D5, 0.5), BgmNote(E5, 0.5), BgmNote(D5, 0.5), BgmNote(C5, 1.0),
            BgmNote(REST, 0.5),
            BgmNote(C5, 0.5), BgmNote(D5, 0.5), BgmNote(E5, 0.5), BgmNote(G5, 0.5), BgmNote(E5, 1.0),
            BgmNote(D5, 0.5), BgmNote(C5, 0.5), BgmNote(A4, 0.5), BgmNote(G4, 1.5),
            BgmNote(REST, 1.0),
            BgmNote(G4, 0.5), BgmNote(A4, 0.5), BgmNote(C5, 0.5), BgmNote(D5, 0.5),
            BgmNote(C5, 0.5), BgmNote(A4, 0.5), BgmNote(G4, 1.0),
            BgmNote(REST, 0.5),
            BgmNote(G4, 0.5), BgmNote(A4, 0.5), BgmNote(C5, 0.5), BgmNote(D5, 1.0),
            BgmNote(E5, 0.5), BgmNote(D5, 0.5), BgmNote(C5, 0.5), BgmNote(A4, 0.5), BgmNote(G4, 1.5),
            BgmNote(REST, 1.0),
            BgmNote(D5, 0.5), BgmNote(E5, 0.5), BgmNote(D5, 1.0),
            BgmNote(C5, 0.5), BgmNote(D5, 0.5), BgmNote(C5, 1.0),
            BgmNote(REST, 0.5),
            BgmNote(C5, 0.5), BgmNote(D5, 0.5), BgmNote(E5, 0.5), BgmNote(G5, 0.5),
            BgmNote(E5, 0.5), BgmNote(D5, 0.5), BgmNote(C5, 0.5), BgmNote(A4, 0.5), BgmNote(G4, 1.5),
            BgmNote(REST, 1.5)
        ))
    }
}
