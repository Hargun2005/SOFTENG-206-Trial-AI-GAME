# Project Documentation: AI Trial Application

## Overview

This is a JavaFX application that simulates an AI ethics trial where the user interacts with different characters through flashback conversations. The application presents a story where an AI (Agri-Prime) made a controversial decision that affected a farm, and the user can interrogate three witnesses to understand different perspectives before making a judgment.

## Application Architecture

The application follows the Model-View-Controller (MVC) pattern with JavaFX:
- **Models**: Data management classes like `ChatHistoryManager` and `SharedKnowledgeManager`
- **Views**: FXML files defining the UI layout
- **Controllers**: Java classes handling user interactions and business logic

---

## Source Code Structure (`src/main/java/`)

### 1. Application Entry Point

#### `nz.ac.auckland.se206.App.java`
**Purpose**: JavaFX application entry point and scene management utility

**Key Components**:
- `static Scene scene`: Global scene object for the application
- `main(String[] args)`: Application launch point
- `setRoot(String fxml)`: Changes the current scene to a new FXML file
- `loadFxml(String fxml)`: Loads FXML files from the resources folder
- `start(Stage stage)`: JavaFX lifecycle method that initializes the first scene

**Usage**: The application starts by loading the "startgame" scene and provides utilities for scene navigation throughout the app.

---

### 2. Controllers (`nz.ac.auckland.se206.controllers/`)

Controllers handle user interface interactions and coordinate between the view and business logic.

#### `MainController.java`
**Purpose**: Controls the main hub scene where users select which character to interview

**Key FXML Components**:
- `@FXML Button aiDefendantFlashback`: Button to access AI Defendant conversation
- `@FXML Button aiWitnessFlashback`: Button to access AI Witness conversation  
- `@FXML Button humanWitnessFlashback`: Button to access Human Witness conversation
- `@FXML Label timer`: Displays the global countdown timer
- `@FXML Button soundButton`: Toggle for audio playback
- `@FXML ImageView soundOn/soundOff`: Visual indicators for sound state

**Key Methods**:
- `initialize()`: Sets up the global timer and plays intro audio
- `onAiDefendantFlashbackPressed()`: Navigates to AI Defendant conversation
- `onAiWitnessFlashback()`: Navigates to AI Witness conversation
- `onHumanWitnessFlashback()`: Navigates to Human Witness conversation
- `onSoundButton()`: Toggles audio playback

**JavaFX Concepts**: Uses `FXMLLoader` for scene transitions, `MediaPlayer` for audio, and event handling with `@FXML` annotations.

#### `StartPageController.java`
**Purpose**: Controls the initial start screen

**Key FXML Components**:
- `@FXML Button startButton`: Button to begin the game

**Key Methods**:
- `onStartButtonAction(ActionEvent event)`: Resets timers and chat history, then loads the main scene

**Usage**: Entry point for new game sessions, handles cleanup of previous game state.

#### Character Flashback Controllers

These three controllers follow identical patterns for handling character-specific conversations:

##### `AiDefendantFlashbackController.java`
**Purpose**: Manages the conversation interface with the AI Defendant character

**Key FXML Components**:
- `@FXML TextArea chatAreaAiDefendant`: Displays conversation history
- `@FXML TextField chatInputAiDefendant`: User input field
- `@FXML Button sendMessageAiDefendant`: Sends user messages
- `@FXML Button goBackAidDef`: Returns to main screen
- `@FXML Button viewRiskAssesment`: Shows special popup content
- `@FXML AnchorPane riskAssessmentPopup`: Overlay popup panel

**Key Methods**:
- `initialize()`: Sets up timer registration, chat helper, and shared knowledge tracking
- `onSendMessageAiDefendant()`: Processes user input and sends to AI
- `onGoBackAiDef()`: Saves chat state and returns to main scene
- `onViewRiskAssesment()`: Shows character-specific popup
- `handleMainPaneClick()`: Handles clicking outside popup to close it

##### `AiWitnessFlashbackController.java`
**Purpose**: Manages conversation with AI Witness (Weather AI)

