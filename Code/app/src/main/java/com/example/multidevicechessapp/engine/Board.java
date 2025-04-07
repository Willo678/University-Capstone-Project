package com.example.multidevicechessapp.engine;


import java.util.*;


/**
 * Represents the chessboard used within the Chess App
 * <br>
 * Handles operations such as:
 * <ul>
 *     <li>{@link #makeMove Making Moves}</li>
 *     <li>{@link #isChecked Checking for check}</li>
 *     <li>{@link #toFEN() Exporting to FEN string}</li>
 *     <li>{@link #Board(String)  Board Importing from FEN string}</li>
 * </ul>
 * @see MoveGenerator
 * @see Evaluator
 * @see ArtificialOpponent
 */
public class Board {

    /**
     * Stores a 32-element list of each piece currently active on the board
     * <br>
     * Taken pieces are set to {@link null}
     * <br>
     * <b>Only to be accessed through methods within the class</b>
     * @see #pieceList_Get
     * @see #pieceList_Set
     */
    protected List<Piece> pieceList = new ArrayList<>(32); //List of each piece, with location and other info


    /**
     * Stores the chess board in list form; every eight elements corresponds to a different row:
     * <br>
     * <i>e.g. 0-7 first row, 8-15 second row, etc.</i>
     * <br>
     * <b>Only to be accessed through methods within the class</b>
     * @see #mailbox_Get
     * @see #mailbox_SetPiece
     */
    protected List<Point> mailbox = new ArrayList<>(Collections.nCopies(64, null)); //Array of board

    /**
     * Stores the passant piece if applicable
     */
    protected Piece passant = null;


    /**
     * Boolean array corresponding to still available castling moves (kqKQ in FEN)
     */
    protected boolean[] castlingTracker = {true, true, true, true};


    /**
     * Tracks expected move colour per move
     */
    public boolean expectedWhiteTurn;
    /**
     * Tracks number of moves over the course of a game
     * <br>
     * Only increments after each black move
     */
    public int n_moves;
    /**
     * Tracks number of half-moves over the course of a game
     * <br>
     * Half moves are defined as moves where no piece is taken or pawn moved
     */
    public int n_half_moves;

    /**
     * Default constructor for the {@link Board} class
     * <br>
     * Sets {@link #expectedWhiteTurn}, {@link #n_moves}, and {@link #n_half_moves} to default values
     * <br>
     * Initialises {@link #mailbox} with empty {@link Point} objects with correct X&Y coords and {@link #pieceList} with null values
     */
    public Board(){
        expectedWhiteTurn = true;
        n_moves = 1;
        n_half_moves = 0;
        for (int y=0; y<8; y++){
            for (int x=0; x<8; x++){
                int index = x + (8*y);
                mailbox.set(index, new Point(x, y));
            }
        }
        for (int i=0; i<32; i++){
            pieceList.add(null);
        }
    }

    /**
     * Copy constructor
     * <br>
     * Performs a deep copy of the provided Board instance
     * @param b {@link Board} to be copied
     */
    public Board(Board b){
        expectedWhiteTurn = b.expectedWhiteTurn;
        n_moves = b.n_moves;
        n_half_moves = b.n_half_moves;
        this.pieceList = new ArrayList<>(32);
        this.mailbox = new ArrayList<>(Collections.nCopies(64, null));
        this.castlingTracker = Arrays.copyOf(b.castlingTracker, b.castlingTracker.length);

        for (int y=0; y<8; y++){
            for (int x=0; x<8; x++){
                int index = x + (8*y);
                mailbox.set(index, new Point(x, y));
            }
        }

        int index = 0;
        for (Piece p : b.pieceList) {
            if (p==null) {this.pieceList.add(null); continue;}
            this.pieceList.add(new Piece(p));
            this.mailbox_SetPiece(this.pieceList_Get(index));
            index++;
        }

        if (b.passant != null){
            this.passant = new Piece(b.passant);
            mailbox_SetPiece(this.passant);
        } else {this.passant = null;}

    }


