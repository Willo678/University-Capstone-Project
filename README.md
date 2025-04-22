# Build and Setup

## Prerequisites

- Java Development Kit (JDK): Minimum version 17
- Android Studio: Minimum version Meerkat
- Gradle: Minimum version 8.8.0

## Setup

1.	Clone the repository from CSEE Gitlab
2.	Open the project in ‘code’ folder with Android Studio
3.	Gradle Sync

## Run 

1. Either connect a device, or enter device manager and add at least one new device
    - Note that two devices are required for multiplayer
2. Select devices to launch app on
    - Note that the minimum SDK is 35
3.	Click the “Run” button, or select "Run" -> "Run App"



# Project Structure

## Directory Layout
```
code/
    app/
        src/
            main/
                java/com/multidevicechessapp/
                    engine
                    game
                    util
                    base
                    MainActivity.java
                res/
                AndroidManifest.xml
            test/
            androidTest/
        build.gradle.kts
    build.gradle.kts
    settings.gradle.kts
    gradlew
```

## Key Components

- MainActivity.java: Main activity, acts as entry point for app
- base: Contains base classes extended by all activities
- engine: Contains no activities, instead contains backend classes responsible for chess engine
    - Board representation and evaluation
    - Move generation
    - Artificial Opponent
- game: Contains activities related to the app’s game playing functionality
    - Base class that all game modes extend
    - Various gamemodes (e.g. vs AI, Bluetooth-based multiplayer)
    - Sub-package responsible for negotiating Bluetooth connections
- util: Contains utility classes and helper functions
    - ResourceHandler class
    - Settings related components (Activity, View, etc.)
- res: Application resources
- test / androidTest: Contains Test cases


# Code Walkthrough

## com.multidevicechessapp:

The root package. Contains ‘MainActivity.java’ and all other packages.

### Classes

#### MainActivity 

Homescreen Activity for the application, allows for user to select game mode and ensures Bluetooth permissions for Multiplayer mode.
    
    Inherits:	‘AppCompatActivity’ See Android Documentation
    Leads to:	util.SettingsActivity’, ‘game.game_AI’, ‘game.game_passandplay’, ‘game.multiplayerConnector.bluetoothConnectionActivity’

##### Fields:

| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- |
| | | |


##### Methods:

| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
| protected void | onCreate(Bundle savedInstanceState) | Sets button listeners for visiting other Activities and creates settings wheel object |
| private void | requestBluetoothPermissions() | Called upon selecting multiplayer option - requests Bluetooth permissions from the user |
| public void | onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) | Handles the result of requesting Bluetooth permissions from the user - displays appropriate message if denied or device does not support the feature |



### Packages

- Base – Contains the base classes used for all activities
- Engine – Contains the backend classes responsible for the Chess engine
- Game – Contains classes relevant to the 'game playing' features of the app 
    - Game.multiplayerConnector – Contains classes related to negotiating Bluetooth connections for multiplayer
- Util – Contains utility classes; resource handling and Settings







## Base:

Contains the base classes used for all activities

### Classes

#### BaseActivity 

Base class for all activities within the app.
    
    Inherits:	‘AppCompatActivity’	See Android Documentation


##### Fields:

| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
 | protected static String | logTag | String to be used as the tag whilst logging - should be overridden for each activity | 
 | private final SharedPreferences.OnSharedPreferenceChange | preferenceChangeListener | Listener that triggers whenever SharedPreferences is updated, calls updateOptions() and recreates Activity | 

##### Methods:

| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | protected void | onCreate(Bundle savedInstanceState) | Default onCreate method for all activities; updates options then registers preferenceChangeListener | 
 | protected void | showAlertDialog(String title, String message) | Helper method; shows an AlertDialog with a given title and message | 
 | protected boolean | isBluetoothEnabled() | Helper method: checks whether Bluetooth permissions have been enabled | 
 | private void | updateOptions() | Called upon SharedPreferences update, performs the following: Gets and sets new value of Theme Gets + Sets new value of ResourceHandler.drawBorders | 





#### BaseApplication

Base Application class for the app. Tracks information for multiplayer regarding Bluetooth.

    Inherits:	‘Application’	See Android Documentation


##### Fields:

| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
 | static boolean | isHost | Whether Hosting the multiplayer session or connecting | 
 | private static BluetoothSocket | btSocket | Stores negotiated Bluetooth connection | 


##### Methods:

| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | static BluetoothSocket | getBtConnection() | Synchronised Getter for btSocket | 
 | static void | setBtConnection(BluetoothSocket socket) | Synchronised Setter for btSocket | 







## Engine:

Contains the backend classes responsible for the Chess engine

### Classes


#### ChessType 

An ENUM object which stores possible piece types

| Constant | Description |
| :------- | :---------- |
 | PASSANT | Left in place after a PAWN moves two spaces in its initial move. Removed the next turn. If an opposing pawn takes this piece, then it counts as taking the pawn which moved two spaces previously |
 | PAWN | Can move forward one point at a time, except on first move where one can choose to move forward two instead. Can only take ahead one space, on the left and right. Upon reaching the opposite end of the board, can be promoted to non-king piece of choice. Note that if choosing to move two places at the first move, can still be taken as normal (see En-Passant rule) | 
 | ROOK | Can move vertically or horizontally any number of places, cannot move through pieces. Takes by moving upon opposing piece. If both the KING and this piece are unmoved, can perform a maneuver known as Castling; the king moves two places towards the rook, then the rook moves to the space next to the king on the opposite side | 
 | KNIGHT | Can move two spaces horizontally then one vertically, or two vertically then one horizontally. Takes by moving upon opposing pieces. | 
 | BISHOP | Can move diagonally any number of places, cannot move through pieces Takes by moving upon opposing piece | 
 | QUEEN | Can move cardinally or diagonally any number of places, cannot move through pieces. Takes by moving upon opposing piece. | 
 | KING | Can move cardinally or diagonally a single place, cannot move through pieces Takes by moving upon opposing piece. Together with the ROOK, can perform a maneuver known as Castling Must not end a turn in 'check'; under threat by an opponent's piece. If a player has no valid moves which keep their king out of check, this is known as 'checkmate', and that player loses | 





