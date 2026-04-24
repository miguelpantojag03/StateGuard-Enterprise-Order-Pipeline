# StateGuard: Enterprise Order Pipeline
### 🎯 State Design Pattern Workshop (Level: Senior / 10/10)

This repository contains a full-stack e-commerce simulation showcasing the strict implementation of the **State Design Pattern** in Java, paired with a modern Frontend Web UI.

## 🚀 Features

- **Strict OOP Core**: The backend completely eschews conditional logic (`if`/`switch`) for tracking state changes. It delegates all operations polymorphically to `ConcreteState` classes (`PendingState`, `ConfirmedState`, `ShippedState`, `DeliveredState`, `CancelledState`).
- **Clean Architecture & SOLID**: Adheres deeply to the **Single Responsibility Principle (SRP)** and the **Open/Closed Principle (OCP)**. Adding a new state in the future requires modifying nothing from the existing `OrderContext`.
- **Integrated Java HTTP WebServer**: Includes a zero-dependency `/api/order/` REST WebServer executing entirely within native `java.net.HttpServer`, demonstrating networking principles without bloated frameworks.
- **Dynamic Frontend GUI**: The Glassmorphic User Interface communicates with the backend in real-time, enforcing the strict state pipeline rules of the backend and alerting the user visually if an action is invalid.

## 🛠️ Usage

To run the application locally on your machine:
```bash
# 1. Compile the project
javac -sourcepath src -d bin src/com/workshop/statepattern/Main.java

# 2. Run the executable in the JVM
java -cp bin com.workshop.statepattern.Main
```

Then, open your web browser and navigate to:
**👉 http://localhost:8080/**

## 👨‍💻 Architecture Visual Pipeline

```mermaid
stateDiagram-v2
    [*] --> PENDING : Order Placed
    PENDING --> CONFIRMED : confirm()
    CONFIRMED --> SHIPPED : ship()
    SHIPPED --> DELIVERED : deliver()
    
    PENDING --> CANCELLED : cancel()
    CONFIRMED --> CANCELLED : cancel()
    
    DELIVERED --> [*]
    CANCELLED --> [*]
```

*This project is submitted as an Advanced Software Design Patterns Workshop.*
