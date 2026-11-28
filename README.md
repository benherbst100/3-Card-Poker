Personal thoughts:
To start I knew I wanted to use a SceneNavigator to handle transitins between the different scenes in the game because I used one for the last project/homework and I thought
it worked very well. This time however I added a method that allowed a stylesheet to be used.

There are two controllers, one for the main menu and one for the game screen. This not only helped me keep things separate that didn't need to interact, but it also kept the 
code in each of the files much more organized and easier to read.

As for the game itself there are cards which have a rank, suit, and their associated image. The cards go into a the Deck class which contructs that deck with all the cards and
their ranks and suits and has some simple methods to get information about the deck and to deal cards. Next, there is the Player class which has a lot more going on, but it is
mostly methods for getting information about the player or setting that information. The next class is the Game class itself, this class is a lot more complicated and has a lot
of different things going on in terms of methods, but I also decided to make it a static class because I was never creating another instance of the class (I could have when I 
restart the game, but it is not much harder to reset the variables to their initial values). And the game controller handles the graphic elements of the game while it is being
played.

When I started the project I was using lots of bindings to make the cards flip when it was their turn to be showed or to display text on the screen. This worked fine while I was
getting the game logic working and making the game functional, but when I went to add animations I ran into some issues because the bindings didn't allow for smooth transitions
between the states. So, I did ask Claude to review my code and tell me how to improve it, from there I learned about the pitfall of bindings and I also learned I was using the 
wrong type of animation so that had to be changed as well. 

An example prompt was: "<code> my animations are not working properly they all play at once instead of one at a time, and 
they are supposed to start from the deck and I am using the localToScene method to get that location, but they still start from the wrong location."

Design Reflection: 

The program should be able to be run on any system by just pressing the run button, and the test can be run by running "mvn test" or "mvn clean test"

The two controllers are there to manage the two states of the game, before the game starts and after the game starts. The welcome controller can setup things in the settings, but
it doesn't control anything about the game. The game controller has a more specific duty so I thought it deserved its own class. Because it is passing information about the players 
actions it is very tightly coupled to the game itself. As for the Game class I decided to make it static since although there were two players and a dealer they are all playing the same
game so they should all be a part of the same game object. Then there is the Deck and Card classes which simply represent game objects. Finally, there is the game logic class which
helps keep the Game class itself more organized.

The purpose of each the home screen is to provide a landing page for the game, it lets players access another screen that helps them get familiar with the game and another screen 
that lets them adjust any settings to their preference. Then there is the game screen itself which provides a way for the player(s) to interact with the game.

The two animations are the cards being dealt from the deck, which helps show that player what is happening so that they know where the cards came from and what they should expect to 
happen next, and the other animation is the cards flipping over so the player can know who's turn it is and when the round is over.


1) I separated the game logic from the fxml controllers for two reasons, one is readablity and the other is responsibility. As I mentioned earlier I already moved some of the game logic
from the game class to another helper class because it was getting so crowded, if I had put the fxml controlling functions in the same class as the game logic the file would become a complete
mess. And for responsibility, the job of the controller classes is primarily to control the fxml elements, outside of that they should have minimal information about the rest of the program,
the game controller does have to have some information because it needs to know about the settings and it needs info back from the game class to display to the user, but for the most part
it should be focused on the UI elements. The game class on the other hand is the opposite, it has no idea what each player does and relies on the game controller class to tell it what the
players are doing so it can update the game accordingly.

2) My friend pointed out to me that not having a settings option in the game screen was something that I should add so users can update things whenever they want instead of having to go back to the
main menu.

4) I learned a lot about how animations affect users exxperience playing a game because when I was first coding up the game I found out about bindings and I put those all over the place because
they made it very easy for me to change things when I wanted them updated without making more functions to change them manually. However, this made for a very bad user experience because things
would seemingly happen randomly and without warning. For example when the second player finished making their bet it was immideately player 1's turn and their cards were face up without anything
to show how that happened. So one purpose of the animations is to slow things down and let players know what is happening and react to those things. Another is to make the game look more appealing
to the users.

5) The interface could be changed by changing how players input their actions into the game. For example, currently there is a slider that lets you select how much money you want to bet, but that
could changed to be a text box that they player inputs their bet into. 

6) I made the Game class static and while that made it easier to work on the game, it made testing more difficult because I couldn't use dependancy injection to test things out. I think that if I was
to make the game again I would not make the class static and I would use dependency injection.