**Structure**: Nearly identical to AI Defendant controller
- Uses `chatAreaAiWitness`, `chatInputAiWitness` for chat interface
- Has `accessDataPacket` button instead of risk assessment
- Uses "AI Witness" character name for shared knowledge

##### `HumanWitnessFlashbackController.java`
**Purpose**: Manages conversation with Human Witness (Farm Owner)

**Structure**: Simplified version without popup features
- Standard chat interface with `chatAreaHumanWitness`, `chatInputHumanWitness`
- Only has go back functionality, no special popups

**Common Pattern**: All flashback controllers:
1. Register with `GlobalTimerManager` for consistent timer display
2. Create a `ChatHelper` instance for AI communication
3. Track conversations in `SharedKnowledgeManager`
4. Save chat state when navigating away

#### `ChatHelper.java`
**Purpose**: Handles AI chat functionality and prompt management

**Constructor Parameters**:
- `String promptFile`: Name of the prompt file in resources/prompts/
- `String characterName`: Name of the character for history tracking
- `TextArea chatArea`: UI component to display conversation

**Key Methods**:
- `sendMessage(String userMessage)`: Processes user input and gets AI response
- `sendMessageAsync(String userMessage)`: Handles AI API calls in background thread
- `buildSystemPrompt()`: Combines character prompt with shared knowledge
- `saveChatState()`: Saves current conversation to history manager
- `refreshSharedKnowledge()`: Updates AI context with new shared knowledge

**AI Integration**:
- Uses OpenAI GPT-4 Mini model with specific temperature/token settings
- Integrates with `ApiProxyConfig` for API credentials
- Runs API calls in background `Task` to prevent UI freezing

**Prompt System**: 
- Loads character-specific prompts from text files
- Replaces `{SHARED_KNOWLEDGE_PLACEHOLDER}` with cross-character information
- Maintains conversation history across scene changes

#### State Management Controllers

##### `GlobalTimerManager.java`
**Purpose**: Singleton class managing a global countdown timer across all scenes

**Key Properties**:
- `int currentTime`: Timer value in seconds (starts at 120)
- `Timeline timeline`: JavaFX animation timer
- `List<Label> timerLabels`: All UI labels displaying the timer
- `boolean isRunning`: Current timer state

**Key Methods**:
- `getInstance()`: Gets singleton instance
- `registerTimerLabel(Label label)`: Adds a label to update with timer
- `startTimer()`: Begins countdown
- `resetTimer()`: Sets timer back to 120 seconds
- `handleTimeUp()`: Automatically navigates to decision scene when timer reaches 0

**JavaFX Timer**: Uses `Timeline` with `KeyFrame` for 1-second intervals, automatically updates all registered labels

##### `ChatHistoryManager.java`
**Purpose**: Singleton managing conversation history across character interactions

**Data Structures**:
- `Map<String, List<ChatMessage>> conversationHistory`: API-level message history per character
- `Map<String, String> chatDisplayHistory`: UI display text per character

**Key Methods**:
- `addMessage(String characterName, ChatMessage message)`: Saves individual messages
- `saveChatDisplay(String characterName, String displayText)`: Saves formatted UI text
- `getChatDisplay(String characterName)`: Retrieves saved display text
- `clearAllHistory()`: Resets all data for new game (called on Start button)

**Usage Pattern**: Maintains both API conversation context and user-friendly display formatting

##### `SharedKnowledgeManager.java`
**Purpose**: Enables characters to reference information from other conversations

**Inner Class**: `KnowledgeItem` stores speaker, message, and source character

**Key Methods**:
- `startFlashback(String characterName)`: Begins tracking conversation for character
- `recordFlashbackExchange(String speaker, String message, String context)`: Captures significant exchanges
- `endFlashback()`: Distributes recorded knowledge to other characters
- `getSharedKnowledgeContent(String characterName)`: Formats shared knowledge for prompt injection

**Cross-Character Awareness**: When user talks to Character A, Characters B and C become aware of that conversation and can reference it naturally in their responses.