####	Piece

Represents a piece within a chessboard. Implements Serializable.

##### Fields:

| Modifier and Type | Field | Description |
| :---------------- | :---- | :---------- |
 | protected int | ID | ID of piece, value corresponds to different colours: 0-15 correspond to white pieces, 16-31 correspond to black pieces, -1 and 32 correspond to passant. | 
 | Protected ChessType | type | Type of piece | 
 | protected int | x | X-coordinate of piece . Must be within range 0-7 | 
 | protected int | y | Y-coordinate of piece . Must be within range 0-7 | 


##### Methods:

| Modifier and Type | Method | Description |
| :---------------- | :----- | :---------- |
 | Constructor | Piece(int ID, int x, int y, ChessType type) | Constructs a new Piece object according to provided parameters | 
 | Constructor | Piece(Piece p) | Copy constructor . Performs a deep copy of the provided Piece instance | 
 | boolean | isWhite() | Helper method for determining whether current piece is White . Checks to see if ID less than 16 | 
 | void | setXY(int x, int y) | Sets X&Y values | 
 | String | toString() | Returns a string representation of the object | 
 | boolean | Equals(Object o) | Indicates whether some object is “equal” to this one | 






#### Point

Represents a point within a chess board Contains fields such as 'x', 'y', and 'holding' along with corresponding helper methods. Implements Serializable.


##### Fields:

| Modifier and Type | Field | Description |
| :---------------- | :---- | :---------- |
 | Piece | holding | The Piece held at this point (may be null) | 
 | int | x | X-coordinate of piece . Must be within range 0-7 | 
 | int | y | Y-coordinate of piece . Must be within range 0-7 | 


##### Methods:

| Modifier and Type | Method | Description |
| :---------------- | :----- | :---------- |
 | Constructor | Point(int x, int y) | Constructor for an empty point | 
 | Constructor | Point(int x, int y, Piece holding) | Constructor for a non-empty point | 
 | Constructor | Point(Point p) | Copy constructor. Performs a deep copy of the provided piece instance. | 
 | boolean | blocking() | Helper method, indicates whether this point would block a piece from travelling past | 
 | boolean | canMoveTo(boolean onWhiteTeam) | Helper method, indicates whether a given colour’s piece could move to this point. (includes taking) | 
 | boolean | canTake(boolean onWhiteTeam) | Helper method, indicates whether a given colour could take a piece at this point. Returns false if empty. | 
 | boolean | holding(ChessType type) | Helper method, indicates whether this point is holding a piece of specified type | 
 | boolean | holding(ChessType type, boolean isWhite) | Helper method, indicates whether this point is holding a piece of specified type and colour | 
 | void | setType(ChessType t) | Sets the type of the Piece currently held at this point. If not currently holding a piece, creates a new piece with ID -1 of the target type | 
 | boolean | Equals(Object obj) | Equals method, only compares coordinates | 
 | String | print() | Prints a representation of this Point for text-based displays | 
 | String | printPiece() | Prints a representation of the held Piece at this Point for text-based displays | 






#### Board

Represents the chessboard used within the Chess App  
Handles operations including: making Moves, checking for check, and FEN string import/exporting


##### Fields:

| Modifier and Type | Field | Description |
| :---------------- | :---- | :---------- |
 | int | n_moves | Tracks number of moves over the course of a game. Only increments after each black move. | 
 | int | n_half_moves | Tracks number of half-moves over the course of a game. Half moves are defined as moves where no piece is taken or pawn moved. | 
 | boolean | expectedWhiteTurn | Tracks expected move colour per move | 
 | protected List<Point> | mailbox | Stores the chess board in list form; every eight elements corresponds to a different row. e.g. 0-7 first row, 8-15 second row, etc. | 
 | protected List<Piece> | pieceList | Stores a 32-element list of each piece currently active on the board. Taken pieces are set to null. | 
 | protected piece | passant | Stores the passant piece if applicable | 
 | protected boolean[] | castlingTracker | Boolean array corresponding to still available castling moves (kqKQ in FEN) | 


##### Methods:
| Modifier and Type | Method | Description |
| :---------------- | :----- | :---------- |
 | Constructor | Board() | Default constructor for the Board class. Initialises mailbox with empty Point objects with correct X&Y coords and pieceList with null values. Use ‘init_Board()’ for a board with standard starting state. | 
 | Constructor | Board(String FEN) | Constructs a new Board instance based upon a provided FEN string. FEN strings can be split into six sections: 1) Board Layout; black pieces lowercase, white pieces uppercase, each row separated by '/' 2) Current turn (white/black) 3) Castling tracker (kingside, queenside for each colour) 4) Passant tracker; placeholder location and target square 5) Half-move counter 6) Move counter, only incremented after black move e.g. "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w kqKQ - 0 0" | 
 | Constructor | Board(Board b) | Copy constructor, performs a deep copy of the provided Board instance. | 
 | void | init_Board() | Initialises board to starting state | 
 | boolean | isChecked (boolean isWhite) | Checks whether a king of specified colour is currently checked | 
 | void | mailbox_EmptySpace (int x, int y) | Empties the Point at the given coordinates within the mailbox | 
 | Point | mailbox_Get (int x, int y) | Gets the Point stored at the given location on the chessboard | 
 | void | mailbox_SetPiece (int x, int y, Piece p) (Piece p) | Sets the specified location's value of the mailbox. Will either correct or infer the X&Y-coordinates of the 'p' parameter |
 | void | pieceList_EmptySpace(int index) | Empties the specified index of the pieceList | 
 | void | pieceList_Get (int index) | Gets the Piece at the specified index of the pieceList | 
 | void | pieceList_Set (int index, Piece p) | Sets the Piece at the specified index within the pieceList | 
 | void | pieceList_SetType (int index, Piece p) | Sets the type of the Piece at the specified index within the pieceList | 
 | void | pieceList_SetType (int index, int x, int y) | Sets the X&Y coordinate of the Piece at the specified index within the pieceList | 
 | String | makeMove (int x1, int y1, int x2, int y2, int moveType) (Move m) (Point p1, Point p2, int moveType) | Makes a given move, handling cases relating to type of move (e.g. promotion, castling, etc.). Affects Castling tracking, move and half-move counting, passant, pieceList and mailbox | 
 | String | toFEN() | Converts the current state of the Board into a FEN string representation | 
 | String | toString() | Converts current state of the board to a string for text-based display | 
 | private void | promotePawn(Point p, ChessType t) | Promotes piece at target location to specified type. | 
 
 
 
 
 