    /**
     * Constructs a new {@link Board} instance based upon a provided FEN string
     * <br>
     * FEN strings can be split into six sections:
     * <ul>
     *     <li>Board Layout; black pieces lowercase, white pieces uppercase, each row separated by '/'</li>
     *     <li>Current turn (white/black)</li>
     *     <li>Castling tracker (kingside, queenside for each colour)</li>
     *     <li>Passant tracker; placeholder location and target square</li>
     *     <li>Half-move counter</li>
     *     <li>Move counter, only incremented after black move</li>
     * </ul>
     * <br>
     * <i>
     * e.g.
     * {@code "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w kqKQ - 0 0"}
     * </i>
     * @param FEN Specified FEN string
     */
    public Board(String FEN) {
        //Split FEN string into sections
        String[] split_FEN = FEN.split(" ");

        //Reconstruct mailbox and piecelist from 1st section
        String[] split_mailbox = split_FEN[0].split("/");
        this.mailbox = new ArrayList<>(Collections.nCopies(64, null));
        this.pieceList = new ArrayList<>(Collections.nCopies(32, null));

        int nextWhiteID = 0;
        int nextBlackID = 16;


        for (int y=7; y>=0; y--) {
            char[] row = split_mailbox[7-y].toCharArray();
            int rowIndex = 0;
            for (int x=0; x<8; x++) {

                char c = row[rowIndex];
                int index = (y*8)+x;

                if (Character.isDigit(c)) {
                    int i = Character.getNumericValue(c)-1;
                    x+=i;
                    for (;i>=0; i--) {
                        mailbox.set(index+i, new Point((index%8)+i, y));
                    }

                } else {
                    boolean isWhite = Character.isUpperCase(c);
                    ChessType type = ChessType.PAWN;
                    switch (Character.toUpperCase(c)) {
                        case 'R':
                            type = ChessType.ROOK;
                            break;
                        case 'N':
                            type = ChessType.KNIGHT;
                            break;
                        case 'B':
                            type = ChessType.BISHOP;
                            break;
                        case 'Q':
                            type = ChessType.QUEEN;
                            break;
                        case 'K':
                            type = ChessType.KING;
                            break;
                    }
                    this.mailbox.set(index, new Point(x, y, new Piece((isWhite) ? nextWhiteID : nextBlackID, x, y, type)));
                }
                if (mailbox.get(index).holding!=null) {
                    Piece p = mailbox.get(index).holding;
                    boolean isWhite = p.isWhite();
                    if (isWhite) {
                        pieceList.set(nextWhiteID, p);
                        nextWhiteID++;
                    } else {
                        pieceList.set(nextBlackID, p);
                        nextBlackID++;
                    }
                }
                rowIndex++;
            }
        }

        //Set turn indicator from 2nd section
        expectedWhiteTurn = Objects.equals(split_FEN[1], "w");

        //Set castling tracker from 3rd section
        castlingTracker = new boolean[]{false, false, false, false};
        if (split_FEN[2].contains("k")) {castlingTracker[0] = true;}
        if (split_FEN[2].contains("q")) {castlingTracker[1] = true;}
        if (split_FEN[2].contains("K")) {castlingTracker[2] = true;}
        if (split_FEN[2].contains("Q")) {castlingTracker[3] = true;}

        //Set passant tracker from 4th section
        if (!Objects.equals(split_FEN[3], "-")) {
            String[] coords = split_FEN[3].split(":");
            passant = new Piece((expectedWhiteTurn) ? 32 : -1, Integer.parseInt(coords[0]), Integer.parseInt(coords[1]), ChessType.PASSANT);
        } else {passant = null;}

        //Set half-turn tracker from 5th section
        n_half_moves = Integer.parseInt(split_FEN[4]);

        //Set turn counter from 6th section
        n_moves = Integer.parseInt(split_FEN[5]);
    }


    //Getters and setters for mailbox
    /**
     * Gets the Point held at the given location on the chessboard
     * @param x X-coordinate (ranges 0-7)
     * @param y Y-coordinate (ranges 0-7)
     * @return The {@link Piece} class corresponding to grid location
     */
    public Point mailbox_Get(int x, int y){if (x<8 && x>=0 && y<8 && y>=0) {return mailbox.get(x + (8*y));} else{ return null;}}

    /**
     * Sets the specified location's value of the {@link #mailbox}
     * <br>
     * Automatically corrects the X&Y-coordinates of the 'p' parameter
     * @param x Target X-coordinate of the mailbox
     * @param y Target Y-coordinate of the mailbox
     * @param p New {@link Piece value}
     */
    public void mailbox_SetPiece(int x, int y, Piece p){if (x<8 && x>=0 && y<8 && y>=0) {p.setXY(x, y); mailbox_Get(x, y).holding = p; }}

