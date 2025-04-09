package com.multidevicechessapp.util;

import android.content.Context;
import android.media.MediaPlayer;

import androidx.annotation.DrawableRes;

import com.example.multidevicechessapp.R;
import com.multidevicechessapp.engine.ChessType;
import com.multidevicechessapp.settings.SettingsActivity;

/**
 * Static helper class, used to get appropriate resources depending on context and app settings
 * @see #getMoveSound
 * @see #getPieceImage
 * @see SettingsActivity SettingsActivity
 */
public class ResourceHandler {


    /**
     * Gets appropriate audio resource for MAKEMOVE event
     * @param context The Context to use
     * @return A {@link MediaPlayer} object, or null if creation failed
     */
    public static MediaPlayer getMoveSound(Context context) {
        return MediaPlayer.create(context, R.raw.chess_move_2);
    }


    /** Tracks whether to use borders for contrast against background*/
    public static boolean drawBorders = false;

    /**
     * Gets appropriate image resource for a piece of given chess type and colour
     * @param type {@link ChessType Type} of piece
     * @param isWhite Boolean, whether White or Black
     * @return ID pointing to appropriate resource
     */
    public static @DrawableRes int getPieceImage(ChessType type, boolean isWhite) {
        int resID;
        if (drawBorders) {
            resID = getBorderPieceImage(type, isWhite);
        } else {
            resID = getNoBorderPieceImage(type, isWhite);
        }
        return resID;
    }

    /**
     * Handles fetching Piece image resources with no border
     * @param type {@link ChessType Type} of piece
     * @param isWhite Boolean, whether White or Black
     * @return ID pointing to appropriate resource
     */
    private static int getNoBorderPieceImage(ChessType type, boolean isWhite) {
        int resID;
        switch (type) {
            case ROOK:
                resID = (isWhite) ? R.drawable.piece_w_rook : R.drawable.piece_b_rook;
                break;
            case KNIGHT:
                resID = (isWhite) ? R.drawable.piece_w_knight : R.drawable.piece_b_knight;
                break;
            case BISHOP:
                resID = (isWhite) ? R.drawable.piece_w_bishop : R.drawable.piece_b_bishop;
                break;
            case QUEEN:
                resID = (isWhite) ? R.drawable.piece_w_queen : R.drawable.piece_b_queen;
                break;
            case KING:
                resID = (isWhite) ? R.drawable.piece_w_king : R.drawable.piece_b_king;
                break;
            default:
                resID = (isWhite) ? R.drawable.piece_w_pawn : R.drawable.piece_b_pawn;
        }
        return resID;
    }

    /**
     * Handles fetching Piece image resources with no border
     * @param type {@link ChessType Type} of piece
     * @param isWhite Boolean, whether White or Black
     * @return ID pointing to appropriate resource
     */
    private static int getBorderPieceImage(ChessType type, boolean isWhite) {
        int resID;
        switch (type) {
            case ROOK:
                resID = (isWhite) ? R.drawable.piece_w_rook_border : R.drawable.piece_b_rook_border;
                break;
            case KNIGHT:
                resID = (isWhite) ? R.drawable.piece_w_knight_border : R.drawable.piece_b_knight_border;
                break;
            case BISHOP:
                resID = (isWhite) ? R.drawable.piece_w_bishop_border : R.drawable.piece_b_bishop_border;
                break;
            case QUEEN:
                resID = (isWhite) ? R.drawable.piece_w_queen_border : R.drawable.piece_b_queen_border;
                break;
            case KING:
                resID = (isWhite) ? R.drawable.piece_w_king_border : R.drawable.piece_b_king_border;
                break;
            default:
                resID = (isWhite) ? R.drawable.piece_w_pawn_border : R.drawable.piece_b_pawn_border;
        }
        return resID;
    }

}