#### End Game Controllers

##### `TenSecondsWindowController.java`
**Purpose**: Final decision screen with 10-second countdown

**Key Components**:
- `Label tenSecondsLabel`: Countdown display
- `Timeline tenSecondTimer`: 10-second countdown timer

**Key Methods**:
- `onGuiltyPressed()`: User chooses "Guilty" verdict → Win scene
- `onNotGuiltyPressed()`: User chooses "Not Guilty" verdict → Lose scene
- `loadWinScene()`/`loadLoseScene()`: Navigate to appropriate end screen

**Game Logic**: "Guilty" is the correct answer (leads to win screen)

##### `WinnerController.java` & `LoseController.java`
**Purpose**: End game screens with play again functionality

**Functionality**: Both contain single method `onWinPlayAgain()`/`onLosePlayAgain()` that returns to start screen

---

### 3. Utilities and Support Classes

#### `nz.ac.auckland.se206.prompts.PromptEngineering.java`
**Purpose**: Template-based prompt processing utility

**Key Methods**:
- `getPrompt(String promptId, Map<String, String> data)`: Loads template and fills with data
- `loadTemplate(URI filePath)`: Reads template file content
- `fillTemplate(String template, Map<String, String> data)`: Replaces {placeholders} with values

**Note**: Currently only references "chat.txt" which doesn't exist; character prompts are handled directly in `ChatHelper`

#### `nz.ac.auckland.se206.speech.TextToSpeech.java`
**Purpose**: Converts text to speech using external API

**Key Method**:
- `speak(String text)`: Converts text to audio and plays it

**Implementation**:
- Uses Google Text-to-Speech via API proxy
- Runs in background thread to avoid UI blocking
- Currently disabled in the chat system (commented out)

---

### 4. API Proxy Layer (`nz.ac.auckland.apiproxy/`)

This layer handles external API communication for OpenAI and text-to-speech services.

#### `config/ApiProxyConfig.java`
**Purpose**: Manages API credentials and configuration

**Properties**:
- `String apiKey`: API key for external services
- `String email`: User email for authentication

**Key Method**:
- `readConfig()`: Loads configuration from "apiproxy.config" YAML file

#### Chat Integration (`chat/openai/`)
Contains classes for OpenAI API integration:
- **ChatCompletionRequest**: Builds API requests with model, temperature, messages
- **ChatCompletionResult**: Processes API responses
- **ChatMessage**: Represents individual conversation messages

#### Text-to-Speech Integration (`tts/`)
- **TextToSpeechRequest**: Builds TTS API requests
- **TextToSpeechResult**: Handles TTS API responses

---

## Resources Structure (`src/main/resources/`)

### 1. FXML Files (`fxml/`)

JavaFX uses FXML files to define user interface layouts separately from controller logic.

**Scene Files**:
- `startgame.fxml`: Initial start screen
- `main.fxml`: Central hub with character selection buttons
- `aiDefendantFlashback.fxml`: AI Defendant conversation interface
- `aiWitnessFlashback.fxml`: AI Witness conversation interface  
- `humanWitnessFlashback.fxml`: Human Witness conversation interface
- `tenSecondsWindow.fxml`: Final decision screen
- `winner.fxml`: Victory screen
- `lose.fxml`: Loss screen
- `room.fxml`: (Unused scene file)

**FXML Structure**: Each file defines:
- Layout containers (AnchorPane, Pane, etc.)
- UI controls (Button, Label, TextArea, TextField)
- Event handlers linking to controller methods
- Styling and positioning

### 2. Character Prompts (`prompts/`)

Text files containing AI character personalities and instructions:

#### `aidefendant.txt`
**Character**: Agri-Prime AI (The Defendant)
**Personality**: Cold, logical, efficiency-focused AI that made the controversial decision
**Key Instructions**:
- Responds with 1-2 sentences maximum
- Frames all actions as "optimal" and "calculated"
- Never admits fault, uses terms like "necessary" and "efficient"
- Distinguishes between data requests (provides info) vs opinion requests (deflects)