    /**
     * Updates the {@link #mailbox} with the provided piece
     * <br>
     * Infers target X&Y-coordinates from internal values of the parameter
     * @param p {@link Piece} used for updating the mailbox
     */
    public void mailbox_SetPiece(Piece p){if (p!=null){mailbox_SetPiece(p.x, p.y, p);}}

    /**
     * Empties the {@link Point} at the given coordinates within the {@link #mailbox}
     * @param x Target X-coordinate
     * @param y Target Y-coordinate
     */
    public void mailbox_EmptySpace(int x, int y){mailbox_Get(x,y).holding = null;}

    //Getters and setters for piece list

    /**
     * Gets the {@link Piece} at the specified index of the {@link #pieceList}
     * @param index Target index
     * @return Stored {@link Piece}
     */
    public Piece pieceList_Get(int index){return pieceList.get(index);}

    /**
     * Sets the {@link Piece} at the specified index of the {@link #pieceList}
     * @param index Target index
     * @param p New value
     */
    public void pieceList_Set(int index, Piece p){pieceList.set(index, p);}

    /**
     * Sets the X&Y coordinate of the {@link Piece} at the specified index within the {@link #pieceList}
     * @param index Target index
     * @param x New X-coordinate
     * @param y New Y-coordinate
     */
    public void pieceList_SetXY(int index, int x, int y){pieceList.get(index).setXY(x, y);}

    /**
     * Sets the type of the {@link Piece} at the specified index within the {@link #pieceList}
     * @param index Target index
     * @param t New {@link ChessType}
     */
    public void pieceList_SetType(int index, ChessType t){pieceList_Get(index).type = t;}

    /**
     * Empties the specified index within the {@link #pieceList}
     * @param index Target index
     */
    public void pieceList_EmptySpace(int index){if (index>=0 && index<pieceList.size()) {pieceList.get(index).setXY(-1,-1);}}


