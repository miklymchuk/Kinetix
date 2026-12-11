# Kinetix

Kinetix is an interactive physics simulator built with JavaFX. Students explore core mechanics concepts by changing values with sliders and watching the result play out in an animation, with live readouts of the quantities involved.

It was created as the Fall 2026 team project for *Program Development in a Graphical Environment*.

**Team:** Daniel Savulescu, Michael Klymchuk and Paul Djeudo

**Project board:** [Trello](https://trello.com/b/468zdAW0)

---

## 1. What the project is

### Purpose

Physics formulas are easier to understand when you can see them in action. Kinetix turns four units of introductory mechanics into hands-on simulations. The user picks a unit, adjusts the inputs (mass, velocity, angle, force, gravity, etc.) and runs the animation. The numbers shown on screen come from the same formulas that drive the motion.

### Simulations

| Unit | Simulation | What you can do |
|---|---|---|
| **Straight-line motion (1D)** | **Car** | Set an acceleration, then play, pause and reset a car accelerating along a road. A horn button plays a beep. |
| **Straight-line motion (1D)** | **Free fall** | Choose a starting height (slider or typed value) and a gravity (Earth, Moon or Mars), then drop an object and watch its height, velocity and acceleration update live. |
| **Projectile motion (2D)** | **Cannon** | Set the launch angle and speed, fire the cannon (with sound and recoil) and follow the projectile's path with live height, velocity and acceleration readouts. |
| **Linear momentum** | **Collision** | Set the mass and velocity of two objects and watch them collide. The result follows an elastic collision, so both momentum and kinetic energy are conserved. |
| **Rotational dynamics** | **Wheel and rope** | Set the pull angle, the force and the disk radius, then pull the rope. The wheel spins up according to the torque and its moment of inertia, with the rope visibly sliding around it. |

### Features

- Main menu and unit selection pages with a shared visual theme (`styles.css`).
- Sliders (and text fields on some pages) for every input, with live readouts.
- Play, pause and reset controls on the animated simulations.
- Sound effects for the car horn and the cannon.
- All physics formulas gathered in one shared class, `MechanicsUtilityModel`, so the controllers only handle the interface.
- Unit tests for the formulas.

---

## 2. How to run it

### Requirements

- **JDK 17 or newer** (the project is built for Java 17 and uses JavaFX 21)
- **Apache Maven 3.8 or newer**
- Git

JavaFX is downloaded by Maven automatically, so you do not need to install it separately.

### Get the code

```
git clone https://github.com/miklymchuk/Kinetix.git
cd Kinetix
```

### Run from NetBeans

1. Open the `Kinetix` folder as a Maven project (File > Open Project).
2. Make sure the project uses JDK 17 or newer (Project Properties > Build > Compile).
3. Right-click the project and choose **Run**. The main class is `com.mycompany.kinetix.App`.

The main menu opens. Click **Start**, choose a unit and pick a simulation.

### Run from the command line

```
mvn clean javafx:run
```

### Run the tests and generate the Javadoc

```
mvn test
mvn javadoc:javadoc
```

The Javadoc pages are created in `target/reports/apidocs/index.html`.

### Troubleshooting

| Problem | Fix |
|---|---|
| The project does not compile | Check that the project uses JDK 17 or newer. |
| A page does not open when a button is clicked | Check that the FXML file name matches the one used in the controller, and that `module-info.java` opens the `controller` package to `javafx.fxml`. |
| Maven says "Failed to delete target" | Close the running application, then use **Build** instead of **Clean and Build**. |
| No sound plays | Check the volume and that the sound files are in the `sounds` resource folder. |

More detail is in the Project Documentation (User's Guide).

---

## 3. Project structure

```
src/main/java/com/mycompany/kinetix/
    App.java                      starts the application
    Simulation.java               interface every simulation implements (play, pause, reset)
    controller/                   Controllers: one per page, plus the shared base classes
        PageController            base of every page (switching pages)
        SimulationController      base of every simulation page (play, pause, reset, return)
    model/
        MechanicsUtilityModel     the physics formulas and constants
src/main/resources/com/mycompany/kinetix/
    *.fxml                        Views: the layout of each page
    styles.css                    the shared CSS theme
    sounds/, logo.png             audio and image assets
src/test/java/com/mycompany/kinetix/model/
    *Test.java                    JUnit tests of the formulas
```

The project follows the MVC pattern: the FXML files and `styles.css` are the **View**, the classes in `controller/` are the **Controller**, and `MechanicsUtilityModel` holds the physics **Model**.

---

## 4. Unit testing

The controller methods that contain logic call methods from `MechanicsUtilityModel`, so the unit tests target that class. There is one test class per module, covering normal cases, edge cases (zero values, negative directions, large values) and checks that the formulas agree with each other, such as conservation of momentum and energy in collisions.

---

## 5. Teamwork summary

| Team member | Contributions |
|---|---|
| **Daniel Savulescu** | Main menu and application setup; the 1D motion selection page; the shared visual theme (`styles.css`) and logo; the base classes `PageController`, `SimulationController` and `Simulation`; the **Car** and **2D kinematics (projectile)** simulations, including the cannon animation; created `MechanicsUtilityModel` with its constants and first formulas (including the projectile formulas), and the custom acceleration interpolator used by the animations. |
| **Michael Klymchuk** | The **Free fall** simulation (height input and Earth/Moon/Mars gravity) and the **Linear momentum** simulation (two-object collision); the `time` formula and Javadoc for `MechanicsUtilityModel`. |
| **Paul Djeudo** | The "Select a Unit" page; the **Rotational dynamics** simulation: the wheel and rope animation, the sliders, the live torque and moment of inertia readouts, and its styling; the moment of inertia and angular acceleration formulas, and connecting the controller to `MechanicsUtilityModel`; the **unit tests** for all four modules and the JUnit setup. |

Tasks, progress and deadlines were tracked on the [Trello board](https://trello.com/b/468zdAW0). Work was done on separate branches and merged into `master` through pull requests.