#### Move

Represents a move within chess. Stores information including start and end coordinates, and type of move


##### Fields:

| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
 | Point | start | Start Point of the move | 
 | Point | end | Start Point of the move | 
 | int | moveType | Values correspond to moves of type: 0 = normal, 1 = passant, 2 = castling, 3-6 = Promotion (Queen, Knight, Rook, Bishop respectively) | 

##### Methods:
| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | Constructor | Move (Point p1, Point p2) | Constructs a new instance of normal move type | 
 | Constructor | Move (Point p1, Point p2, int type) | Constructs a new instance of provided move type | 
 | String | print() | Used for printing the start and end of a move for a text-based display | 
 | boolean | equals(Object obj) | Overridden to return True if ‘end’ is the same | 


#### MoveGenerator

Class used to generate possible moves. Methods include: 
- Generating legal moves for given point
- getAllPossibleLegalMoves(Board, boolean) Generating all legal moves for given colour}
- Generating defensive moves for given point / colour

##### Methods:
| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | static ArrayList<Move> | getAllLegalDefendingMoves (Board b, boolean isWhite) | Gets all moves which would defend a friendly piece and not leave the king in check | 
 | static ArrayList<Move> | getAllLegalDefendingMoves (String b, boolean isWhite) | Gets all moves which would defend a friendly piece and not leave the king in check | 
 | static ArrayList<Move> | getAllPossibleLegalMoves (String b, boolean isWhite) | Gets all possible legal moves for a specific colour, given a FEN string. Legal moves are those which are semi-legal and do not leave the current player's king in check | 
 | static ArrayList<Move> | getPossibleLegalDefence (Board b, int x, int y) | Gets all possible moves which defend a piece of the same colour | 
 | static ArrayList<Move> | getPossibleLegalMoves (Board b, int x, int y) | Gets all possible legal moves for a given board and set of coordinates | 
 | static ArrayList<Move> | getPossibleMoves (Board b, int x, int y, boolean findDefence) | Gets all possible semi-legal moves starting from a given coordinate on the board. Semi-legal moves do not validate whether a king is left in check after making such a move | 
 | static ArrayList<Move> | getPossibleMoves (String b, int x, int y, boolean findDefence) | Gets all possible semi-legal moves starting from a given coordinate from a FEN string representation. Semi-legal moves do not validate whether a king is left in check after making such a move | 
 | static ArrayList<Move> | getAllPossibleLegalMoves (Board b, boolean isWhite) | Gets all possible legal moves for a specific colour, given a board object. Legal moves are those which are semi-legal and do not leave the current player's king in check | 
 | private static Move[] | canCastle (Board b, Point p) | Checks whether a king is able to perform castling. | 
 | private static Point | canMoveToSpace (Board b, int x, int y, boolean isWhite) | Checks whether given colour could move to the provided point on the board | 
 | private static Point | canMoveToSpace (Board b, Point p, boolean isWhite) | Checks whether given colour could move to the provided point on the board | 
 | private static ArrayList<Move> | heckVectors (Board b, Point p, int[][] toCheck) | Checks each point along multiple vectors, originating from the provided Point | 
 | private static boolean | couldPromote (Point p) | Helper method for Pawns, which detects whether a pawn has reached the opposite side of the board and is eligible for promotion | 
 | private static boolean | isCheckMated (Board b, boolean isWhite) | Simple helper method which checks whether a specific colour is checkmated. Checkmate means that a side can make no move which does not leave their king in check.  | 
 | private static ArrayList<Move> | getAllKingMoves(Board b, Point p) | Gets all possible semi-legal moves a king piece could make at the given point. Semi-legal moves do not validate whether a king is left in check after making such a move. | 
 | private static ArrayList<Move> | getAllQueenMoves (Board b, Point p) | Gets all possible semi-legal moves a queen piece could make at the given point. Semi-legal moves do not validate whether a king is left in check after making such a move. | 
 | private static ArrayList<Move> | getAllRookMoves (Board b, Point p) | Gets all possible semi-legal moves a rook piece could make at the given point. Semi-legal moves do not validate whether a king is left in check after making such a move. | 
 | private static ArrayList<Move> | getAllBishopMoves (Board b, Point p) | Gets all possible semi-legal moves a bishop piece could make at the given point. Semi-legal moves do not validate whether a king is left in check after making such a move. | 
 | private static ArrayList<Move> | getAllKnightMoves (Board b, Point p) | Gets all possible semi-legal moves a knight piece could make at the given point. Semi-legal moves do not validate whether a king is left in check after making such a move. | 
 | private static ArrayList<Move> | getDefendingPawnMoves (Board b, Point p) | Gets all possible defending moves a pawn piece could make at the given point. Defending moves are moves which cannot be made, but target a point occupied by a friendly piece. | 
 | private static ArrayList<Move> | getLegalPawnMoves (Board b, Point p) | Gets all possible legal moves a pawn piece could make at the given point. Legal moves are those which are semi-legal and do not leave the player's king in check | 