    /**
     * Makes a given move, handling cases relating to type of move (e.g. promotion, castling, etc.)
     * <br>
     * Affects {@link #castlingTracker Castling tracking}, {@link #n_moves move} and {@link #n_half_moves half-move} counting, {@link #passant}, {@link #pieceList} and {@link #mailbox}
     * @param x1 Starting x-coordinate
     * @param y1 Starting y-coordinate
     * @param x2 Ending x-coordinate
     * @param y2 Ending y-coordinate
     * @param moveType Integer corresponding to selected {@link Move#moveType move type}
     * @return String corresponding to the colour and type of the taken piece if applicable (e.g. WPAWN)
     */
    public String makeMove(int x1, int y1, int x2, int y2, int moveType){
         Point start = mailbox_Get(x1, y1);
         Point end = mailbox_Get(x2, y2);

         String returnVal = "";
         if (end.holding!=null){
             returnVal+= (end.holding.isWhite()) ? "W " : "B ";
             returnVal+= end.holding.type.toString();
         }

         if (start==null || start.holding == null){
             //System.out.println("Invalid move start position {"+(x1+1)+","+(y1+1)+"}");
             return "";}




         boolean isWhite = start.holding.isWhite();

         //Castling trackers (kqKQ)
         if (start.holding.type == ChessType.KING) {
             if (isWhite) {
                 castlingTracker[2] = false;
                 castlingTracker[3] = false;
             } else {
                 castlingTracker[0] = false;
                 castlingTracker[1] = false;
             }
         }
         if (start.holding.type == ChessType.ROOK) {
             if (start.x == 0) { //Left hand castle (queenside)
                 if (isWhite) {
                     castlingTracker[3] = false;}
                 else {
                     castlingTracker[1] = false;}
             }
             if (start.x == 7) { //Right hand castle (kingside)
                 if (isWhite) {
                     castlingTracker[2] = false;}
                 else {
                     castlingTracker[0] = false;}
             }
         }
         if (end.holding!=null && end.holding.type == ChessType.ROOK) {
             if (end.holding.isWhite()) {
                 if (end.x == 0) {
                     castlingTracker[3] = false;
                 } else {
                     castlingTracker[2] = false;
                 }
             } else {
                 if (end.x == 0) {
                     castlingTracker[1] = false;
                 } else {
                     castlingTracker[0] = false;
                 }
             }
         }

         //Half move counter
         n_half_moves++;
         if (start.holding.type == ChessType.PAWN || (end.holding!=null && end.holding.type!=ChessType.PASSANT)) {n_half_moves = 0;}



         if (passant!=null){
             if (end.x==passant.x && end.y==passant.y && start.holding.type==ChessType.PAWN) {
                 Point p = (isWhite) ? mailbox_Get(passant.x, passant.y-1) : mailbox_Get(passant.x, passant.y+1);
                 if (p.holding!=null) {
                     pieceList_EmptySpace(p.holding.ID);
                 }
                 mailbox_EmptySpace(p.x, p.y);
             } else {
                 if (passant.type==ChessType.PASSANT) {
                     mailbox_EmptySpace(passant.x, passant.y);
                     pieceList_EmptySpace(passant.ID);
                 }
             }
             passant = null;

         }

         switch (moveType){
             case 1:
                 if (end.holding!=null){pieceList_EmptySpace(end.holding.ID);}
                 mailbox_SetPiece(x2, y2, start.holding);
                 pieceList_SetXY(start.holding.ID, x2, y2);
                 mailbox_EmptySpace(x1, y1);
                 int mod = (isWhite) ? -1 : 1;
                 mailbox_SetPiece(((x1+x2)/2), ((y1+y2)/2), new Piece(isWhite ? -1 : 32, x2, y2+mod, ChessType.PASSANT));
                 passant = new Piece(isWhite ? -1 : 32, x2, y2+mod, ChessType.PASSANT);
                 break;
             case 2:
                 int modifier = (start.x<end.x) ? 1 : -1;

                 int x1b = x1 + (2*modifier);
                 int x2b = x2 - (2*modifier);
                 if (modifier==-1){x2b++;}

                 mailbox_SetPiece(x1b, y1, start.holding);
                 pieceList_SetXY(start.holding.ID, x1b, y1);
                 mailbox_EmptySpace(x1, y1);

                 mailbox_SetPiece(x2b, y2, end.holding);
                 pieceList_SetXY(end.holding.ID, x2b, y2);
                 mailbox_EmptySpace(x2, y2);
                 break;
             default:
                 if (end.holding!=null){pieceList_EmptySpace(end.holding.ID);}
                 mailbox_SetPiece(x2, y2, start.holding);
                 pieceList_SetXY(start.holding.ID, x2, y2);
                 mailbox_EmptySpace(x1, y1);
                 break;
         }

         if (moveType>=3 && moveType<=6){
             switch (moveType) {
                 case 4:
                     promotePawn(end, ChessType.KNIGHT);
                     break;
                 case 5:
                     promotePawn(end, ChessType.ROOK);
                     break;
                 case 6:
                     promotePawn(end, ChessType.BISHOP);
                     break;
                 default:
                     promotePawn(end, ChessType.QUEEN);
                     break;
             } //In app, add option to choose between knight or queen
         }


         if (!isWhite) {n_moves++;} //Move counter increments each black move
         expectedWhiteTurn = !expectedWhiteTurn; //Flip turn indicator
         return returnVal;
    }

    /**
     * See other implementation of method for description
     * @see #makeMove(int, int, int, int, int)
     * @param p1 Start {@link Point}
     * @param p2 End  {@link Point}
     * @param moveType Integer corresponding to selected {@link Move#moveType move type}
     * @return String corresponding to the colour and type of the taken piece if applicable (e.g. WPAWN)
     */
    public String makeMove(Point p1, Point p2, int moveType){
        return makeMove(p1.x, p1.y, p2.x, p2.y, moveType);
    }

    /**
     * See other implementation of method for description
     * @see #makeMove(int, int, int, int, int)
     * @param m {@link Move} object representing the move to be made
     * @return String corresponding to the colour and type of the taken piece if applicable (e.g. WPAWN)
     */
    public String makeMove(Move m){
        return makeMove(m.start, m.end, m.moveType);
    }

    /**
     * Checks a given move is legal; it does not leave the moving colour's king in check
     * <br>
     * Creates a copy of current board to test upon
     * @param m {@link Move} to be checked
     * @return boolean corresponding to whether a move is legal
     */
    public boolean checkMoveLegal(Move m){
        if (m.start==null || m.end==null || (m.end.holding!=null && m.end.holding.type==ChessType.KING)) {return false;}
        boolean isWhite = m.start.holding.isWhite();
        Board testBoard = new Board(this);
        testBoard.makeMove(m);
        return !testBoard.isChecked(isWhite);
    }

