# Kinetix
 
Kinetix is an interactive physics simulator built with JavaFX. It lets students explore core mechanics concepts by changing values with sliders and watching the result play out in an animation, with live readouts of the quantities involved.
 
It was created as the Fall 2026 team project for *Program Development in a Graphical Environment*.
 
**Project board:** [Trello](https://trello.com/b/468zdAW0)
 
---
 
## 1. What the project is
 
### Purpose
 
Physics formulas are easier to understand when you can see them in action. Kinetix turns four units of introductory mechanics into hands-on simulations. The user picks a unit, adjusts the inputs (mass, velocity, angle, force, gravity, etc.), and runs the animation. The numbers shown on screen come from the same formulas that drive the motion.
 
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
- All physics formulas gathered in one shared class, `MechanicsUtility`, so the controllers only handle the interface.
- Unit tests for the formulas.
 
---
 
## 2. How to run it
 
### Requirements
 
- **JDK 17 or newer** (the project is built for Java 17 and uses JavaFX 21)
- **Apache Maven 3.8 or newer**
- Git
 
JavaFX is downloaded by Maven automatically, so you do not need to install it separately.
 
### Run from the command line
 
```bash
git clone https://github.com/miklymchuk/Kinetix.git
cd Kinetix
mvn clean javafx:run
```
 
The main menu opens. Click **Start**, choose a unit and pick a simulation.
 
### Run from NetBeans
 
1. Open the `Kinetix` folder as a Maven project (File > Open Project).
2. Make sure the project uses a JDK 17 or newer (Project Properties > Build > Compile).
3. Right-click the project and choose **Run**. The main class is `com.mycompany.kinetix.App`.
 
### Run the unit tests
 
```bash
mvn test
```
 
You can also right-click a test class in NetBeans and choose **Test File**.
 
---
 
## 3. Project structure
 
The project follows the **MVC** pattern. Views are FXML files, each with a matching controller class. The shared physics logic lives in a model class.
 
```
src/
  main/
    java/com/mycompany/kinetix/
      App.java                          Application entry point
      MainMenu.java                     Main menu
      SelectPageController.java         "Select a Unit" page
      LinearMotionSelectionController   Picks the car or free fall simulation
      CarSimulationController.java      1D car simulation
      FreeFallController.java           1D free fall simulation
      TwoDKinematicsController.java     Projectile motion
      LinearMomentumController.java     Two-object collision
      RotDynamicsAnimationController    Rotational dynamics
      MechanicsUtility.java             Shared physics formulas (model)
    resources/com/mycompany/kinetix/
      *.fxml                            One view per page
      styles.css                        Shared stylesheet
      sounds/                           Car horn and cannon sounds
  test/
    java/com/mycompany/kinetix/
      Kinematics1DTest.java             1D kinematics formulas
      Kinematics2DTest.java             Projectile formulas
      LinearMomentumTest.java           Momentum and collision formulas
      RotationalDynamicsTest.java       Torque, inertia, angular acceleration
```
 
### Built with
 
Java 17, JavaFX 21, Maven, JUnit 6.
 
---
 
## 4. Unit testing
 
The controller methods that contain logic call methods from `MechanicsUtility`, so the unit tests target that class. There is one test class per module, covering normal cases, edge cases (zero values, negative directions, large values) and checks that the formulas agree with each other, such as conservation of momentum and energy in collisions.
 
---
 
## 5. Teamwork summary
 
| Team member | Contributions |
|---|---|
| **Daniel Savulescu** | Main menu and application setup; the shared visual theme (`styles.css`) and logo; the **Car** and **2D kinematics (projectile)** simulations, including the cannon animation; created `MechanicsUtility` with its constants and first formulas (including the projectile formulas), and the custom acceleration interpolator used by the animations. |
| **Michael Klymchuk** | The **Free fall** simulation (height input and Earth/Moon/Mars gravity) and the **Linear momentum** simulation (two-object collision); the 1D motion selection page; the `time` formula and Javadoc for `MechanicsUtility`. |
| **Paul Djeudo** | The "Select a Unit" page; the **Rotational dynamics** simulation: the wheel and rope animation, the sliders, the live torque and moment of inertia readouts, and its styling; the moment of inertia and angular acceleration formulas, and connecting the controller to `MechanicsUtility`; the **unit tests** for all four modules and the JUnit setup. |
 
Tasks, progress and deadlines were tracked on the [Trello board](https://trello.com/b/468zdAW0). Work was done on separate branches and merged into `master` through pull requests.