#### Evaluator

Class containing static methods used for evaluating the state of a Board or value of a Move


##### Fields:

| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
 | static Map<ChessType,Integer> | pieceScores | Stores a mapping of ChessType to values, reflecting how 'valuable' each type of piece is | 
 | static double | materialWeight | How the score returned from evaluateMaterial(Board) is weighed in final calculation | 
 | static double | mobilityWeight | How the score returned from evaluateMaterial(Board) is weighed in final calculation | 
 | static double | riskWeight | How the score returned from evaluateMobility(Board) is weighed in final calculation | 
 | static double | defenceWeight | How the score returned from evaluateDefence(Board b) is weighed in final calculation | 
 | static double | kingWeight | How the score returned from evaluateKings(Board) is weighed in final calculation | 
 | static double | queenWeight | How the score returned from evaluateQueens(Board) is weighed in final calculation | 
 | static double | rookWeight | How the score returned from evaluateRooks(Board) is weighed in final calculation | 
 | static double | knightWeight | How the score returned from evaluateKnights(Board) is weighed in final calculation | 
 | static double | bishopWeight | How the score returned from evaluateBishops(Board b) is weighed in final calculation | 
 | static double | pawnWeight | How the score returned from evaluatePawns(Board) is weighed in final calculation | 
 | private static ArrayList<Point> | bDefending	Stores each point known to be defended by Black | 
 | private static ArrayList<Point> | wDefending	Stores each point known to be defended by White | 


##### Methods:

| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | static float | EvaluateBoard (Board b) | Evaluates the state of game from a Board object. Calls each respective method for different aspects of evaluation, weighs them, and sums the result. Positive results are in White’s favour. | 
 | static float | EvaluateBoard (String fen) | See ‘EvaluateBoard(Board b)’ | 
 | static float | EvaluateMove (Board board, Move m) | Evaluates benefit a given Move brings, by comparing the evaluation of the Board before and after a move. Result is positive irrespective of colour. | 
 | static float | EvaluateMove (String board, Move m) | See ‘EvaluateMove(Board board, Move m)’ | 
 | private static int | evaluateMaterial (Board b) | Evaluates the state of a Board in terms of material | 
 | private static int | evaluateMobility(Board b) | Evaluates the state of a Board in terms of mobility | 
 | private static int | evaluateRisk(Board b) | Evaluates the state of a Board in terms of risk | 
 | private static int | evaluateDefence(Board b) | Evaluates the state of a Board in terms of defence | 
 | private static int | evaluateKings(Board b) | Evaluates the state of a Board in terms of King structure | 
 | private static int | evaluateQueens(Board b) | Evaluates the state of a Board in terms of Queen structure | 
 | private static int | evaluateRooks(Board b) | Evaluates the state of a Board in terms of Rook structure | 
 | private static int | evaluateKnights(Board b) | Evaluates the state of a Board in terms of Knight structure | 
 | private static int | evaluateBishops(Board b) | Evaluates the state of a Board in terms of Bishop structure | 
 | private static int | evaluatePawns(Board b) | Evaluates the state of a Board in terms of Pawn structure | 


#### ArtificialOpponent

Aims to generate optimal moves given Board states, exploring the search space of possible moves using minimax and alpha-beta pruning


##### Fields:

| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
 | int | btSocket | Limits maximum search depth | 
 | private boolean | playingAsWhite	isHost | Tracks whether playing as White or Black | 
 | private List<Pair> | rootsChildrenScores | A list of pairs for each initial available move and resulting scores | 


##### Methods:

| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | Constructor | ArtificalOpponent() | Default constructor, sets maxDepth to 5 | 
 | Constructor | ArtificalOpponent (int maxDepth) | Alternate constructor, takes provided maxDepth | 
 | Move | search (String b) | Begins exploring a search space based upon available moves of a given Board state; calls minimax then returns best move | 
 | private Move | getBestMove() | Finds the Pair within rootsChildrenScores with the best score | 
 | private float | minimax() | Minimax algorithm, implements alpha-beta pruning. Explores the search tree recursively: Recurses on each possible move for the current turn, returning the best score; maximises if AI's turn, minimises if opponent's turn | 

##### Internal Classes:

######	Pair

Internal helper class, stores a [Move:score] pair










## Util:

Contains utility classes relating to resource handling and user settings configuration

### Classes

#### ResourceHandler

Helper class, contains static methods used to get appropriate resources depending on context and app settings

##### Fields:
| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
 | static boolean | drawBorders | Tracks whether to use borders for contrast against background | 

##### Methods:
| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | static MediaPlayer | getMoveSound (Context context) | Gets appropriate audio resource for MAKEMOVE event | 
 | static int | getPieceImage (ChessType type, boolean isWhite) | Gets appropriate image resource for a piece of given chess type and colour | 
 | private static int | getBorderPieceImage (ChessType type, boolean isWhite) | Handles fetching Piece image resources with no border | 
 | private static int | getNoBorderPieceImage (ChessType type, boolean isWhite) | Handles fetching Piece image resources with no border | 


#### SettingsActivity

Activity for the app settings page, features a back button and ‘SettingsActivity.SettingsFragment’

    Inherits:	‘BaseApplication’

    Leads to:	

##### Fields:

| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
 | static boolean | drawBorders | Tracks whether to use borders for contrast against background | 


##### Methods:

| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | protected void | onCreate(Bundle savedInstanceState) | Begins the SettingsActivity.SettingsFragment and creates a back button to return from this activity | 


##### Internal Classes:

###### SettingsFragment

Fragment responsible for displaying available options stored in ‘res/xml/root_preferences’ to the user and allowing configuration.

    Inherits:	‘androidx.preference.PreferenceFragmentCompat	See Android Documentation


###### SettingsWheelView

A view that acts as entry to SettingsActivity. Upon creating a new instance, will automatically set its image to the settings icon and place itself in the top right of the parent activity.

    Inherits:	‘androidx.appcompat.widget.AppCompatImageButton’	See Android Documentation

    Leads to:	SettingsActivity

##### Fields:
| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
| | | |


##### Methods:
| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | Constructor | SettingsWheelView(Context context) | Constructor, takes context of parent activity and automatically places itself in the top-right corner | 








## Game:

Contains classes relevant to the 'game playing' features of the app

### Classes

#### GameActivity

Abstract base class for all game Activities 
Stores all shared fields and code between the various activities

    Inherits:	‘BaseApplication’

##### Fields:

| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
 | protected int | boardColor | Colour of the board, derived from app theme | 
 | protected ImageView | boardDisplay | Reference to the Board background image displayed on the frontend | 
 | protected Map<Integer,ImageView> | boardPieces | Stores each ImageView used to render Pieces | 
 | protected ImageView | boardSelectionHighlight | Stores the ImageView used to render the currently selected grid location on boardInputEvent(int, int) | 
 | protected int | boardSize | Size of the board in pixels, calculated if firstRun in onWindowFocusChanged(boolean) | 
 | protected int[] | boardXY | Top-left X&Y coordinates of the board, calculated at the same time as boardSize | 
 | protected boolean | firstRun | Tracks whether this is the first run of this activity | 
 | protected Board | internalBoard | The Board object used in the backend of the application | 
 | protected boolean | isWhiteTurn | Whether it is White's turn | 
 | protected Point | move_start | Used during move selection, tracks starting move | 
 | protected ImageView | opponentImage | Reference to ImageView storing opponents profile picture | 
 | protected String[] | opponentInfo | Array of Strings, storing information relating to opponent. | 
 | protected ConstraintLayout | opponentInfoView | Reference to ConstraintLayout storing opponents information | 
 | protected Thread | opponentThread | Reference to thread for handling opponent if applicable | 
 | protected int | pastMoveHighlightColour | Colour of the overlay, used for pastMoveHighlights | 
 | protected ImageView[] | pastMoveHighlights | Stores both ImageViews used to render start and end Points after MakeMove(Move) | 
 | protected boolean | playingAsWhite | Whether the player is playing as White (true) or Black (false) | 
 | protected ArrayList<ImageView> | possibleMoveIcons | Stores each ImageView used to render available Moves | 
 | protected ArrayList<Move> | possibleMoves | Used during move selection, available moves from move_start | 
 | protected boolean | selectingSelf | Used during move selection, whether the player is selecting a piece to move (true), or a destination (false) | 
 | protected ImageView | selfImage | Reference to ImageView storing own profile picture | 
 | protected String[] | selfInfo | Array of Strings, storing information relating to self. | 
 | protected ConstraintLayout | selfInfoView | Reference to ConstraintLayout storing own information | 
 | protected MediaPlayer | sfx_move | Reference to MediaPlayer for playing sfx on MakeMove(Move) | 
 | protected int | squareSize | Size of the board in px, calculated at the same time as boardSize | 
 | protected Map<String, Integer> | takenPieces | Tracks the number of each kind of taken piece; e.g. {"wPAWN":3, "bPAWN":1} | 


##### Methods:
| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | Constructor | onCreate (Bundle savedInstanceState) | Super onCreate method for all game activities, sets fields such as opponentInfoView, boardDisplay, etc. | 
 | void | onWindowFocusChanged (boolean hasFocus) | Detects whether window focus changed. Used to initialise some variables on firstRun, such as boardSize and boardXY. | 
 | boolean | onTouchEvent (MotionEvent event) | Overrides default touch event handling, and calculates whether the input event was within bounds of the boardDisplay. If so, calculates which square of the board said input was on and calls boardInputEvent(int, int) | 
 | protected abstract void | showEndDialogue (boolean whiteWon) | Single parameter abstract version of showEndDialogue(String, String, String). Should be implemented to show an appropriate game end message | 
 | protected void | boardInputEvent (int xSquare, int ySquare) | Responsible for handling input within the board area of the screen. Firstly, selectingSelf is true; allows the user to select a piece owned by themself, then displays available moves and sets selectingSelf to false. Next, allows the user to selecting a move to make and either calls MakeMove(com.multidevicechessapp.engine.Move) or sets selectingSelf to true in the event of an invalid selection | 
 | protected void | displayBoard() | Displays the current state of the internalBoard object graphically from the correct perspective of the user. Called whenever the state of the board is updated. | 
 | protected void | displayMoves() | Displays the list of possibleMoves using possibleMoveIcons | 
 | protected void | MakeMove (Boolean selfOriginating, Move m) | Makes a given Move, updates takenPieces tracker, puts highlighted overlays over start and end position for UX, plays move sfx, checks for victory and draw, and toggles isWhiteTurn | 
 | protected void | MakeMove (Move m) | Makes a given move, always set to be originating from a user | 
 | protected void | onDestroy() | onDestroy method, releases resources and interrupts any running threads | 
 | protected void | onFirstRun() | Method intended to be overridden, for non-shared code that is to be executed on first run | 
 | protected void | showEndDialogue (String title, String msg1, String msg2) | Displays a 'game over' dialogue to the user, with given title and two messages. Upon exiting dialogue, finishes activity. | 
 | protected void | showPromotionDialogue (Move m) | This method is called if a move is to be made in which a Pawn is to be promoted. Displays an overlay to the user, presenting them with options as to which type to promote to. | 
 | protected void | updateInfo() | Responsible for updating player information, setting appropriate profile images (Slightly different behaviour depending on game instance). Calls displayBoard() and updateTurnDisplay() after updating information | 
 | protected void | updateTakenDisplay() | Updates display of taken pieces next to each player's profile | 
 | protected void | updateTurnDisplay() | Updates the turn display indicator to indicate to the user which player's turn it is | 