    /**
     * Promotes piece at target location to specified type
     * <br>
     * Can be actually be used to modify the type of any piece
     * @param p {@link Point} on the board holding the target piece
     * @param t {@link ChessType Type} to promote to
     */
    private void promotePawn(Point p, ChessType t){
        mailbox_Get(p.x, p.y).holding.type = t;
        pieceList_SetType(p.holding.ID, t);
    }


    /**
     * Checks whether a king of specified colour is currently checked
     * @param isWhite Boolean indicating whether to check the white or black king
     * @return Boolean indicating whether specified king is checked
     */
    public boolean isChecked(boolean isWhite){
        Optional<Piece> k = pieceList.stream().filter(x->x!=null && x.type==ChessType.KING && x.isWhite()==isWhite).limit(1).findFirst();
        if (k.isEmpty()) {return true;}
        Piece king = k.get();

        List<Piece> diagonalChecks = new ArrayList<>();
        for (Piece p : pieceList) {
            if (p!=null && p.isWhite()!=isWhite && (p.type==ChessType.QUEEN || p.type==ChessType.BISHOP)) {
                diagonalChecks.add(p);
            }
        }

        for (Piece p : diagonalChecks){
            if ((p.x+p.y)%2 != (king.x+king.y)%2) {continue;} //can only be taken diagonally if on same colour square
            if (Math.abs(p.x- king.x) != Math.abs(p.y- king.y)){continue;} //Must be on same diagonal to take

            int xMod = (p.x < king.x) ? 1 : -1;
            int yMod = (p.y < king.y) ? 1 : -1;
            boolean checked = true;
            for (int i=1; i<Math.abs(p.x-king.x); i++){
                if (mailbox_Get((p.x+(i*xMod)), (p.y+(i*yMod))).blocking()){
                    checked = false;
                    break;
                }
            }
            if (checked) {return true;}
        }


        List<Piece> horizontalChecks = new ArrayList<>();
        for (Piece p : pieceList) {
            if (p!=null && p.isWhite()!=isWhite && (p.type==ChessType.QUEEN || p.type==ChessType.ROOK)) {
                horizontalChecks.add(p);
            }
        }
        for (Piece p : horizontalChecks){
            if (p.y == king.y) { //can only be taken horizontally if on same row
                    int xMod = (p.x < king.x) ? 1 : -1;
                    boolean checked = true;
                    for (int i=1; i<Math.abs(p.x-king.x); i++){
                        if (mailbox_Get((p.x+(i*xMod)), (p.y)).blocking()){
                            checked = false;
                            break;
                        }
                    }
                    if (checked) {return true;}
            }
            if (p.x == king.x) { //can only be taken vertically if on same column
                int yMod = (p.y < king.y) ? 1 : -1;
                boolean checked = true;
                for (int i=1; i<Math.abs(p.y-king.y); i++){
                    if (mailbox_Get((p.x), (p.y+(i*yMod))).blocking()){
                        checked = false;
                        break;
                    }
                }
                if (checked) {return true;}
            }
        }

        //Knight Checking
        int[][] toCheck = new int[][] {
                {-2, 1}, {-1, 2},
                {1, 2}, {2, 1},
                {-2, -1}, {-1, -2},
                {1, -2}, {2, -1}
        };

        for (int[] vector : toCheck){
            Point checking = mailbox_Get(king.x+vector[0], king.y+vector[1]);
            if (checking==null) {continue;}
            if (checking.holding==null) {continue;}
            if ((vector[0]+vector[1])%2 == (king.x+king.y)%2) {continue;} //Pieces must be on different coloured tiles
            if (checking.holding.type==ChessType.KNIGHT && checking.holding.isWhite()!=isWhite){
                return true;
            }
        }

        //Pawn Checking
        int mod = (isWhite) ? 1 : -1;
        toCheck = new int[][] {{-1, mod}, {1, mod}};

        for (int[] vector : toCheck){
            Point checking = mailbox_Get(king.x+vector[0], king.y+vector[1]);
            if (checking==null) {continue;}
            if (checking.holding==null) {continue;}
            if (checking.holding.type==ChessType.PAWN && checking.holding.isWhite()!=isWhite){
                return true;
            }
        }

        return false;
    }


