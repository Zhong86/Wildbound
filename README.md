# Steps to run
Assets: `unzip assets.zip` (creates `assets/`, which is gitignored)  
Compile: `javac -d out $(find src -name "*.java")`  
Run: `java -cp out:. game.App`

# Concepts
- final, can it still be changed? what about lists / maps?
- interfact / abstract interchangeable?
- static only one instance, what does one instance mean exactly?
- what is bin folder for? 

# Timeline
| Time | Billy | Kenzo |
|------|-------|-------|
| 17 Nov 2026 | [x] Finish movement.<br>[x] Finish boundary and level handling.<br>[x] Finish interaction and dialog display. | [ ] Implement battle scene layout.<br>[ ] Create Wildling and Pollution Monster sprites.<br>[ ] Implement battle mechanics (turn-based combat).<br>[ ] Implement switching Wildlings and ability selection. |
| 24 Nov 2026 | [x] Quest tracking and progress.<br>[x] Inventory storage.<br>[x] Quest rewards add items to inventory.<br>[x] Finish menu: party, items. | [ ] Implement an elemental advantage system.<br>[ ] Implement Pollution Bar mechanics.<br>[ ] Add battle animations and visual effects. |
| 1 Dec 2026 | [ ] Find and implement SFX and background music. | [ ] Test battle mechanics and fix bugs. |