#### Game_AI

Singleplayer VS AI mode derived from GameActivity

    Inherits:	‘GameActivity’


##### Fields:

| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
 | protected boolean | isAITurn | Tracks whether it is the AI’s turn | 


##### Methods:

| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | protected void | boardInputEvent(int xSquare, int ySquare) | Returns without processing input if playingAsWhite!=isWhiteTurn. See GameActivity. | 
 | protected void | onFirstRun() | Initialises opponentThread, see GameActivity. | 
 | protected void | MakeMove (Boolean selfOriginating, Move m) | Toggles isWhiteTurn. See GameActivity. | 
 | protected void | showEndDialogue (boolean whiteWon) | Shows an appropriate game end message | 


##### Internal Classes:

###### AI_Thread

Internal class responsible for handling ArtificialOpponent.
Whenever it is the AI's turn, generates and explores a search space for the highest-evaluated Move, then makes said move.

Fields:
| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
 | private final ArtificialOpponent | ai | Tracks whether to use borders for contrast against background | 

Methods:
| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | Constructor | AI_Thread() | Default constructor, initialises ArtificialOpponent with search depth of 2 | 
 | Constructor | AI_Thread (int depth) | Alternate constructor, initialises ArtificialOpponent with provided search depth | 
 | static MediaPlayer | getMoveSound (Context context) | Gets appropriate audio resource for MAKEMOVE event | 







#### Game_passandplay

Pass and Play mode derived from GameActivity

    Inherits:	‘GameActivity’

##### Fields:

| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
 | static boolean | drawBorders | Tracks whether to use borders for contrast against background | 


##### Methods:

| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | protected void | onFirstRun() | Contains code to be executed on first run: Unlike super method, ensures that playingAsWhite is set to true. | 
 | protected void | showEndDialogue (Boolean whiteWon) | Shows an appropriate game end message | 


#### Game_Bluetooth
Multiplayer over Bluetooth mode derived from GameActivity.

    Inherits:	‘GameActivity’

##### Fields:

| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
 | BluetoothSocket | socket | Reference to Bluetooth communication socket | 
 | Queue<TransmissionPair> | outgoing | Queue data structure used to pass TransmissionPairs to outgoing thread | 


##### Methods:

| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | protected void | boardInputEvent (int xSquare, int ySquare) | Returns without processing input if playingAsWhite!=isWhiteTurn. See GameActivity. | 
 | protected void | onFirstRun() | Contains code to be executed on first run: Sets socket value, initialises opponentThread, and transmits self-info | 
 | protected void | MakeMove(boolean selfOriginating, Move m) | If move was originated from this device, broadcasts it to opponent. See GameActivity. | 
 | protected void | showEndDialogue (boolean whiteWon) | Shows an appropriate game end message | 
 | protected void | onDestroy() | onDestroy method, releases resources and interrupts any running threads | 


##### Internal Classes:

###### TransmissionPair

Internal helper class, used for passing outgoing command:data pairs to communication threads  
e.g. 
- "MAKEMOVE" : Move
- "INFO” : selfInfo
- "QUIT" : null 

Fields:
| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
 | String | command | Command to be sent through output socket | 
 | Object | payload | Optional payload to be sent through output socket | 


###### btThread

Internal class responsible for handling both inThread and outThread .
Allows the app to send and receive communication simultaneously.
Both threads can easily be modified to broadcast / handle different commands and payloads.
Upon receiving an interrupt, immediately interrupts both child Threads.

Fields:
| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- |
| | | |
		

Methods:
| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | void | run | Starts both inThread and outThread, upon receiving interrupt, halts both threads | 


###### outThread

Internal class responsible for handling outgoing communication, designed with extensibility in mind.  
Always broadcasts the first item in the queue, sending command and then payload if applicable. 
Upon interrupt, broadcasts "QUIT" command. 

Fields:
| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
| | | |
		

Methods:
| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | void | run | Checks ‘outgoing’ queue, if not empty, sends either a command string, then an object as payload (if present) | 

###### inThread

Internal class responsible for handling incoming communication, designed with extensibility in mind.  
Awaits incoming communication, then switch cases behaviour appropriately. 
Handles:  
- INFO command - awaits for expected payload, decodes it, then assigns GameActivity.opponentInfo
- MAKEMOVE command - awaits for expected payload, decodes it, then makes the move
- QUIT command - interrupts, and shows appropriately titled endDialogue
- Unexpected input - ignores and writes a message to the log

Fields:
| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
| | | |
		

Methods:
| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | void | run | Checks ‘outgoing’ queue, if not empty, sends either a command string, then an object as payload (if present) |






## Game.multiplayerConnector:

Contains classes responsible for negotiating Bluetooth connections

### Classes

#### bluetoothConnectionActivity

Activity responsible for negotiating a Bluetooth connection.  
User can either choose to host or search for a multiplayer session.

    Inherits:	‘BaseApplication’

