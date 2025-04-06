package com.example.multidevicechessapp.engine;

/**
 * An ENUM object which stores possible piece types
 */
public enum ChessType {
        /**
         * Pawn
         * <ul>
         *      <li>Can move forward one point at a time, except on first move where one can choose to move forward two instead.</li>
         *      <li>Can only take ahead one, on the left and right</li>
         *      <li>Upon reaching the opposite end of the board, can be promoted to non-king piece of choice</li>
         *      <li>Note that if choosing to move two places at the first move, can still be taken as normal (see En-Passant rule)</li>
         * </ul>
         */
        PAWN,
        /**
         * Rook
         * <ul>
         *      <li>Can move vertically or horizontally any number of places, cannot move through pieces</li>
         *      <li>Takes by moving upon opposing piece</li>
         *      <li>If both the {@link #KING} and this piece are unmoved, can perform a maneuver known as Castling; the king moves two places towards the rook, then the rook moves to the space next to the king on the opposite side</li>
         * </ul>
         */
        ROOK,
        /**
         * Knight
         * <ul>
         *      <li>Can move two spaces horizontally then one vertically, or two vertically then one horizontally.</li>
         *      <li>Takes by moving upon opposing pieces</li>
         * </ul>
         */
        KNIGHT,
        /**
         * Bishop
         * <ul>
         *      <li>Can move diagonally any number of places, cannot move through pieces</li>
         *      <li>Takes by moving upon opposing piece</li>
         * </ul>
         */
        BISHOP,
        /**
         * Queen
         * <ul>
         *      <li>Can move cardinally or diagonally any number of places, cannot move through pieces</li>
         *      <li>Takes by moving upon opposing piece</li>
         * </ul>
         */
        QUEEN,
        /**
         * King
         * <ul>
         *      <li>Can move cardinally or diagonally a single place, cannot move through pieces</li>
         *      <li>Takes by moving upon opposing piece</li>
         *      <li>Together with the {@link #ROOK}, can perform an maneuver known as Castling</li>
         *      <li>Must not end a turn in 'check'; under threat by an opponent's piece</li>
         *      <li>If a player has no valid moves which keep their king out of check, this is known as 'checkmate', and that player loses</li>
         * </ul>
         * @see #ROOK
         */
        KING,
        /**
         * Passant
         * <ul>
         *     <li>Left in place after a {@link #PAWN} moves two spaces in its initial move</li>
         *     <li>Removed the next turn</li>
         *     <li>If an opposing pawn takes this piece, then it counts as taking the pawn which moved two spaces previously</li>
         * </ul>
         */
        PASSANT
}
