# Reversi Game

## How to Compile and Run
1. Begin by compiling the program in the terminal area using 'javac *.java' without the quotations
2. Once this is done you can start the program by using 'java Reversi <BROADCAST_ADDR> <BROADCAST_PORT>',
where <BROADCAST_ADDR> is 255.255.255.255, being your LANs broadcast address,
and <BROADCAST_PORT> being any number between 1024–65535.
3. Once broadcasting begins, you must wait until a computer on the same network conencts.

## Connecting to a Game
1. Once a player has begun the program, to connect to the game you must
use an identical <BROADCAST_ADDR> and <BROADCAST_PORT>, as the one used by the first computer when running the program,
'java Reversi <BROADCAST_ADDR> <BROADCAST_PORT>', this means both computers must run for example:
PC1 - java Reversi 255.255.255.255 54545
PC2 - java Reversi 255.255.255.255 54545
2. Once this is done, the connection will be established and the players can play the game.

## Playing the game
Refer to https://en.wikipedia.org/wiki/Reversi for instructions on how to play Reversi

- To play the reversi game in the terminal, users need only input the correct index for a valid move listed in the UI below the board
e.g. if the UI displays '0) (4, 3)', then by entering 0, the board will place a piece on row 4, column 3.


# Generative AI
ChatGPT 5 was used in this assignment for the following reasons.
Error detection and Bug Fixes.
Summarising assignment specs and reading code to ensure specs were met.