    /**
     * Initialises board to starting state:
     * <table style="border: 1px solid; border-collapse: collapse;">
     *   <tr>
     *     <td>B Rook</td> <td>B Knight</td> <td>B Bishop</td> <td>B Queen</td> <td>B King</td> <td>B Bishop</td> <td>B Knight</td> <td>B Rook</td>
     *   </tr>
     *   <tr></tr><td>B Pawn</td> <td>B Pawn</td> <td>B Pawn</td> <td>B Pawn</td> <td>B Pawn</td> <td>B Pawn</td> <td>B Pawn</td> <td>B Pawn</td></tr>
     *   <tr></tr>
     *   <tr></tr>
     *   <tr></tr>
     *   <tr></tr>
     *   <tr><tr></tr><td>W Pawn</td> <td>W Pawn</td> <td>W Pawn</td> <td>W Pawn</td> <td>W Pawn</td> <td>W Pawn</td> <td>W Pawn</td> <td>W Pawn</td></tr></tr>
     *   <tr>
     *     <td>W Rook</td> <td>W Knight</td> <td>W Bishop</td> <td>W Queen</td> <td>W King</td> <td>W Bishop</td> <td>W Knight</td> <td>W Rook</td>
     *   </tr>
     * </table>
     */
    public void init_Board(){
        n_moves = 0;
        n_half_moves = 0;
        expectedWhiteTurn = true;

        passant = null;
        castlingTracker = new boolean[]{true, true, true, true};

        //Clear board
        for (int y=0; y<8; y++){
            for (int x=0; x<8; x++){
                int index = x + (8*y);
                mailbox.set(index, new Point(x, y));
            }
        }

        //Kings
        pieceList_Set(0, new Piece(0, 4, 0, ChessType.KING)); mailbox_SetPiece(pieceList_Get(0));
        pieceList_Set(16, new Piece(16, 4, 7, ChessType.KING)); mailbox_SetPiece(pieceList_Get(16));

        //Queens
        pieceList_Set(1, new Piece(1, 3, 0, ChessType.QUEEN)); mailbox_SetPiece(pieceList_Get(1));
        pieceList_Set(17, new Piece(17, 3, 7, ChessType.QUEEN)); mailbox_SetPiece(pieceList_Get(17));

        //Bishops
        pieceList_Set(2, new Piece(2, 2, 0, ChessType.BISHOP)); mailbox_SetPiece(pieceList_Get(2));
        pieceList_Set(3, new Piece(3, 5, 0, ChessType.BISHOP)); mailbox_SetPiece(pieceList_Get(3));
        pieceList_Set(18, new Piece(18, 2, 7, ChessType.BISHOP)); mailbox_SetPiece(pieceList_Get(18));
        pieceList_Set(19, new Piece(19, 5, 7, ChessType.BISHOP)); mailbox_SetPiece(pieceList_Get(19));

        //Knights
        pieceList_Set(4, new Piece(4, 1, 0, ChessType.KNIGHT)); mailbox_SetPiece(pieceList_Get(4));
        pieceList_Set(5, new Piece(5, 6, 0, ChessType.KNIGHT)); mailbox_SetPiece(pieceList_Get(5));
        pieceList_Set(20, new Piece(20, 1, 7, ChessType.KNIGHT)); mailbox_SetPiece(pieceList_Get(20));
        pieceList_Set(21, new Piece(21, 6, 7, ChessType.KNIGHT)); mailbox_SetPiece(pieceList_Get(21));

        //Rooks
        pieceList_Set(6, new Piece(6, 0, 0, ChessType.ROOK)); mailbox_SetPiece(pieceList_Get(6));
        pieceList_Set(7, new Piece(7, 7, 0, ChessType.ROOK)); mailbox_SetPiece(pieceList_Get(7));
        pieceList_Set(22, new Piece(22, 0, 7, ChessType.ROOK)); mailbox_SetPiece(pieceList_Get(22));
        pieceList_Set(23, new Piece(23, 7, 7, ChessType.ROOK)); mailbox_SetPiece(pieceList_Get(23));

        //Pawns
        for (int x=8; x<16; x++){pieceList_Set(x, new Piece(x, x-8, 1, ChessType.PAWN)); mailbox_SetPiece(pieceList_Get(x));}
        for (int x=24; x<32; x++){pieceList_Set(x, new Piece(x, x-24, 6, ChessType.PAWN)); mailbox_SetPiece(pieceList_Get(x));}
    }


