package com.example.multidevicechessapp.util;

import android.util.Log;

import androidx.annotation.DrawableRes;

import com.example.multidevicechessapp.R;
import com.example.multidevicechessapp.engine.ChessType;

public class ResourceHandler {

    public static boolean drawBorders = false;
    public static @DrawableRes int getPieceImage(ChessType type, boolean isWhite) {
        int resID;
        if (drawBorders) {
            resID = getBorderPieceImage(type, isWhite);
        } else {
            resID = getNoBorderPieceImage(type, isWhite);
        }
        return resID;
    }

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
