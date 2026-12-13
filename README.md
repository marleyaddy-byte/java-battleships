# Java Battleships

An enhanced Battleships game developed in Java as part of my Computer Science degree at London South Bank University.

The project extends the traditional Battleships game with intelligent computer opponents, land and sea environments, additional military targets and a responsive graphical user interface.

## Features

- Human vs Computer, Computer vs Computer and Human vs Human game modes.
- Four computer targeting strategies.
- Responsive graphical interface using Java Swing.
- Land and sea regions with an irregular coastline.
- Terrain-specific target placement.
- Naval ships, aeroplanes, tanks, bases and ammunition dumps.
- Automatic fleet generation using recursive backtracking.
- Real-time hit, miss and target destruction indicators.
- Multiple board sizes.

## Computer Strategies

| Strategy | Description |
|---|---|
| Random | Selects untried squares randomly. |
| Basic | Investigates neighbouring squares after successful hits. |
| Clever | Uses heuristics to make more informed targeting decisions. |
| Brute Force | Evaluates possible target locations and rotations to identify promising squares. |

## Object-Oriented Design

The project demonstrates several fundamental software engineering principles:

- **Inheritance:** Target classes inherit shared functionality from TemplateShip.
- **Encapsulation:** Internal game state is managed through controlled methods.
- **Polymorphism:** Different targets and computer strategies work through common abstractions.
- **Abstraction:** Interfaces and abstract classes separate implementation details from game logic.
- **Strategy Pattern:** Computer opponents can use interchangeable targeting algorithms.
- **Factory Pattern:** ShipFactory and BoardFactory centralise object creation.

## Technologies Used

- Java
- Java Swing
- IntelliJ IDEA
- Git and GitHub
- GitHub Copilot

## How to Run

1. Clone this repository.
2. Open the project in IntelliJ IDEA.
3. Configure a compatible Java Development Kit (JDK).
4. Mark the src folder as a Sources Root if necessary.
5. Navigate to src/battleships/game/gui/GUILauncher.java.
6. Run the main method.

## Game Modes

Change the GameType variable in GUILauncher.java to select your preferred game mode:

- HUMAN_V_COMPUTER
- COMPUTER_V_COMPUTER
- HUMAN_V_HUMAN

## Testing

The project includes tests for terrain restrictions and fleet placement. Gameplay has also been manually tested in human-versus-computer and computer-versus-computer modes.

## Skills Demonstrated

- Object-oriented programming
- Algorithm design
- Recursive backtracking
- Data structures
- GUI development
- Software refactoring
- Debugging and testing
- AI-assisted software development

## Acknowledgements

Developed as part of my Computer Science degree at London South Bank University, building upon university-provided teaching materials and starter code.

GitHub Copilot and ChatGPT were used to assist with development, debugging, refactoring and understanding programming concepts.