    /**
     * Converts the current state of the {@link Board} into a FEN string representation.
     * <br>
     * FEN strings can be split into six sections:
     * <ul>
     *     <li>Board Layout; black pieces lowercase, white pieces uppercase, each row separated by '/'</li>
     *     <li>Current turn (white/black)</li>
     *     <li>Castling tracker (kingside, queenside for each colour)</li>
     *     <li>Passant tracker; placeholder location and target square</li>
     *     <li>Half-move counter</li>
     *     <li>Move counter, only incremented after black move</li>
     * </ul>
     * <br>
     * <i>
     * e.g.
     * {@code "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w kqKQ - 0 0"}
     * </i>
     * @return String representing the current state of the board
     */
    public String toFEN() {
        StringBuilder s = new StringBuilder();

        //Top to bottom, left to right piece positions
        //Numbers indicate how many empty spaces, forward slashes indicate new lines
        int counter = 0;
        for (int y=7; y>=0; y--) {
            for (int x = 0; x < 8; x++) {
                int i = (8*y)+x;
                Point p = mailbox.get(i);
                if (p.holding == null || p.holding.type == ChessType.PASSANT) {
                    counter++;
                } else {
                    char c = 'p';
                    switch (p.holding.type) {
                        case KING:
                            c = 'k';
                            break;
                        case QUEEN:
                            c = 'q';
                            break;
                        case ROOK:
                            c = 'r';
                            break;
                        case BISHOP:
                            c = 'b';
                            break;
                        case KNIGHT:
                            c = 'n';
                            break;
                    }
                    if (p.holding.isWhite()) {
                        c = Character.toUpperCase(c);
                    }
                    if (counter != 0) {
                        s.append(counter);
                        counter = 0;
                    }
                    s.append(c);
                }
                if (p.x == 7) {
                    if (counter != 0) {
                        s.append(counter);
                        counter = 0;
                    }
                    s.append("/");
                }
            }
        }
        s.setLength(s.length()-1);
        if (s.toString().split("/").length < 8) {throw new RuntimeException("WTF Happened here");}
        s.append(' ');

        //Which side's turn?
        s.append((expectedWhiteTurn) ? 'w' : 'b');
        s.append(' ');

        //Castling legality - if neither, use '-', else K/Q side (case determines colour)
        if (castlingTracker[0]) {s.append('k');}
        if (castlingTracker[1]) {s.append('q');}
        if (castlingTracker[2]) {s.append('K');}
        if (castlingTracker[3]) {s.append('Q');}
        if (!(castlingTracker[0] && castlingTracker[1] && castlingTracker[2] && castlingTracker[3])) {s.append('-');}
        s.append(' ');

        //En-passant + target square, if NA, use '-'
        if (passant!=null) {
            s.append(passant.x).append(':').append(passant.y);
        } else {
            s.append('-');
        }
        s.append(' ');

        //Half-move counter - reset upon any capture or pawn move, increment otherwise
        s.append(n_half_moves);
        s.append(' ');

        //Overall move counter - start at 1, increment after black move
        s.append(n_moves);

        return s.toString();
    }


    /**
     * Converts current state of the board to a string for text-based display
     * @return String for text-based display of board
     */
    @Override
    public String toString(){
        StringBuilder out = new StringBuilder();
        for (int y=7; y>=0; y--){
            out.append((y + 1)).append(" |  ");
            for (int x=0; x<8; x++){
                int index = x + (8*y);
                Piece val = null;
                if (mailbox.get(index).holding!=null) {
                    val = mailbox.get(index).holding;
                }
                String entry = "NULL";
                if (val!=null){entry= val.toString();}
                while (entry.length()<10){entry+=" ";}
                out.append(entry);
            }
            if (y!=0){
                out.append("\n  |\n  |\n");}
        }
        out.append("\n\n    ");
        for (int i=0; i<8; i++){
            out.append("----").append(i + 1).append("----");}
        return out.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Board)) return false;
        Board board = (Board) o;
        return expectedWhiteTurn == board.expectedWhiteTurn && n_moves == board.n_moves && n_half_moves == board.n_half_moves && Objects.equals(mailbox, board.mailbox) && Objects.equals(passant, board.passant) && Objects.deepEquals(castlingTracker, board.castlingTracker);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pieceList, mailbox, passant.hashCode());
    }
}