##### Fields:
| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
 | protected static UUID | uuid | UUID used for Bluetooth Server socket | 
 | protected int | mode | Tracks the current mode: Idle - 0 Hosting - 1 Searching - 2  | 
 | protected BluetoothAdapter | btAdapter | Reference to device’s BluetoothAdapter | 
 | private Button | clientButton | Reference to button for searching | 
 | private Button | hostButton | Reference to button for hosting | 
 | private TextView | loadingText | Reference to loading display text | 
 | private ConstraintLayout | loadingDisplay | Reference to loading display | 
 | private Thread | thread | Stores either an instance of ConnectBluetoothThread or HostBluetoothThread | 

##### Methods:
| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | Constructor | onCreate (Bundle savedInstanceState) | onCreate method - Instantiates certain fields and performs permission checks | 
 | void | successfulConnection (BluetoothSocket socket) | Called by a thread upon successful negotiation of a connection. Launches the multiplayer game | 
 | protected void | missingBTPermissions(String messageTitle, String message) | Called when required permissions are lacking. Shows an appropriate message dialogue, then finishes | 
 | protected void | switchMode(int newMode) | Handles switching between idle, hosting and searching. Calls bt_client(), bt_host(), or killThreads(). | 
 | private void | bt_Client() | Starts ConnectBluetoothThread | 
 | private void | bt_Host() | Starts HostBluetoothThread | 
 | private void | killThreads() | Attempts to stop thread if running | 




#### HostBluetoothThread
Responsible for hosting and listening for a client to establish a connection with

    Inherits:	‘Thread‘

##### Fields:
| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
 | private final bluetoothConnectionActivity | parent | Reference to parent activity | 

##### Methods:
| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | Constructor | HostBluetoothThread(Activity parent) | Constructor, sets parent and BluetoothAdapter name | 
 | void | run() | Creates a BluetoothServerSocket object and listens for an incoming connection. | 





#### ConnectBluetoothThread
Class responsible for searching for a host and establishing a connection

    Inherits:	‘Thread’	

##### Fields:
| Modifier and Type	| Field | Description |
| :---------------- | :---- | :---------- | 
 | private final AssociationRequest | pairingRequest | Stores association request used when searching, filters for specific names | 
 | private final bluetoothConnectionActivity | parent | Reference to parent Activity | 

#### Methods:
| Modifier and Type	| Method | Description |
| :---------------- | :----- | :---------- | 
 | Constructor | ConnectBluetoothThread (Activity parent) | Instantiates pairingRequest | 
 | void | run()	 | •	Firstly, uses CompanionDeviceManager to search for a device to associate with and presents this to the user •	Once a device is found and the user chooses to associate with it, attempts to form a connection •	If successful, returns the BluetoothSocket object to the Parent | 






# Testing

## Unit Tests:

The unit tests within this app focus on non-UI-based functionality; mainly the Chess Engine that is the backbone of this project. Each unit test focusses on the functionality of different classes.

### Tests

#### EngineBaseUnitTest

Unit tests focusing on the Piece, Point, and Move classes, which constitute the foundation of the chess engine

##### Tests:
| Test | Description | 
| :--- | :---------- |
 | pieceTest | Tests constructors, ‘isWhite’, ‘equals’, and ‘toString’ methods of Piece class, along with copy constructor  | 
 | pointTest | Tests constructors, ‘canMoveTo’, ‘canTake’, ‘blocking’, and ‘holding’ methods of Point class, along with copy constructor | 
 | moveTest | Tests constructors, ‘equals’, ‘toString’ and ‘print’ methods | 



#### BoardUnitTest

Unit tests focusing on Board class of the Engine package

##### Tests:

| Test | Description | 
| :--- | :---------- |
 | boardInitialisationTest | Tests Board initialisation – whether pieces follow correct layout | 
 | FENConversionTest | Tests Board FEN conversion – To and from FEN | 
 | loadFEN_makeMove_Test | Tests move making and FEN loading capabilities | 
 | isCheckedTest | Tests ‘check’ detection | 


#### MoveGeneratorUnitTest

Unit tests focusing on MoveGenerator class, which provides methods to generate possible moves

##### Tests:

| Test | Description | 
| :--- | :---------- |
 | getAllLegalMovesTest | Tests getting all possible legal moves for either black or white  | 
 | getPossibleLegalMovesTest | Tests getting possible legal moves given a location on the board | 
 | getPossibleMovesTest | Tests getting possible semi-legal moves for a given location on the board | 
 | getAllLegalDefendingMovesTest | Tests getting all defending moves which do not leave a king in check for a given colour | 



#### EvaluatorUnitTest

Unit tests focusing on Evaluator class, which provides methods for evaluating moves, or the board in favour of a given colour

##### Tests:

| Test | Description | 
| :--- | :---------- |
 | balancedTest | Tests evaluating the state of a balanced board – in favour of neither colour | 
 | unbalancedTest | Tests evaluating the state of an unbalanced board – in favour of both colours | 
 | EvaluateFENTest | Tests evaluating the state of a board from a given FEN string | 
 | EvaluateMoveTest | Tests evaluating the effect of a move | 


#### ArtificialOpponentUnitTest

Unit tests focusing on ArtificialOpponent class, which takes a FEN representation of a board and search depth then calculates the best move to make. Uses Evaluator class to make decisions.

##### Tests:

| Test | Description | 
| :--- | :---------- |
 | startBoardStateTest | Tests to ensure artificial opponent does not generate null moves | 
 | playWhiteAndBlackTest | Tests to ensure artificial opponent can play for either colour | 



### Helper Classes:

#### PlayVsSelf
A text-based pass and play chess game for testing purposes. Runs in console.

#### PlayVsAI
A text-based chess game vs ArtificialOpponent for testing purposes. Runs in console.



## UI Tests:

These instrumentation tests test the functionality of the app by simulating user interaction and validating appearance. This is achieved with the help of the Espresso library.

### Tests

#### MainActivityInstrumentedTest

Tests MainActivity and Settings functionality.

##### Tests:

