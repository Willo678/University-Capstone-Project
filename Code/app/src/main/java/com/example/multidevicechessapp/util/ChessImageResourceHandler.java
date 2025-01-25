package com.example.multidevicechessapp.util;

import androidx.annotation.DrawableRes;

import com.example.multidevicechessapp.R;
import com.example.multidevicechessapp.chessEngine.ChessType;

public class ChessImageResourceHandler {

    public static @DrawableRes int getPieceImage(ChessType type, boolean isWhite) {
        int resID;
        switch (type) {
            case ROOK:
                resID = (isWhite) ? R.drawable.piece_wrook : R.drawable.piece_brook;
                break;
            case KNIGHT:
                resID = (isWhite) ? R.drawable.piece_wknight : R.drawable.piece_bknight;
                break;
            case BISHOP:
                resID = (isWhite) ? R.drawable.piece_wbishop : R.drawable.piece_bbishop;
                break;
            case QUEEN:
                resID = (isWhite) ? R.drawable.piece_wqueen : R.drawable.piece_bqueen;
                break;
            case KING:
                resID = (isWhite) ? R.drawable.piece_wking : R.drawable.piece_bking;
                break;
            default:
                resID = (isWhite) ? R.drawable.piece_wpawn : R.drawable.piece_bpawn;
        }
        return resID;
    }

}