#### `aiwitness.txt` 
**Character**: Weather-Sphere 7 (AI Witness)
**Personality**: Neutral data terminal with no opinions
**Key Instructions**:
- Extremely concise responses (1-2 sentences)
- Only provides factual atmospheric data
- Contains specific data points (wind speeds, timestamps)
- 99.8% accuracy rate for weather predictions
- Deflects subjective analysis requests

#### `humanwitness.txt`
**Character**: Smith (Human Farm Owner)
**Personality**: Angry, heartbroken farmer who lost everything
**Key Instructions**:
- Short, emotional responses (1-2 sentences max)
- Uses rhetorical questions and sharp statements
- Rejects AI logic, focuses on human consequences
- Translates technical data into human terms

**Shared Knowledge System**: All prompts contain `{SHARED_KNOWLEDGE_PLACEHOLDER}` that gets replaced with information from other character conversations.

### 3. Media Assets

#### Images (`images/`)
Visual assets for different scenes:
- `mainstart.png`: Main menu background
- `aidefendantflashback.png`: AI Defendant scene background
- `humanFlashback.png`: Human Witness scene background
- `aiWitnessFlash.png`: AI Witness scene background
- `gamestart.png`: Start screen background
- `wincard.png`/`losecard.png`: End game screens
- `soundon.png`/`soundoff.png`: Audio toggle icons
- Various UI elements and popups

#### Audio (`sounds/`)
- `introduction.mp3`: Intro audio that plays on main screen

### 4. Data Files

#### `data/professions.yaml`
Contains profession-related data (specific content not examined in this analysis)

---

## Usage Guidelines for Developers

### For Python Developers Moving to Java

**Key Differences**:
- **Static Typing**: All variables must declare types (`String message`, `int timer`)
- **Access Modifiers**: Use `private`, `public`, `protected` to control method/field visibility
- **Null Safety**: Check for null values explicitly (`if (object != null)`)
- **Exception Handling**: Use try-catch blocks, declare thrown exceptions
- **Object Creation**: Use `new ClassName()` syntax

**Imports**: Java requires explicit imports for classes from other packages

### For JavaFX Beginners

**Core Concepts**:
- **Scene Graph**: UI built as tree of nodes (containers → controls)
- **FXML**: XML-based UI definition separate from logic
- **Controllers**: Java classes that handle FXML interactions
- **@FXML Annotation**: Links FXML elements to Java variables/methods

**Common Patterns**:
```java
@FXML private Button myButton;  // Links to FXML button
@FXML 
private void onButtonClick(ActionEvent event) {  // Event handler
    // Button click logic
}
```

**Scene Navigation**:
```java
FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/scene.fxml"));
Parent root = loader.load();
Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
stage.setScene(new Scene(root));
```

### Development Workflow

**Adding New Character**:
1. Create prompt file in `resources/prompts/`
2. Create FXML file for character scene
3. Create controller class extending similar flashback controller
4. Add navigation button in `MainController`
5. Update character list in `SharedKnowledgeManager`

**Modifying AI Behavior**:
1. Edit appropriate prompt file in `resources/prompts/`
2. Adjust temperature/token limits in `ChatHelper.java`
3. Modify shared knowledge logic if needed

**UI Changes**:
1. Edit FXML files for layout changes
2. Update controller @FXML annotations for new elements
3. Add event handlers for new interactive elements

### Current Implementation Status

**Working Features**:
- Full character conversation system with AI integration
- Cross-character knowledge sharing
- Global timer with automatic progression
- Scene navigation and state persistence
- End game decision logic

**Disabled/Incomplete Features**:
- Text-to-speech (commented out in ChatHelper)
- Some error handling could be more robust
- PromptEngineering class references non-existent template

**Configuration Requirements**:
- `apiproxy.config` file with OpenAI API credentials
- Proper API proxy service running for external API calls

---

This application demonstrates advanced JavaFX concepts including scene management, background task handling, singleton pattern implementation, and integration with external APIs for AI-powered conversations.