| Test | Description | 
| :--- | :---------- |
 | layoutTest | Tests that every view on the homepage displays correctly | 
 | testSettings | Tests settings functionality - changes colour and verifies effect | 

#### SingleplayerAiInstrumentedTest

Tests Singleplayer VS AI mode

##### Tests:

| Test | Description | 
| :--- | :---------- |
 | before enterGame | Enters appropriate singleplayer game as given colour | 
 | startAsWhite | Tests playing starting as White. Makes a move and verifies board state, waits for AI to make move, then verifies AI in fact made move. | 
 | startAsBlack | Tests playing starting as Black. Waits for AI to make move and verifies move was made, then makes a move and verifies board state. | 




#### PassandplayInstrumentedTest

Tests pass and play mode.

##### Tests:

| Test | Description | 
| :--- | :---------- |
 | before enterGame | Enters Pass and Play mode  | 
 | makeMoves | Tests starting a new game and making several moves | 




#### BtConnectorInstrumentedTest

Tests Bluetooth connection page.

##### Tests:

| Test | Method | Description | 
| :--- | :----- | :---------- |
 | before enterActivity | Enters Bluetooth connection activity and accepts permission requests | 
 | layoutTest | Tests that every view on the Bluetooth connection page displays correctly | 
 | selectHostTest | Tests pressing the button required for hosting a match: whether the loading display is visible, and the hosting connection thread started | 
 | selectJoinTest | Tests pressing the button required for joining a match: whether the loading display is visible, and the searching connection thread started | 




### Helper Classes:

#### UITestHelpers

Static class containing various helper methods used for instrumented tests.

##### Fields:

| Modifier and Type | Field | Description | 
| :---------------- | :---- | :---------- | 
 | static final Activity[] | currentActivity | Stores current activity within array - updated by ActivityCallback | 


##### Methods:

| Modifier and Type | Method | Description | 
| :---------------- | :----- | :---------- |
 | static ViewAction | relativeClick (int x, int y) | Performs a click on a given view, offset from the top left by a given number of pixels. Takes integer X&Y offsets. | 
 | static ViewAction | executeWithView (UnaryOperator<View> operator) | Executes a unary function upon a given View through Espresso’s ViewInteraction class | 
 | static Matcher<View> | viewBackgroundIsColour (int colour) | Returns a Matcher which checks whether a view has a given background colour | 
 | static ActivityLifecycleCallbacks | ActivityCallback() | Provides a callback which can be attached to the application and updates the current activity tracker. Note that this is a workaround, as Espresso doesn't provide utilities for getting the current activity on screen. | 
 | static Activity | getCurrentActivity() | Returns the value held within ‘currentActivity’. Note that ActivityCallback must be registered in order for this to work. | 
 | static GENERIC | getClassField(Object instance, String fieldName) | Gets the value stored within a field of a given class instance via Reflection. Checks all fields, including those inherited or private. | 
 | static void | acceptPermissionDialogue() | Accepts any permission dialogue on screen. | 







# Further Notes:

## Chess Engine

The chess engine was purposely designed, programmed and tested on its own branch in GIT.  
This was to promote a clear separation between itself and the frontend of the app, and for ease of debugging – as a text-based interface was much more convenient than building and launching an Android application each time.
Such text-based main classes have been included within the unit test folder of the project.  


## Settings

Adding new settings is as simple as:
1.	Open up ‘res/xml/root_preferences.xml’
2.	Choose to add a new ‘xxxPreference’ (e.g. listPreference, etc.)
3.	Select the resources containing the entries and values – ‘res/values/’
4.	Set the preference key, summary and title

Option behaviours can then be implemented by:
1.	Getting the default ‘SharedPreferences’ object –
    - ‘PreferenceManager.getDefaultSharedPreferences(Context)’
2.	Accessing their values through calling the appropriate ‘get(key, default)’ method on a SharedPreferences object.


## Communication Protocol

The communication protocol used within ‘game_bluetooth’ is easily modifiable to work with any other connection method that provides an input and output stream.  
Messages are sent between devices utilising the ‘TransmissionPair’ class; either a message is sent by itself, or a message and object are sent sequentially.  
Upon receiving a message, the recipient first reads the message, then switches behaviour depending on the contents:
- “INFO” – Reads the input stream for a String array; opponent information is then handled
- “MAKEMOVE” – Reads the input stream for Move object, subsequently makes move
- “QUIT” – Displays an ‘endDialogue’, then finishes the activity
- Upon receiving an unexpected message, simply logs ‘Unrecognised communication: xxxx’

Due to the design of this communication protocol, it is intended to be quite simple to add new rules and adapt this for any alternative implementations or connection methods.


## Alternate Connection Methods

Whilst not as easily extensible as the previously discussed Bluetooth communication threads, it is also certainly feasible to adapt the existing ‘game.multiplayerConnector’ classes to handle different connection methods. e.g. dedicated server matchmaking, WIFI-based local playing, etc.  
This would simply require:
- Decomposing the ‘bluetoothConnectionActivity’ into a base class which takes parameters such as ‘host’ and ‘join’ button names
- Slightly modifying the connection negotiation threads to share an interface, the implementation of which would change depending on connection method

These slight changes would allow for a potential whole host of alternative connection methods to be added to the app, where the only change between each one would be the implementation of connection negotiation.


## GameActivity:

This class is fully extensible into various potential modes.  
Currently it extends into three unique modes; singleplayer, pass and play, and Bluetooth multiplayer, but there is future potential for new and exciting modes.


## Resource Handling:

The ‘ResourceHandler’ class currently has two responsibilities; it provides the appropriate move sound and image to be displayed for a given piece.  
This class has the future potential for work to be made which could, say, add a new option for the user to choose from different icon or sound sets, or to upload their own assets to fully customise the app.



