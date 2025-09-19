import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.Iterator;

public class Battle {
    // Place after NUM_TOWERS is defined
    private static int[] redSoldierSpawnCounter;
    private static int[] blueSoldierSpawnCounter;
    // Circle properties - 16 circles per team
    private static double[] redX = {100, 80, 120, 60, 140, 50, 130, 70, 110, 90, 150, 40, 160, 30, 170, 20};
    private static double[] redY = {100, 80, 120, 140, 60, 200, 180, 160, 200, 220, 80, 120, 140, 100, 60, 180};
    private static double[] blueX = {500, 480, 520, 460, 540, 550, 470, 530, 490, 510, 450, 560, 440, 570, 430, 580};
    private static double[] blueY = {200, 180, 220, 240, 160, 120, 140, 100, 180, 160, 200, 220, 140, 180, 120, 160};
    
    private static double[] redVelX = new double[16];
    private static double[] redVelY = new double[16];
    private static double[] blueVelX = new double[16];
    private static double[] blueVelY = new double[16];
    
    // Team and health properties - 16 units per team
    private static int[] redHealth = {10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10};
    private static int[] blueHealth = {10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10};
    private static boolean gameOver = false;
    private static String winner = "";
    
    // Bullet properties
    private static ArrayList<Bullet> bullets = new ArrayList<>();
    private static final double BULLET_SPEED = 4.0;
    private static final int BULLET_SIZE = 4;
    private static final int SHOOT_COOLDOWN = 30; // frames (0.5 seconds at 60fps = 2 bullets per second)
    // Staggered shooting for 16 units
    private static int[] redShootTimer = {0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22, 24, 26, 28, 30};
    private static int[] blueShootTimer = {1, 3, 5, 7, 9, 11, 13, 15, 17, 19, 21, 23, 25, 27, 29, 31};
    
    // Movement forces - attraction units only WITH RANDOMNESS
    private static final double ATTRACTION_UNIT = 0.05; // Base attraction force
    private static final double REPULSION_FORCE = 0.5;
    private static final double REPULSION_DISTANCE = 50;
    private static final double DAMPING = 0.99;
    private static final int CIRCLE_SIZE = 15; // Smaller circles for 16v16
    
    // NEW: Randomness factors for varied outcomes
    private static final double MOVEMENT_RANDOMNESS = 0.02; // Random movement factor
    private static final double ACCURACY_RANDOMNESS = 0.15; // Shooting accuracy variation
    private static final double HEALTH_RANDOMNESS = 0.2; // Health variation per unit

    // Retreat mechanics with timer - WEAKENED JST VERSION
    private static final int RETREAT_HEALTH_THRESHOLD = 5;
    private static final double RETREAT_FORCE = 0.08; // Further reduced from 0.15 to 0.08 - very gentle
    private static final int RETREAT_DURATION = 60; // 1 second at 60fps
    private static int[] redRetreatTimer = new int[16];
    private static int[] blueRetreatTimer = new int[16];
    private static boolean[] redHasRetreated = new boolean[16];
    private static boolean[] blueHasRetreated = new boolean[16];
    
    // Barycenter detection variables
    private static int stuckCounter = 0;
    private static final int STUCK_THRESHOLD = 60;
    private static final double MIN_VELOCITY = 0.5;
    private static final double BASE_RANDOM_IMPULSE = 2.0;
    private static final double MAX_RANDOM_IMPULSE = 8.0;
    
    // NEW: Tree cover system
    private static final int NUM_TREES = 8;
    private static double[] treeX = new double[NUM_TREES];
    private static double[] treeY = new double[NUM_TREES];
    private static final int TREE_SIZE = 25;
    private static final double TREE_COVER_DISTANCE = 35; // Distance to be "behind" a tree

    // NEW: Tower capture system
    private static final int NUM_TOWERS = 4;
    private static double[] towerX = new double[NUM_TOWERS];
    private static double[] towerY = new double[NUM_TOWERS];
    private static String[] towerOwner = new String[NUM_TOWERS]; // "RED", "BLUE", or "NEUTRAL"
    private static final int TOWER_SIZE = 30;
    private static final double TOWER_CAPTURE_DISTANCE = 20; // Distance to capture a tower
    private static final int SPAWN_COOLDOWN = 180; // 3 seconds between spawns at 60fps
    private static int[] towerSpawnTimer = new int[NUM_TOWERS];

    // NEW: Knight defender system
    private static final int NUM_KNIGHTS_PER_TEAM = 4; // 4 knights per team
    private static double[] redKnightX = new double[NUM_KNIGHTS_PER_TEAM];
    private static double[] redKnightY = new double[NUM_KNIGHTS_PER_TEAM];
    private static double[] blueKnightX = new double[NUM_KNIGHTS_PER_TEAM];
    private static double[] blueKnightY = new double[NUM_KNIGHTS_PER_TEAM];
    private static double[] redKnightVelX = new double[NUM_KNIGHTS_PER_TEAM];
    private static double[] redKnightVelY = new double[NUM_KNIGHTS_PER_TEAM];
    private static double[] blueKnightVelX = new double[NUM_KNIGHTS_PER_TEAM];
    private static double[] blueKnightVelY = new double[NUM_KNIGHTS_PER_TEAM];
    private static int[] redKnightHealth = new int[NUM_KNIGHTS_PER_TEAM];
    private static int[] blueKnightHealth = new int[NUM_KNIGHTS_PER_TEAM];
    private static int[] redKnightShootTimer = new int[NUM_KNIGHTS_PER_TEAM];
    private static int[] blueKnightShootTimer = new int[NUM_KNIGHTS_PER_TEAM];
    private static final int KNIGHT_SIZE = 18; // Slightly larger than regular soldiers
    private static final double KNIGHT_DEFENSE_RANGE = 80; // How far from towers knights patrol

    // NEW: Pond system that slows movement
    private static final int NUM_PONDS = 2; // 2 ponds on the battlefield
    private static double[] pondX = new double[NUM_PONDS];
    private static double[] pondY = new double[NUM_PONDS];
    private static final int POND_SIZE = 60; // Larger than trees
    private static final double POND_SLOW_FACTOR = 0.8; // Units move at 80% speed in water

    // FIXED: Add tower holding mechanics
    private static final int TOWER_HOLD_DURATION = 600; // 10 seconds at 60fps
    private static int[] towerHoldTimer = new int[NUM_TOWERS]; // How long tower has been held
    private static final int RAPID_SPAWN_COOLDOWN = 30; // 0.5 seconds for rapid spawning

    // NEW: Pond repulsion system - units get pushed out after 5 seconds
    private static final int POND_MAX_TIME = 60; // 1 second at 60fps
    private static int[] redPondTimer = new int[16]; // How long each red soldier has been in pond
    private static int[] bluePondTimer = new int[16]; // How long each blue soldier has been in pond
    private static int[] redKnightPondTimer = new int[NUM_KNIGHTS_PER_TEAM]; // Knight pond timers
    private static int[] blueKnightPondTimer = new int[NUM_KNIGHTS_PER_TEAM]; // Knight pond timers
    private static final double POND_REPULSION_FORCE = 0.3; // Force to push units out of pond

    // NEW: Victory flag system
    private static ArrayList<VictoryFlag> victoryFlags = new ArrayList<>();
    private static boolean showingVictoryFlag = false;
    private static int victoryFlagTimer = 0;
    private static final int VICTORY_FLAG_DISPLAY_TIME = 180; // 3 seconds at 60fps

    // Tower pause variables
    private static final double TOWER_PAUSE_DISTANCE = 30; // Distance to trigger pause at towers
    private static final int TOWER_PAUSE_DURATION = 120; // 2 seconds at 60fps
    private static int[] redTowerPauseTimer = new int[16]; // How long each red soldier has been paused at tower
    private static int[] blueTowerPauseTimer = new int[16]; // How long each blue soldier has been paused at tower
    private static int[] redKnightTowerPauseTimer = new int[NUM_KNIGHTS_PER_TEAM]; // Knight tower timers
    private static int[] blueKnightTowerPauseTimer = new int[NUM_KNIGHTS_PER_TEAM]; // Knight tower timers

    // Victory flag class
    static class VictoryFlag {
        double x, y;
        String team;
        
        VictoryFlag(double x, double y, String team) {
            this.x = x;
            this.y = y;
            this.team = team;
        }
    }

    // Bullet class
    static class Bullet {
        double x, y, velX, velY;
        String team;
        int shooterIndex; // Which unit shot this bullet
        int lifetime; // New: bullet lifetime in frames
        
        Bullet(double x, double y, double velX, double velY, String team, int shooterIndex) {
            this.x = x;
            this.y = y;
            this.velX = velX;
            this.velY = velY;
            this.team = team;
            this.shooterIndex = shooterIndex;
            this.lifetime = 60; // 1 second at 60fps
        }
        
        void update() {
            x += velX;
            y += velY;
            lifetime--; // Decrease lifetime each frame
        }
        
        boolean isOutOfBounds() {
            return x < 0 || x > 800 || y < 0 || y > 600; // Larger window for 16v16
        }
        
        boolean isExpired() {
            return lifetime <= 0; // New: check if bullet has expired
        }
    }
    
    public static void main(String[] args) {
        // Initialize soldier spawn counters
        redSoldierSpawnCounter = new int[NUM_TOWERS];
        blueSoldierSpawnCounter = new int[NUM_TOWERS];
        // Initialize trees, towers, ponds, and knights in strategic positions
        initializeTrees();
        initializeTowers();
        initializePonds();
        initializeKnights();
        
        JFrame frame = new JFrame("Miles' Party");
        
        // Create a custom panel for drawing
        JPanel drawingPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                
                // Draw victory flags FIRST (under everything)
                drawVictoryFlags(g);
                
                if (!gameOver) {
                    // Draw trees FIRST (behind everything)
                     drawPonds(g);
                    
                    // Draw towers SECOND
                    drawTowers(g);
                    
                    // Draw ponds THIRD (before units)
                   
                    drawTrees(g);
                    // Draw red team circles
                    for (int i = 0; i < 16; i++) {
                        if (redHealth[i] > 0) { // Only draw alive units
                            if (redRetreatTimer[i] > 0) {
                                g.setColor(new Color(150, 0, 0)); // Darker red when retreating
                            } else {
                                g.setColor(Color.RED);
                            }
                            g.fillOval((int)redX[i] - CIRCLE_SIZE/2, (int)redY[i] - CIRCLE_SIZE/2, CIRCLE_SIZE, CIRCLE_SIZE);
                            
                            // Draw unit number (only for first 9 to avoid clutter)
                            if (i < 9) {
                                g.setColor(Color.WHITE);
                                g.drawString("" + (i+1), (int)redX[i] - 3, (int)redY[i] + 3);
                            }
                            
                            // Show if unit is behind cover
                            if (isUnitBehindCover(redX[i], redY[i])) {
                                g.setColor(Color.GREEN);
                                g.drawOval((int)redX[i] - CIRCLE_SIZE/2 - 2, (int)redY[i] - CIRCLE_SIZE/2 - 2, CIRCLE_SIZE + 4, CIRCLE_SIZE + 4);
                            }
                            
                            // Show if unit is in water (blue outline)
                            if (isUnitInPond(redX[i], redY[i])) {
                                g.setColor(Color.CYAN);
                                g.drawOval((int)redX[i] - CIRCLE_SIZE/2 - 3, (int)redY[i] - CIRCLE_SIZE/2 - 3, CIRCLE_SIZE + 6, CIRCLE_SIZE + 6);
                            }
                        }
                    }
                    
                    // Draw red knights (defenders)
                    for (int i = 0; i < NUM_KNIGHTS_PER_TEAM; i++) {
                        if (redKnightHealth[i] > 0) {
                            g.setColor(new Color(200, 0, 0)); // Brighter red for knights
                            g.fillOval((int)redKnightX[i] - KNIGHT_SIZE/2, (int)redKnightY[i] - KNIGHT_SIZE/2, KNIGHT_SIZE, KNIGHT_SIZE);
                            
                            // Draw knight symbol (shield)
                            g.setColor(Color.WHITE);
                            g.drawString("K", (int)redKnightX[i] - 4, (int)redKnightY[i] + 4);
                            
                            // Draw knight outline
                            g.setColor(Color.YELLOW);
                            g.drawOval((int)redKnightX[i] - KNIGHT_SIZE/2, (int)redKnightY[i] - KNIGHT_SIZE/2, KNIGHT_SIZE, KNIGHT_SIZE);
                        }
                    }
                    
                    // Draw blue team circles
                    for (int i = 0; i < 16; i++) {
                        if (blueHealth[i] > 0) { // Only draw alive units
                            if (blueRetreatTimer[i] > 0) {
                                g.setColor(new Color(0, 0, 150)); // Darker blue when retreating
                            } else {
                                g.setColor(Color.BLUE);
                            }
                            g.fillOval((int)blueX[i] - CIRCLE_SIZE/2, (int)blueY[i] - CIRCLE_SIZE/2, CIRCLE_SIZE, CIRCLE_SIZE);
                            
                            // Draw unit number (only for first 9 to avoid clutter)
                            if (i < 9) {
                                g.setColor(Color.WHITE);
                                g.drawString("" + (i+1), (int)blueX[i] - 3, (int)blueY[i] + 3);
                            }
                            
                            // Show if unit is behind cover
                            if (isUnitBehindCover(blueX[i], blueY[i])) {
                                g.setColor(Color.GREEN);
                                g.drawOval((int)blueX[i] - CIRCLE_SIZE/2 - 2, (int)blueY[i] - CIRCLE_SIZE/2 - 2, CIRCLE_SIZE + 4, CIRCLE_SIZE + 4);
                            }
                            
                            // Show if unit is in water (blue outline)
                            if (isUnitInPond(blueX[i], blueY[i])) {
                                g.setColor(Color.CYAN);
                                g.drawOval((int)blueX[i] - CIRCLE_SIZE/2 - 3, (int)blueY[i] - CIRCLE_SIZE/2 - 3, CIRCLE_SIZE + 6, CIRCLE_SIZE + 6);
                            }
                        }
                    }
                    
                    // Draw blue knights (defenders)
                    for (int i = 0; i < NUM_KNIGHTS_PER_TEAM; i++) {
                        if (blueKnightHealth[i] > 0) {
                            g.setColor(new Color(0, 0, 200)); // Brighter blue for knights
                            g.fillOval((int)blueKnightX[i] - KNIGHT_SIZE/2, (int)blueKnightY[i] - KNIGHT_SIZE/2, KNIGHT_SIZE, KNIGHT_SIZE);
                            
                            // Draw knight symbol (shield)
                            g.setColor(Color.WHITE);
                            g.drawString("K", (int)blueKnightX[i] - 4, (int)blueKnightY[i] + 4);
                            
                            // Draw knight outline
                            g.setColor(Color.YELLOW);
                            g.drawOval((int)blueKnightX[i] - KNIGHT_SIZE/2, (int)blueKnightY[i] - KNIGHT_SIZE/2, KNIGHT_SIZE, KNIGHT_SIZE);
                            
                            // Show if knight is in water
                            if (isUnitInPond(blueKnightX[i], blueKnightY[i])) {
                                g.setColor(Color.CYAN);
                                g.drawOval((int)blueKnightX[i] - KNIGHT_SIZE/2 - 3, (int)blueKnightY[i] - KNIGHT_SIZE/2 - 3, KNIGHT_SIZE + 6, KNIGHT_SIZE + 6);
                            }
                        }
                    }
                    
                    // Draw team alive count and tower info
                    int redAlive = 0, blueAlive = 0;
                    for (int i = 0; i < 16; i++) {
                        if (redHealth[i] > 0) redAlive++;
                        if (blueHealth[i] > 0) blueAlive++;
                    }
                    
                    // Count knights alive
                    int redKnightsAlive = 0, blueKnightsAlive = 0;
                    for (int i = 0; i < NUM_KNIGHTS_PER_TEAM; i++) {
                        if (redKnightHealth[i] > 0) redKnightsAlive++;
                        if (blueKnightHealth[i] > 0) blueKnightsAlive++;
                    }
                    
                    g.setColor(Color.BLACK);
                    g.setFont(new Font("Arial", Font.BOLD, 20));
                    g.drawString("RED ARMY: " + redAlive + "/16 + " + redKnightsAlive + "K", 10, 30);
                    g.drawString("BLUE ARMY: " + blueAlive + "/16 + " + blueKnightsAlive + "K", 500, 30);
                    
                    // Draw tower control status
                    int redTowers = 0, blueTowers = 0, neutralTowers = 0;
                    for (int i = 0; i < NUM_TOWERS; i++) {
                        if (towerOwner[i].equals("RED")) redTowers++;
                        else if (towerOwner[i].equals("BLUE")) blueTowers++;
                        else neutralTowers++;
                    }
                    
                    g.setColor(Color.BLACK);
                    g.setFont(new Font("Arial", Font.BOLD, 14));
                    g.drawString("TOWERS - Red: " + redTowers + " | Blue: " + blueTowers + " | Neutral: " + neutralTowers, 200, 55);
                    
                    // Draw retreat status (simplified)
                    g.setColor(Color.BLACK);
                    g.setFont(new Font("Arial", Font.PLAIN, 14));
                    int retreatingRed = 0, retreatingBlue = 0;
                    for (int i = 0; i < 16; i++) {
                        if (redRetreatTimer[i] > 0) retreatingRed++;
                        if (blueRetreatTimer[i] > 0) retreatingBlue++;
                    }
                    
                    if (retreatingRed > 0) {
                        g.drawString("RED retreating: " + retreatingRed, 10, 75);
                    }
                    if (retreatingBlue > 0) {
                        g.drawString("BLUE retreating: " + retreatingBlue, 500, 75);
                    }
                    
                   
                    // Draw bullets
                    for (Bullet bullet : bullets) {
                        if (bullet.team.equals("RED")) {
                            g.setColor(Color.RED);
                        } else {
                            g.setColor(Color.BLUE);
                        }
                        g.fillOval((int)bullet.x - BULLET_SIZE/2, (int)bullet.y - BULLET_SIZE/2, 
                                 BULLET_SIZE, BULLET_SIZE);
                    }
                    
                } else {
                    // Game over screen - modified to NOT show "TEAM WINS" text
                    if (!showingVictoryFlag) {
                        g.setColor(Color.WHITE);
                        g.setFont(new Font("Arial", Font.PLAIN, 24));
                        g.drawString("Press R to restart the war", 280, 350);
                    }
                }
            }
        };
        
        // Add key listener for restart only
        drawingPanel.setFocusable(true);
        drawingPanel.addKeyListener(new KeyListener() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (gameOver && e.getKeyCode() == KeyEvent.VK_R) {
                    restartGame();
                }
            }
            
            @Override
            public void keyReleased(KeyEvent e) {}
            
            @Override
            public void keyTyped(KeyEvent e) {}
        });
        
        // Create components
        JLabel label = new JLabel("RED vs BLUE MASSIVE WAR - 16v16 Auto-shooting CHAOS!", JLabel.CENTER);
        JButton button = new JButton("Restart War");
        
        // Add button action to restart
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                restartGame();
            }
        });
        
        // Create timer for animation
        Timer timer = new Timer(16, new ActionListener() { // ~60 FPS
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!gameOver) {
                    updatePhysics();
                    updateKnightPhysics();
                    updateBullets();
                    updateShootTimers();
                    updateKnightShootTimers();
                    updateRetreatTimers();
                    updateTowers();
                    handleAutoShooting();
                    handleKnightShooting();
                    checkGameOver();
                }
                drawingPanel.repaint();
            }
        });
        timer.start();
        
        // Layout the components
        frame.setLayout(new BorderLayout());
        frame.add(drawingPanel, BorderLayout.CENTER);
        frame.add(label, BorderLayout.NORTH);
        frame.add(button, BorderLayout.SOUTH);
        
        // Set window properties - much larger for 16v16
        frame.setSize(800, 650);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        
        // Make the window visible
        frame.setVisible(true);
        drawingPanel.requestFocus();
    }
    
    // NEW: Initialize trees in strategic positions
    private static void initializeTrees() {
        for (int i = 0; i < NUM_TREES; i++) {
            // Place trees in middle area of battlefield
            treeX[i] = 200 + Math.random() * 400; // X between 200-600
            treeY[i] = 100 + Math.random() * 400; // Y between 100-500
            
            // Make sure trees aren't too close to each other
            for (int j = 0; j < i; j++) {
                double dist = Math.sqrt(Math.pow(treeX[i] - treeX[j], 2) + Math.pow(treeY[i] - treeY[j], 2));
                if (dist < TREE_SIZE * 2) {
                    i--; // Retry this tree position
                    break;
                }
            }
        }
    }
     
    // NEW: Initialize towers in strategic positions
    private static void initializeTowers() {
        // Place 4 towers in strategic positions around the map
        towerX[0] = 150; towerY[0] = 150; // Top-left area
        towerX[1] = 650; towerY[1] = 150; // Top-right area
        towerX[2] = 150; towerY[2] = 450; // Bottom-left area
        towerX[3] = 650; towerY[3] = 450; // Bottom-right area
        
        // All towers start neutral
        for (int i = 0; i < NUM_TOWERS; i++) {
            towerOwner[i] = "NEUTRAL";
            towerSpawnTimer[i] = 0;
            towerHoldTimer[i] = 0; // NEW: Initialize hold timer
        }
    }
     
    // FIXED: Initialize knights with specific tower assignments
    private static void initializeKnights() {
        // Place knights near starting towers with specific assignments
        for (int i = 0; i < NUM_KNIGHTS_PER_TEAM; i++) {
            // Red knights - each knight assigned to specific towers
            if (i == 0) {
                // Knight 0 guards tower 0 (top-left)
                redKnightX[i] = towerX[0] + (Math.random() - 0.5) * 40;
                redKnightY[i] = towerY[0] + (Math.random() - 0.5) * 40;
            } else if (i == 1) {
                // Knight 1 also guards tower 0 (top-left)
                redKnightX[i] = towerX[0] + (Math.random() - 0.5) * 40;
                redKnightY[i] = towerY[0] + (Math.random() - 0.5) * 40;
            } else if (i == 2) {
                // Knight 2 guards tower 2 (bottom-left)
                redKnightX[i] = towerX[2] + (Math.random() - 0.5) * 40;
                redKnightY[i] = towerY[2] + (Math.random() - 0.5) * 40;
            } else {
                // Knight 3 also guards tower 2 (bottom-left)
                redKnightX[i] = towerX[2] + (Math.random() - 0.5) * 40;
                redKnightY[i] = towerY[2] + (Math.random() - 0.5) * 40;
            }
            // Initialize knight stats - knights are stronger than regular soldiers
            redKnightHealth[i] = 15; // More health than regular soldiers
            blueKnightHealth[i] = 15;
            redKnightVelX[i] = 0;
            redKnightVelY[i] = 0;
            blueKnightVelX[i] = 0;
            blueKnightVelY[i] = 0;
            redKnightShootTimer[i] = (int)(Math.random() * 20); // Faster shooting
            blueKnightShootTimer[i] = (int)(Math.random() * 20);
        }
         
        for (int i = 0; i < NUM_KNIGHTS_PER_TEAM; i++) {
            // Blue knights - each knight assigned to specific towers
            if (i == 0) {
                // Knight 0 guards tower 1 (top-right)
                blueKnightX[i] = towerX[1] + (Math.random() - 0.5) * 40;
                blueKnightY[i] = towerY[1] + (Math.random() - 0.5) * 40;
            } else if (i == 1) {
                // Knight 1 also guards tower 1 (top-right)
                blueKnightX[i] = towerX[1] + (Math.random() - 0.5) * 40;
                blueKnightY[i] = towerY[1] + (Math.random() - 0.5) * 40;
            } else if (i == 2) {
                // Knight 2 guards tower 3 (bottom-right)
                blueKnightX[i] = towerX[3] + (Math.random() - 0.5) * 40;
                blueKnightY[i] = towerY[3] + (Math.random() - 0.5) * 40;
            } else {
                // Knight 3 also guards tower 3 (bottom-right)
                blueKnightX[i] = towerX[3] + (Math.random() - 0.5) * 40;
                blueKnightY[i] = towerY[3] + (Math.random() - 0.5) * 40;
            }
            
            // Initialize knight stats - knights are stronger than regular soldiers
            redKnightHealth[i] = 15; // More health than regular soldiers
            blueKnightHealth[i] = 15;
            redKnightVelX[i] = 0;
            redKnightVelY[i] = 0;
            blueKnightVelX[i] = 0;
            blueKnightVelY[i] = 0;
            redKnightShootTimer[i] = (int)(Math.random() * 20); // Faster shooting
            blueKnightShootTimer[i] = (int)(Math.random() * 20);
        }
    }
    
    // NEW: Initialize ponds in strategic locations
    // Replace the initializePonds method (around line 482) with this randomized version:
    

private static void initializePonds() {
    for (int p = 0; p < NUM_PONDS; p++) {
        boolean validPosition = false;
        int attempts = 0;
        
        while (!validPosition && attempts < 50) {
            // Random positions in middle battlefield area (like trees)
            pondX[p] = 150 + Math.random() * 500; // X between 150-650
            pondY[p] = 100 + Math.random() * 400; // Y between 100-500
            
            validPosition = true;
            
            // Make sure ponds don't overlap with towers
            for (int t = 0; t < NUM_TOWERS; t++) {
                double distToTower = Math.sqrt(Math.pow(pondX[p] - towerX[t], 2) + Math.pow(pondY[p] - towerY[t], 2));
                if (distToTower < POND_SIZE/2 + TOWER_SIZE/2 + 20) { // 20 unit buffer
                    validPosition = false;
                    break;
                }
            }
            
            // Make sure ponds don't overlap with trees
            if (validPosition) {
                for (int tr = 0; tr < NUM_TREES; tr++) {
                    double distToTree = Math.sqrt(Math.pow(pondX[p] - treeX[tr], 2) + Math.pow(pondY[p] - treeY[tr], 2));
                    if (distToTree < POND_SIZE/2 + TREE_SIZE/2 + 10) { // 10 unit buffer
                        validPosition = false;
                        break;
                    }
                }
            }
            
            // Make sure ponds don't overlap with each other
            if (validPosition) {
                for (int otherPond = 0; otherPond < p; otherPond++) {
                    double distToPond = Math.sqrt(Math.pow(pondX[p] - pondX[otherPond], 2) + Math.pow(pondY[p] - pondY[otherPond], 2));
                    if (distToPond < POND_SIZE + 20) { // 20 unit buffer between ponds
                        validPosition = false;
                        break;
                    }
                }
            }
            
            attempts++;
        }
        
        // If we couldn't find a good spot after 50 attempts, use fallback positions
        if (!validPosition) {
            if (p == 0) {
                pondX[p] = 300; 
                pondY[p] = 250;
            } else {
                pondX[p] = 500; 
                pondY[p] = 350;
            }
        }
    }
}
    
    // NEW: Draw victory flags
    private static void drawVictoryFlags(Graphics g) {
        for (VictoryFlag flag : victoryFlags) {
            // Draw flagpole (black)
            g.setColor(Color.BLACK);
            g.fillRect((int)flag.x - 2, (int)flag.y - 40, 4, 40);
            
            // Draw flag based on team
            if (flag.team.equals("RED")) {
                g.setColor(Color.RED);
            } else {
                g.setColor(Color.BLUE);
            }
            g.fillRect((int)flag.x, (int)flag.y - 35, 25, 15);
            
            // Draw flag outline
            g.setColor(Color.BLACK);
            g.drawRect((int)flag.x, (int)flag.y - 35, 25, 15);
            
            // Add victory text on flag
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 8));
            g.drawString("WIN", (int)flag.x + 2, (int)flag.y - 26);
        }
    }
    
    // NEW: Check if unit is near a tower
    private static boolean isUnitNearTower(double unitX, double unitY) {
        for (int i = 0; i < NUM_TOWERS; i++) {
            double dist = Math.sqrt(Math.pow(unitX - towerX[i], 2) + Math.pow(unitY - towerY[i], 2));
            if (dist <= TOWER_PAUSE_DISTANCE) {
                return true;
            }
        }
        return false;
    }
    
    // NEW: Check if unit is in a pond
    private static boolean isUnitInPond(double unitX, double unitY) {
        for (int i = 0; i < NUM_PONDS; i++) {
            double dist = Math.sqrt(Math.pow(unitX - pondX[i], 2) + Math.pow(unitY - pondY[i], 2));
            if (dist <= POND_SIZE/2) {
                return true;
            }
        }
        return false;
    }
    
    // NEW: Check if unit is behind tree cover
    private static boolean isUnitBehindCover(double unitX, double unitY) {
        for (int i = 0; i < NUM_TREES; i++) {
            double dist = Math.sqrt(Math.pow(unitX - treeX[i], 2) + Math.pow(unitY - treeY[i], 2));
            if (dist <= TREE_COVER_DISTANCE) {
                return true;
            }
        }
        return false;
    }
    
    // NEW: Check if shot is blocked by tree
    private static boolean isShotBlockedByTree(double shooterX, double shooterY, double targetX, double targetY) {
        for (int i = 0; i < NUM_TREES; i++) {
            // Check if tree is between shooter and target
            double treeDistFromShooter = Math.sqrt(Math.pow(shooterX - treeX[i], 2) + Math.pow(shooterY - treeY[i], 2));
            double treeDistFromTarget = Math.sqrt(Math.pow(targetX - treeX[i], 2) + Math.pow(targetY - treeY[i], 2));
            double shooterToTargetDist = Math.sqrt(Math.pow(shooterX - targetX, 2) + Math.pow(shooterY - targetY, 2));
            
            // If tree is roughly between shooter and target
            if (treeDistFromShooter + treeDistFromTarget <= shooterToTargetDist + TREE_SIZE/2) {
                // Check if line of sight passes through tree
                double lineToTreeDist = distanceFromPointToLine(shooterX, shooterY, targetX, targetY, treeX[i], treeY[i]);
                if (lineToTreeDist <= TREE_SIZE/2) {
                    return true; // Shot is blocked
                }
            }
        }
        return false;
    }
          
    // Helper method: Calculate distance from point to line
    private static double distanceFromPointToLine(double x1, double y1, double x2, double y2, double px, double py) {
        double A = px - x1;
        double B = py - y1;
        double C = x2 - x1;
        double D = y2 - y1;
        
        double dot = A * C + B * D;
        double lenSq = C * C + D * D;
        
        if (lenSq == 0) return Math.sqrt(A * A + B * B);
        
        double param = dot / lenSq;
        
        double xx, yy;
        if (param < 0) {
            xx = x1;
            yy = y1;
        } else if (param > 1) {
            xx = x2;
            yy = y2;
        } else {
            xx = x1 + param * C;
            yy = y1 + param * D;
        }
        
        double dx = px - xx;
        double dy = py - yy;
        return Math.sqrt(dx * dx + dy * dy);
    }
    
    // MODIFIED: Enhanced physics to seek cover when wounded
    private static void updatePhysics() {
        // Update physics for each red unit - all 16
        for (int r = 0; r < 16; r++) {
            if (redHealth[r] <= 0) continue; // Skip dead units
            
            boolean redRetreating = redRetreatTimer[r] > 0;
            boolean redWounded = redHealth[r] <= 3; // Consider wounded if health <= 3
            
            // NEW: Check pond status and update timer
            boolean inPond = isUnitInPond(redX[r], redY[r]);
            if (inPond) {
                redPondTimer[r]++;
            } else {
                redPondTimer[r] = 0; // Reset timer when out of pond
            }
            
            // NEW: Check tower status and update timer
            boolean nearTower = isUnitNearTower(redX[r], redY[r]);
            if (nearTower) {
                redTowerPauseTimer[r]++;
            } else {
                redTowerPauseTimer[r] = 0; // Reset timer when away from tower
            }
            
            // Find nearest blue enemy for attraction/retreat
            int nearestBlue = findNearestEnemy(redX[r], redY[r], "BLUE");
            if (nearestBlue != -1) {
                double dx = blueX[nearestBlue] - redX[r];
                double dy = blueY[nearestBlue] - redY[r];
                double distance = Math.sqrt(dx * dx + dy * dy);
                
                if (distance > 1) {
                    double dirX = dx / distance;
                    double dirY = dy / distance;
                    
                    // Base attraction/retreat force
                    double forceX, forceY;
                    if (redRetreating || (redWounded && !isUnitBehindCover(redX[r], redY[r]))) {
                        if (redWounded) {
                            // Wounded units seek nearest tree cover
                            int nearestTree = findNearestTree(redX[r], redY[r]);
                            if (nearestTree != -1) {
                                double treeDx = treeX[nearestTree] - redX[r];
                                double treeDy = treeY[nearestTree] - redY[r];
                                double treeDist = Math.sqrt(treeDx * treeDx + treeDy * treeDy);
                                if (treeDist > 1) {
                                    forceX = (treeDx / treeDist) * ATTRACTION_UNIT * 2; // 2x speed to cover
                                    forceY = (treeDy / treeDist) * ATTRACTION_UNIT * 2;
                                } else {
                                    forceX = forceY = 0; // Stay at tree
                                }
                            } else {
                                // No trees, retreat normally
                                forceX = -dirX * RETREAT_FORCE;
                                forceY = -dirY * RETREAT_FORCE;
                            }
                        } else {
                            // Normal retreat
                            double retreatMultiplier = 1.2;
                            forceX = -dirX * RETREAT_FORCE * retreatMultiplier;
                            forceY = -dirY * RETREAT_FORCE * retreatMultiplier;
                        }
                    } else {
                        // Normal fighting - charge toward enemy
                        forceX = dirX * ATTRACTION_UNIT;
                        forceY = dirY * ATTRACTION_UNIT;
                    }
                    
                    // Add random movement for unpredictability
                    double randomX = (Math.random() - 0.5) * MOVEMENT_RANDOMNESS;
                    double randomY = (Math.random() - 0.5) * MOVEMENT_RANDOMNESS;
                    
                    redVelX[r] += forceX + randomX;
                    redVelY[r] += forceY + randomY;
                }
            }
            
            // NEW: Pond effects - slowdown initially, then repulsion after 5 seconds
            if (inPond) {
                if (redPondTimer[r] < POND_MAX_TIME) {
                    // First 5 seconds: slowdown effect
                    redVelX[r] *= POND_SLOW_FACTOR;
                    redVelY[r] *= POND_SLOW_FACTOR;
                } else {
                    // After 5 seconds: repulsion effect - push out of pond
                    int nearestPond = findNearestPond(redX[r], redY[r]);
                    if (nearestPond != -1) {
                        double repelDx = redX[r] - pondX[nearestPond];
                        double repelDy = redY[r] - pondY[nearestPond];
                        double repelDist = Math.sqrt(repelDx * repelDx + repelDy * repelDy);
                        
                        if (repelDist > 1) {
                            double repelDirX = repelDx / repelDist;
                            double repelDirY = repelDy / repelDist;
                            
                            // Strong repulsion force to push unit out
                            redVelX[r] += repelDirX * POND_REPULSION_FORCE;
                            redVelY[r] += repelDirY * POND_REPULSION_FORCE;
                        }
                    }
                }
            }
            
            // NEW: Tower effects - attract for 2 seconds instead of pause
            if (nearTower && redTowerPauseTimer[r] < TOWER_PAUSE_DURATION) {
                // Find which tower this soldier is near
                int closestTower = findClosestTower(redX[r], redY[r]);
                if (closestTower != -1) {
                    // Strong attraction to tower center
                    double dx = towerX[closestTower] - redX[r];
                    double dy = towerY[closestTower] - redY[r];
                    double distance = Math.sqrt(dx * dx + dy * dy);
                    
                    if (distance > 1) {
                        double dirX = dx / distance;
                        double dirY = dy / distance;
                        
                        // Add strong attraction force to tower (doesn't replace normal movement)
                        redVelX[r] += dirX * ATTRACTION_UNIT * 3.0; // 3x attraction to towers
                        redVelY[r] += dirY * ATTRACTION_UNIT * 3.0;
                    }
                }
                // DON'T continue - let normal movement logic also run
            }
            
            // Apply damping
            redVelX[r] *= DAMPING;
            redVelY[r] *= DAMPING;
            
            // Update position
            redX[r] += redVelX[r];
            redY[r] += redVelY[r];
            
            // Keep within bounds - larger battlefield
            redX[r] = Math.max(CIRCLE_SIZE/2, Math.min(780 - CIRCLE_SIZE/2, redX[r]));
            redY[r] = Math.max(CIRCLE_SIZE/2, Math.min(580 - CIRCLE_SIZE/2, redY[r]));
        }
        
        // Update physics for each blue unit - all 16 (SAME LOGIC WITH POND REPULSION)
        for (int b = 0; b < 16; b++) {
            if (blueHealth[b] <= 0) continue;
            
            boolean blueRetreating = blueRetreatTimer[b] > 0;
            boolean blueWounded = blueHealth[b] <= 3;
            
            // NEW: Check pond status and update timer
            boolean inPond = isUnitInPond(blueX[b], blueY[b]);
            if (inPond) {
                bluePondTimer[b]++;
            } else {
                bluePondTimer[b] = 0; // Reset timer when out of pond
            }
            
            // NEW: Check tower status and update timer
            boolean nearTower = isUnitNearTower(blueX[b], blueY[b]);
            if (nearTower) {
                blueTowerPauseTimer[b]++;
            } else {
                blueTowerPauseTimer[b] = 0; // Reset timer when away from tower
            }
            
            int nearestRed = findNearestEnemy(blueX[b], blueY[b], "RED");
            if (nearestRed != -1) {
                double dx = redX[nearestRed] - blueX[b];
                double dy = redY[nearestRed] - blueY[b];
                double distance = Math.sqrt(dx * dx + dy * dy);
                
                if (distance > 1) {
                    double dirX = dx / distance;
                    double dirY = dy / distance;
                    
                    // Base attraction/retreat force
                    double forceX, forceY;
                    if (blueRetreating || (blueWounded && !isUnitBehindCover(blueX[b], blueY[b]))) {
                        if (blueWounded) {
                            // Wounded units seek nearest tree cover
                            int nearestTree = findNearestTree(blueX[b], blueY[b]);
                            if (nearestTree != -1) {
                                double treeDx = treeX[nearestTree] - blueX[b];
                                double treeDy = treeY[nearestTree] - blueY[b];
                                double treeDist = Math.sqrt(treeDx * treeDx + treeDy * treeDy);
                                if (treeDist > 1) {
                                    forceX = (treeDx / treeDist) * ATTRACTION_UNIT * 2;
                                    forceY = (treeDy / treeDist) * ATTRACTION_UNIT * 2;
                                } else {
                                    forceX = forceY = 0;
                                }
                            } else {
                                // No trees, retreat normally
                                forceX = -dirX * RETREAT_FORCE;
                                forceY = -dirY * RETREAT_FORCE;
                            }
                        } else {
                            // Normal retreat
                            forceX = -dirX * RETREAT_FORCE;
                            forceY = -dirY * RETREAT_FORCE;
                        }
                    } else {
                        // Normal fighting - charge toward enemy
                        forceX = dirX * ATTRACTION_UNIT;
                        forceY = dirY * ATTRACTION_UNIT;
                    }
                    
                    double randomX = (Math.random() - 0.5) * MOVEMENT_RANDOMNESS;
                    double randomY = (Math.random() - 0.5) * MOVEMENT_RANDOMNESS;
                    
                    blueVelX[b] += forceX + randomX;
                    blueVelY[b] += forceY + randomY;
                }
            }
            
            // NEW: Pond effects - slowdown initially, then repulsion after 5 seconds
            if (inPond) {
                if (bluePondTimer[b] < POND_MAX_TIME) {
                    // First 5 seconds: slowdown effect
                    blueVelX[b] *= POND_SLOW_FACTOR;
                    blueVelY[b] *= POND_SLOW_FACTOR;
                } else {
                    // After 5 seconds: repulsion effect - push out of pond
                    int nearestPond = findNearestPond(blueX[b], blueY[b]);
                    if (nearestPond != -1) {
                        double repelDx = blueX[b] - pondX[nearestPond];
                        double repelDy = blueY[b] - pondY[nearestPond];
                        double repelDist = Math.sqrt(repelDx * repelDx + repelDy * repelDy);
                        
                        if (repelDist > 1) {
                            double repelDirX = repelDx / repelDist;
                            double repelDirY = repelDy / repelDist;
                            
                            // Strong repulsion force to push unit out
                            blueVelX[b] += repelDirX * POND_REPULSION_FORCE;
                            blueVelY[b] += repelDirY * POND_REPULSION_FORCE;
                        }
                    }
                }
            }
            
            // NEW: Tower effects - attract for 2 seconds instead of pause
            if (nearTower && blueTowerPauseTimer[b] < TOWER_PAUSE_DURATION) {
                // Find which tower this soldier is near
                int closestTower = findClosestTower(blueX[b], blueY[b]);
                if (closestTower != -1) {
                    // Strong attraction to tower center
                    double dx = towerX[closestTower] - blueX[b];
                    double dy = towerY[closestTower] - blueY[b];
                    double distance = Math.sqrt(dx * dx + dy * dy);
                    
                    if (distance > 1) {
                        double dirX = dx / distance;
                        double dirY = dy / distance;
                        
                        // Add strong attraction force to tower (doesn't replace normal movement)
                        blueVelX[b] += dirX * ATTRACTION_UNIT * 3.0; // 3x attraction to towers
                        blueVelY[b] += dirY * ATTRACTION_UNIT * 3.0;
                    }
                }
                // DON'T continue - let normal movement logic also run
            }
            
            blueVelX[b] *= DAMPING;
            blueVelY[b] *= DAMPING;
            
            blueX[b] += blueVelX[b];
            blueY[b] += blueVelY[b];
            
            blueX[b] = Math.max(CIRCLE_SIZE/2, Math.min(780 - CIRCLE_SIZE/2, blueX[b]));
            blueY[b] = Math.max(CIRCLE_SIZE/2, Math.min(580 - CIRCLE_SIZE/2, blueY[b]));
        }
    }
     
    // NEW: Find which tower is closest to a unit
    private static int findClosestTower(double unitX, double unitY) {
        int closest = -1;
        double minDistance = Double.MAX_VALUE;
        
        for (int i = 0; i < NUM_TOWERS; i++) {
            double dist = Math.sqrt(Math.pow(unitX - towerX[i], 2) + Math.pow(unitY - towerY[i], 2));
            if (dist <= TOWER_PAUSE_DISTANCE && dist < minDistance) {
                minDistance = dist;
                closest = i;
            }
        }
        
        return closest;
    }
      
    
    // MODIFIED: Knight physics with pond repulsion
    private static void updateKnightPhysics() {
        // Update red knights
        for (int k = 0; k < NUM_KNIGHTS_PER_TEAM; k++) {
            if (redKnightHealth[k] <= 0) continue;
            
            // NEW: Check pond status and update timer for knights
            boolean inPond = isUnitInPond(redKnightX[k], redKnightY[k]);
            if (inPond) {
                redKnightPondTimer[k]++;
            } else {
                redKnightPondTimer[k] = 0; // Reset timer when out of pond
            }
            
            // NEW: Check tower status and update timer for knights
            boolean nearTower = isUnitNearTower(redKnightX[k], redKnightY[k]);
            if (nearTower) {
                redKnightTowerPauseTimer[k]++;
            } else {
                redKnightTowerPauseTimer[k] = 0;
            }
            
            // Find nearest enemy (soldier or knight)
            int nearestEnemy = findNearestEnemyToKnight(redKnightX[k], redKnightY[k], "BLUE");
            
            if (nearestEnemy != -1) {
                double targetX, targetY;
                
                if (nearestEnemy >= 100) {
                    // Target is a knight
                    int knightIndex = nearestEnemy - 100;
                    targetX = blueKnightX[knightIndex];
                    targetY = blueKnightY[knightIndex];
                } else {
                    // Target is a soldier
                    targetX = blueX[nearestEnemy];
                    targetY = blueY[nearestEnemy];
                }
                
                // Calculate distance to enemy
                double enemyDx = targetX - redKnightX[k];
                double enemyDy = targetY - redKnightY[k];
                double enemyDistance = Math.sqrt(enemyDx * enemyDx + enemyDy * enemyDy);
                
                // ALWAYS chase enemies aggressively
                if (enemyDistance > 1) {
                    double enemyDirX = enemyDx / enemyDistance;
                    double enemyDirY = enemyDy / enemyDistance;
                    redKnightVelX[k] += enemyDirX * ATTRACTION_UNIT * 2.0; // 2x speed - very aggressive
                    redKnightVelY[k] += enemyDirY * ATTRACTION_UNIT * 2.0;
                }

            } else {
                // No enemies found, move toward nearest enemy tower to capture
                int nearestEnemyTower = -1;
                double minTowerDistance = Double.MAX_VALUE;
                
                for (int t = 0; t < NUM_TOWERS; t++) {
                    if (towerOwner[t].equals("BLUE") || towerOwner[t].equals("NEUTRAL")) {
                        double dist = Math.sqrt(Math.pow(redKnightX[k] - towerX[t], 2) + Math.pow(redKnightY[k] - towerY[t], 2));
                        if (dist < minTowerDistance) {
                            minTowerDistance = dist;
                            nearestEnemyTower = t;
                        }
                    }
                }
                
                if (nearestEnemyTower != -1) {
                    double dx = towerX[nearestEnemyTower] - redKnightX[k];
                    double dy = towerY[nearestEnemyTower] - redKnightY[k];
                    double distance = Math.sqrt(dx * dx + dy * dy);
                    
                    if (distance > 1) {
                        double dirX = dx / distance;
                        double dirY = dy / distance;
                        redKnightVelX[k] += dirX * ATTRACTION_UNIT * 1.5; // Move toward enemy towers
                        redKnightVelY[k] += dirY * ATTRACTION_UNIT * 1.5;
                    }
                }
            }
            
            // NEW: Pond effects for knights - slowdown initially, then repulsion after 5 seconds
            if (inPond) {
                if (redKnightPondTimer[k] < POND_MAX_TIME) {
                    // First 5 seconds: slowdown effect
                    redKnightVelX[k] *= POND_SLOW_FACTOR;
                    redKnightVelY[k] *= POND_SLOW_FACTOR;
                } else {
                    // After 5 seconds: repulsion effect - push out of pond
                    int nearestPond = findNearestPond(redKnightX[k], redKnightY[k]);
                    if (nearestPond != -1) {
                        double repelDx = redKnightX[k] - pondX[nearestPond];
                        double repelDy = redKnightY[k] - pondY[nearestPond];
                        double repelDist = Math.sqrt(repelDx * repelDx + repelDy * repelDy);
                        
                        if (repelDist > 1) {
                            double repelDirX = repelDx / repelDist;
                            double repelDirY = repelDy / repelDist;
                            
                            // Strong repulsion force to push knight out
                            redKnightVelX[k] += repelDirX * POND_REPULSION_FORCE;
                            redKnightVelY[k] += repelDirY * POND_REPULSION_FORCE;
                        }
                    }
                }
            }
            
            // NEW: Tower effects for knights - attract for 2 seconds instead of pause
            if (nearTower && redKnightTowerPauseTimer[k] < TOWER_PAUSE_DURATION) {
                int closestTower = findClosestTower(redKnightX[k], redKnightY[k]);
                if (closestTower != -1) {
                    double dx = towerX[closestTower] - redKnightX[k];
                    double dy = towerY[closestTower] - redKnightY[k];
                    double distance = Math.sqrt(dx * dx + dy * dy);
                    
                    if (distance > 1) {
                        double dirX = dx / distance;
                        double dirY = dy / distance;
                        redKnightVelX[k] += dirX * ATTRACTION_UNIT * 3.0;
                        redKnightVelY[k] += dirY * ATTRACTION_UNIT * 3.0;
                    }
                }
                // DON'T continue - let normal movement logic also run
            }
            
            // Apply damping
            redKnightVelX[k] *= DAMPING;
            redKnightVelY[k] *= DAMPING;
            
            // Update position
            redKnightX[k] += redKnightVelX[k];
            redKnightY[k] += redKnightVelY[k];
            
            // Keep within bounds
            redKnightX[k] = Math.max(KNIGHT_SIZE/2, Math.min(780 - KNIGHT_SIZE/2, redKnightX[k]));
            redKnightY[k] = Math.max(KNIGHT_SIZE/2, Math.min(580 - KNIGHT_SIZE/2, redKnightY[k]));
        }
        
        // Update blue knights (same logic with pond repulsion)
        for (int k = 0; k < NUM_KNIGHTS_PER_TEAM; k++) {
            if (blueKnightHealth[k] <= 0) continue;
            
            // NEW: Check pond status and update timer for knights
            boolean inPond = isUnitInPond(blueKnightX[k], blueKnightY[k]);
            if (inPond) {
                blueKnightPondTimer[k]++;
            } else {
                blueKnightPondTimer[k] = 0; // Reset timer when out of pond
            }
            
            // NEW: Check tower status and update timer for knights
            boolean nearTower = isUnitNearTower(blueKnightX[k], blueKnightY[k]);
            if (nearTower) {
                blueKnightTowerPauseTimer[k]++;
            } else {
                blueKnightTowerPauseTimer[k] = 0; // Reset timer when away from tower
            }
            
            int nearestEnemy = findNearestEnemyToKnight(blueKnightX[k], blueKnightY[k], "RED");
            
            if (nearestEnemy != -1) {
                double targetX, targetY;
                
                if (nearestEnemy >= 100) {
                    // Target is a knight
                    int knightIndex = nearestEnemy - 100;
                    targetX = redKnightX[knightIndex];
                    targetY = redKnightY[knightIndex];
                } else {
                    // Target is a soldier
                    targetX = redX[nearestEnemy];
                    targetY = redY[nearestEnemy];
                }
                
                double enemyDx = targetX - blueKnightX[k];
                double enemyDy = targetY - blueKnightY[k];
                double enemyDistance = Math.sqrt(enemyDx * enemyDx + enemyDy * enemyDy);
                
                if (enemyDistance > 1) {
                    double enemyDirX = enemyDx / enemyDistance;
                    double enemyDirY = enemyDy / enemyDistance;
                    blueKnightVelX[k] += enemyDirX * ATTRACTION_UNIT * 2.0; // Very aggressive
                    blueKnightVelY[k] += enemyDirY * ATTRACTION_UNIT * 2.0;
                }
            } else {
                // Move toward nearest enemy tower to capture
                int nearestEnemyTower = -1;
                double minTowerDistance = Double.MAX_VALUE;
                
                for (int t = 0; t < NUM_TOWERS; t++) {
                    if (towerOwner[t].equals("RED") || towerOwner[t].equals("NEUTRAL")) {
                        double dist = Math.sqrt(Math.pow(blueKnightX[k] - towerX[t], 2) + Math.pow(blueKnightY[k] - towerY[t], 2));
                        if (dist < minTowerDistance) {
                            minTowerDistance = dist;
                            nearestEnemyTower = t;
                        }
                    }
                }
                
                if (nearestEnemyTower != -1) {
                    double dx = towerX[nearestEnemyTower] - blueKnightX[k];
                    double dy = towerY[nearestEnemyTower] - blueKnightY[k];
                    double distance = Math.sqrt(dx * dx + dy * dy);
                    
                    if (distance > 1) {
                        double dirX = dx / distance;
                        double dirY = dy / distance;
                        blueKnightVelX[k] += dirX * ATTRACTION_UNIT * 1.5;
                        blueKnightVelY[k] += dirY * ATTRACTION_UNIT * 1.5;
                    }
                }
            }
            
            // NEW: Pond effects for knights - slowdown initially, then repulsion after 5 seconds
            if (inPond) {
                if (blueKnightPondTimer[k] < POND_MAX_TIME) {
                    // First 5 seconds: slowdown effect
                    blueKnightVelX[k] *= POND_SLOW_FACTOR;
                    blueKnightVelY[k] *= POND_SLOW_FACTOR;
                } else {
                    // After 5 seconds: repulsion effect - push out of pond
                    int nearestPond = findNearestPond(blueKnightX[k], blueKnightY[k]);
                    if (nearestPond != -1) {
                        double repelDx = blueKnightX[k] - pondX[nearestPond];
                        double repelDy = blueKnightY[k] - pondY[nearestPond];
                        double repelDist = Math.sqrt(repelDx * repelDx + repelDy * repelDy);
                        
                        if (repelDist > 1) {
                            double repelDirX = repelDx / repelDist;
                            double repelDirY = repelDy / repelDist;
                            
                            // Strong repulsion force to push knight out
                            blueKnightVelX[k] += repelDirX * POND_REPULSION_FORCE;
                            blueKnightVelY[k] += repelDirY * POND_REPULSION_FORCE;
                        }
                    }
                }
            }
            
            // NEW: Tower effects for knights - attract for 2 seconds instead of pause
            if (nearTower && blueKnightTowerPauseTimer[k] < TOWER_PAUSE_DURATION) {
                int closestTower = findClosestTower(blueKnightX[k], blueKnightY[k]);
                if (closestTower != -1) {
                    double dx = towerX[closestTower] - blueKnightX[k];
                    double dy = towerY[closestTower] - blueKnightY[k];
                    double distance = Math.sqrt(dx * dx + dy * dy);
                    
                    if (distance > 1) {
                        double dirX = dx / distance;
                        double dirY = dy / distance;
                        blueKnightVelX[k] += dirX * ATTRACTION_UNIT * 3.0;
                        blueKnightVelY[k] += dirY * ATTRACTION_UNIT * 3.0;
                    }
                }
                // DON'T continue - let normal movement logic also run
            }
            
            blueKnightVelX[k] *= DAMPING;
            blueKnightVelY[k] *= DAMPING;
            
            blueKnightX[k] += blueKnightVelX[k];
            blueKnightY[k] += blueKnightVelY[k];
            
            // Keep within bounds
            blueKnightX[k] = Math.max(KNIGHT_SIZE/2, Math.min(780 - KNIGHT_SIZE/2, blueKnightX[k]));
            blueKnightY[k] = Math.max(KNIGHT_SIZE/2, Math.min(580 - KNIGHT_SIZE/2, blueKnightY[k]));
        }
    }
    
    // FIXED: Knights target ALL enemies including other knights
    private static int findNearestEnemyToKnight(double x, double y, String enemyTeam) {
        int nearestSoldier = -1;
        int nearestKnight = -1;
        double minSoldierDistance = Double.MAX_VALUE;
        double minKnightDistance = Double.MAX_VALUE;
        
        if (enemyTeam.equals("BLUE")) {
            // Find nearest blue soldier
            for (int i = 0; i < 16; i++) {
                if (blueHealth[i] > 0) {
                    double dist = Math.sqrt(Math.pow(x - blueX[i], 2) + Math.pow(y - blueY[i], 2));
                    if (dist < minSoldierDistance) {
                        minSoldierDistance = dist;
                        nearestSoldier = i;
                    }
                }
            }
            
            // Find nearest blue knight
            for (int k = 0; k < NUM_KNIGHTS_PER_TEAM; k++) {
                if (blueKnightHealth[k] > 0) {
                    double dist = Math.sqrt(Math.pow(x - blueKnightX[k], 2) + Math.pow(y - blueKnightY[k], 2));
                    if (dist < minKnightDistance) {
                        minKnightDistance = dist;
                        nearestKnight = k + 100; // Add 100 to distinguish knights from soldiers
                    }
                }
            }
        } else {
            // Find nearest red soldier
            for (int i = 0; i < 16; i++) {
                if (redHealth[i] > 0) {
                    double dist = Math.sqrt(Math.pow(x - redX[i], 2) + Math.pow(y - redY[i], 2));
                    if (dist < minSoldierDistance) {
                        minSoldierDistance = dist;
                        nearestSoldier = i;
                    }
                }
            }
            
            // Find nearest red knight
            for (int k = 0; k < NUM_KNIGHTS_PER_TEAM; k++) {
                if (redKnightHealth[k] > 0) {
                    double dist = Math.sqrt(Math.pow(x - redKnightX[k], 2) + Math.pow(y - redKnightY[k], 2));
                    if (dist < minKnightDistance) {
                        minKnightDistance = dist;
                        nearestKnight = k + 100; // Add 100 to distinguish knights from soldiers
                    }
                }
            }
        }
        
        // Return closest enemy (soldier or knight)
        if (minSoldierDistance < minKnightDistance) {
            return nearestSoldier;
        } else if (nearestKnight != -1) {
            return nearestKnight;
        } else {
            return nearestSoldier;
        }
    }

    // Find nearest enemy soldier (regular targeting)
    private static int findNearestEnemy(double x, double y, String enemyTeam) {
        int nearest = -1;
        double minDistance = Double.MAX_VALUE;
        
        if (enemyTeam.equals("BLUE")) {
            for (int i = 0; i < 16; i++) {
                if (blueHealth[i] > 0) {
                    double dist = Math.sqrt(Math.pow(x - blueX[i], 2) + Math.pow(y - blueY[i], 2));
                    if (dist < minDistance) {
                        minDistance = dist;
                        nearest = i;
                    }
                }
            }
        } else {
            for (int i = 0; i < 16; i++) {
                if (redHealth[i] > 0) {
                    double dist = Math.sqrt(Math.pow(x - redX[i], 2) + Math.pow(y - redY[i], 2));
                    if (dist < minDistance) {
                        minDistance = dist;
                        nearest = i;
                    }
                }
            }
        }
        
        return nearest;
    }

    // Find nearest tree for cover
    private static int findNearestTree(double x, double y) {
        int nearest = -1;
        double minDistance = Double.MAX_VALUE;
        
        for (int i = 0; i < NUM_TREES; i++) {
            double dist = Math.sqrt(Math.pow(x - treeX[i], 2) + Math.pow(y - treeY[i], 2));
            if (dist < minDistance) {
                minDistance = dist;
                nearest = i;
            }
        }
        
        return nearest;
    }
    // Add this method right after the findNearestTree method ends:

// Find nearest pond for repulsion
private static int findNearestPond(double x, double y) {
    int nearest = -1;
    double minDistance = Double.MAX_VALUE;
    
    for (int i = 0; i < NUM_PONDS; i++) {
        double dist = Math.sqrt(Math.pow(x - pondX[i], 2) + Math.pow(y - pondY[i], 2));
        if (dist < minDistance) {
            minDistance = dist;
            nearest = i;
        }
    }
    
    return nearest;
}
    // Shooting method
    private static void shootAt(double shooterX, double shooterY, double targetX, double targetY, String team, int shooterIndex) {
        // Add randomness to shooting for realism
        double randomFactorX = (Math.random() - 0.5) * ACCURACY_RANDOMNESS;
        double randomFactorY = (Math.random() - 0.5) * ACCURACY_RANDOMNESS;
        
        double dx = (targetX + randomFactorX) - shooterX;
        double dy = (targetY + randomFactorY) - shooterY;
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        if (distance > 0) {
            double velX = (dx / distance) * BULLET_SPEED;
            double velY = (dy / distance) * BULLET_SPEED;
            
            bullets.add(new Bullet(shooterX, shooterY, velX, velY, team, shooterIndex));
        }
    }
    
    // Update bullets and handle collisions
    private static void updateBullets() {
        Iterator<Bullet> iter = bullets.iterator();
        while (iter.hasNext()) {
            Bullet bullet = iter.next();
            bullet.update();
            
            // Remove bullet if out of bounds OR expired after 1 second
            if (bullet.isOutOfBounds() || bullet.isExpired()) {
                iter.remove();
                continue;
            }
            
            // NEW: Check if bullet hits a tree (trees act as shields)
            boolean hitTree = false;
            for (int t = 0; t < NUM_TREES; t++) {
                double distToTree = Math.sqrt(Math.pow(bullet.x - treeX[t], 2) + Math.pow(bullet.y - treeY[t], 2));
                if (distToTree <= TREE_SIZE/2) {
                    hitTree = true;
                    break;
                }
            }
            
            if (hitTree) {
                iter.remove(); // Bullet destroyed by tree shield
                continue;
            }
            
            // FIXED: Use flags to track if bullet was removed
            boolean bulletRemoved = false;
            
            // Check collision with enemy circles and knights
            if (bullet.team.equals("RED")) {
                // Check collision with blue soldiers
                for (int i = 0; i < 16 && !bulletRemoved; i++) {
                    if (blueHealth[i] > 0) {
                        double dist = Math.sqrt(Math.pow(bullet.x - blueX[i], 2) + Math.pow(bullet.y - blueY[i], 2));
                        if (dist < CIRCLE_SIZE/2) {
                            blueHealth[i]--;
                            iter.remove();
                            bulletRemoved = true;
                            break;
                        }
                    }
                }
                
                // Check collision with blue knights (only if bullet wasn't already removed)
                if (!bulletRemoved) {
                    for (int k = 0; k < NUM_KNIGHTS_PER_TEAM; k++) {
                        if (blueKnightHealth[k] > 0) {
                            double dist = Math.sqrt(Math.pow(bullet.x - blueKnightX[k], 2) + Math.pow(bullet.y - blueKnightY[k], 2));
                            if (dist < KNIGHT_SIZE/2) {
                                blueKnightHealth[k]--;
                                iter.remove();
                                bulletRemoved = true;
                                break;
                            }
                        }
                    }
                }
            } else {
                // Check collision with red soldiers
                for (int i = 0; i < 16 && !bulletRemoved; i++) {
                    if (redHealth[i] > 0) {
                        double dist = Math.sqrt(Math.pow(bullet.x - redX[i], 2) + Math.pow(bullet.y - redY[i], 2));
                        if (dist < CIRCLE_SIZE/2) {
                            redHealth[i]--;
                            iter.remove();
                            bulletRemoved = true;
                            break;
                        }
                    }
                }
                
                // Check collision with red knights (only if bullet wasn't already removed)
                if (!bulletRemoved) {
                    for (int k = 0; k < NUM_KNIGHTS_PER_TEAM; k++) {
                        if (redKnightHealth[k] > 0) {
                            double dist = Math.sqrt(Math.pow(bullet.x - redKnightX[k], 2) + Math.pow(bullet.y - redKnightY[k], 2));
                            if (dist < KNIGHT_SIZE/2) {
                                redKnightHealth[k]--;
                                iter.remove();
                                bulletRemoved = true;
                                break;
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Update shooting timers
    private static void updateShootTimers() {
        for (int i = 0; i < 16; i++) {
            if (redShootTimer[i] > 0) redShootTimer[i]--;
            if (blueShootTimer[i] > 0) blueShootTimer[i]--;
        }
    }
    
    // Update knight shooting timers
    private static void updateKnightShootTimers() {
        for (int i = 0; i < NUM_KNIGHTS_PER_TEAM; i++) {
            if (redKnightShootTimer[i] > 0) redKnightShootTimer[i]--;
            if (blueKnightShootTimer[i] > 0) blueKnightShootTimer[i]--;
        }
    }
    
    // Update retreat timers
    private static void updateRetreatTimers() {
        for (int i = 0; i < 16; i++) {
            if (redRetreatTimer[i] > 0) redRetreatTimer[i]--;
            if (blueRetreatTimer[i] > 0) blueRetreatTimer[i]--;
        }
    }
    
    // FIXED: Tower system with knight capture and 10-second rapid spawning
    private static void updateTowers() {
        for (int t = 0; t < NUM_TOWERS; t++) {
            // Check if any soldier OR KNIGHT is capturing this tower
            boolean redNearby = false, blueNearby = false;
            
            // Check red soldiers
            for (int i = 0; i < 16; i++) {
                if (redHealth[i] > 0) {
                    double dist = Math.sqrt(Math.pow(redX[i] - towerX[t], 2) + Math.pow(redY[i] - towerY[t], 2));
                    if (dist <= TOWER_CAPTURE_DISTANCE) {
                        redNearby = true;
                        break;
                    }
                }
            }
            
            // Check red knights
            if (!redNearby) {
                for (int k = 0; k < NUM_KNIGHTS_PER_TEAM; k++) {
                    if (redKnightHealth[k] > 0) {
                        double dist = Math.sqrt(Math.pow(redKnightX[k] - towerX[t], 2) + Math.pow(redKnightY[k] - towerY[t], 2));
                        if (dist <= TOWER_CAPTURE_DISTANCE) {
                            redNearby = true;
                            break;
                        }
                    }
                }
            }
            
            // Check blue soldiers
            for (int i = 0; i < 16; i++) {
                if (blueHealth[i] > 0) {
                    double dist = Math.sqrt(Math.pow(blueX[i] - towerX[t], 2) + Math.pow(blueY[i] - towerY[t], 2));
                    if (dist <= TOWER_CAPTURE_DISTANCE) {
                        blueNearby = true;
                        break;
                    }
                }
            }
            
            // Check blue knights
            if (!blueNearby) {
                for (int k = 0; k < NUM_KNIGHTS_PER_TEAM; k++) {
                    if (blueKnightHealth[k] > 0) {
                        double dist = Math.sqrt(Math.pow(blueKnightX[k] - towerX[t], 2) + Math.pow(blueKnightY[k] - towerY[t], 2));
                        if (dist <= TOWER_CAPTURE_DISTANCE) {
                            blueNearby = true;
                            break;
                        }
                    }
                }
            }
            
            // Capture logic: only one team can capture if they're alone
            String oldOwner = towerOwner[t];
            if (redNearby && !blueNearby) {
                if (!towerOwner[t].equals("RED")) {
                    towerOwner[t] = "RED";
                    towerHoldTimer[t] = 0; // Reset hold timer on new capture
                }
            } else if (blueNearby && !redNearby) {
                if (!towerOwner[t].equals("BLUE")) {
                    towerOwner[t] = "BLUE";
                    towerHoldTimer[t] = 0; // Reset hold timer on new capture
                }
            }
            
            // If both teams are nearby, tower stays current owner (contested)
            
            // NEW: Handle 10-second rapid spawning when tower is held
            if (!towerOwner[t].equals("NEUTRAL")) {
                // Increment hold timer
                if ((redNearby && towerOwner[t].equals("RED") && !blueNearby) ||
                    (blueNearby && towerOwner[t].equals("BLUE") && !redNearby)) {
                    towerHoldTimer[t]++;
                }
                
                // Spawn mechanics
                if (towerSpawnTimer[t] > 0) {
                    towerSpawnTimer[t]--;
                }
                
                if (towerSpawnTimer[t] <= 0) {
                    boolean spawned = spawnSoldierAtTower(t, towerOwner[t]);
                    if (spawned) {
                        // Use rapid spawning if tower held for less than 10 seconds
                        if (towerHoldTimer[t] < TOWER_HOLD_DURATION) {
                            towerSpawnTimer[t] = RAPID_SPAWN_COOLDOWN; // Fast spawning for 10 seconds
                        } else {
                            towerSpawnTimer[t] = SPAWN_COOLDOWN; // Normal spawning after 10 seconds
                        }
                    } else {
                        towerSpawnTimer[t] = 30; // Try again soon if no dead soldiers
                    }
                }
            } else {
                towerHoldTimer[t] = 0; // Reset hold timer for neutral towers
            }
        }
    }
    
    // Spawn soldier at tower
    private static boolean spawnSoldierAtTower(int towerIndex, String team) {
        // For RED team: every 5th spawn, try to spawn a knight instead
        if (team.equals("RED")) {
            if (redSoldierSpawnCounter[towerIndex] >= 5) {
                // Try to spawn a red knight
                int newKnightIndex = -1;
                for (int k = 0; k < NUM_KNIGHTS_PER_TEAM; k++) {
                    if (redKnightHealth[k] <= 0) {
                        newKnightIndex = k;
                        break;
                    }
                }
                if (newKnightIndex != -1) {
                    double spawnAngle = Math.random() * 2 * Math.PI;
                    redKnightX[newKnightIndex] = towerX[towerIndex] + Math.cos(spawnAngle) * (TOWER_SIZE + 15);
                    redKnightY[newKnightIndex] = towerY[towerIndex] + Math.sin(spawnAngle) * (TOWER_SIZE + 15);
                    redKnightHealth[newKnightIndex] = 18 + (int)(Math.random() * 5); // Knights have more health
                    redKnightVelX[newKnightIndex] = 0;
                    redKnightVelY[newKnightIndex] = 0;
                    redKnightShootTimer[newKnightIndex] = (int)(Math.random() * 15);
                    redKnightPondTimer[newKnightIndex] = 0;
                    redKnightTowerPauseTimer[newKnightIndex] = 0;
                    redSoldierSpawnCounter[towerIndex] = 0; // Reset counter after knight spawn
                    return true;
                } else {
                    // No dead knights, fallback to soldier spawn below
                    redSoldierSpawnCounter[towerIndex] = 0; // Still reset so next 5 soldiers = next knight
                }
            }
        }
        // For BLUE team: every 5th spawn, try to spawn a knight instead
        if (team.equals("BLUE")) {
            if (blueSoldierSpawnCounter[towerIndex] >= 5) {
                // Try to spawn a blue knight
                int newKnightIndex = -1;
                for (int k = 0; k < NUM_KNIGHTS_PER_TEAM; k++) {
                    if (blueKnightHealth[k] <= 0) {
                        newKnightIndex = k;
                        break;
                    }
                }
                if (newKnightIndex != -1) {
                    double spawnAngle = Math.random() * 2 * Math.PI;
                    blueKnightX[newKnightIndex] = towerX[towerIndex] + Math.cos(spawnAngle) * (TOWER_SIZE + 15);
                    blueKnightY[newKnightIndex] = towerY[towerIndex] + Math.sin(spawnAngle) * (TOWER_SIZE + 15);
                    blueKnightHealth[newKnightIndex] = 18 + (int)(Math.random() * 5); // Knights have more health
                    blueKnightVelX[newKnightIndex] = 0;
                    blueKnightVelY[newKnightIndex] = 0;
                    blueKnightShootTimer[newKnightIndex] = (int)(Math.random() * 15);
                    blueKnightPondTimer[newKnightIndex] = 0;
                    blueKnightTowerPauseTimer[newKnightIndex] = 0;
                    blueSoldierSpawnCounter[towerIndex] = 0; // Reset counter after knight spawn
                    return true;
                } else {
                    // No dead knights, fallback to soldier spawn below
                    blueSoldierSpawnCounter[towerIndex] = 0; // Still reset so next 5 soldiers = next knight
                }
            }
        }
        // Find an empty slot for a new soldier
        int newSoldierIndex = -1;
        
        if (team.equals("RED")) {
            // Find first dead red soldier to respawn
            for (int i = 0; i < 16; i++) {
                if (redHealth[i] <= 0) {
                    newSoldierIndex = i;
                    break;
                }
            }
            if (newSoldierIndex != -1) {
                // Spawn near the tower but not exactly on it
                double spawnAngle = Math.random() * 2 * Math.PI;
                redX[newSoldierIndex] = towerX[towerIndex] + Math.cos(spawnAngle) * (TOWER_SIZE + 10);
                redY[newSoldierIndex] = towerY[towerIndex] + Math.sin(spawnAngle) * (TOWER_SIZE + 10);
                redHealth[newSoldierIndex] = 8 + (int)(Math.random() * 5); // Random health 8-12
                redVelX[newSoldierIndex] = 0;
                redVelY[newSoldierIndex] = 0;
                redRetreatTimer[newSoldierIndex] = 0;
                redHasRetreated[newSoldierIndex] = false;
                redShootTimer[newSoldierIndex] = (int)(Math.random() * 30);
                redSoldierSpawnCounter[towerIndex]++;
                return true; // Spawn successful
            }
        } else if (team.equals("BLUE")) {
            for (int i = 0; i < 16; i++) {
                if (blueHealth[i] <= 0) {
                    newSoldierIndex = i;
                    break;
                }
            }
            if (newSoldierIndex != -1) {
                // Spawn near the tower but not exactly on it
                double spawnAngle = Math.random() * 2 * Math.PI;
                blueX[newSoldierIndex] = towerX[towerIndex] + Math.cos(spawnAngle) * (TOWER_SIZE + 10);
                blueY[newSoldierIndex] = towerY[towerIndex] + Math.sin(spawnAngle) * (TOWER_SIZE + 10);
                blueHealth[newSoldierIndex] = 8 + (int)(Math.random() * 5); // Random health 8-12
                blueVelX[newSoldierIndex] = 0;
                blueVelY[newSoldierIndex] = 0;
                blueRetreatTimer[newSoldierIndex] = 0;
                blueHasRetreated[newSoldierIndex] = false;
                blueShootTimer[newSoldierIndex] = (int)(Math.random() * 30);
                blueSoldierSpawnCounter[towerIndex]++;
                return true; // Spawn successful
            }
        } else if (team.equals("BLUE")) {
            // Find first dead blue soldier to respawn
            for (int i = 0; i < 16; i++) {
                if (blueHealth[i] <= 0) {
                    newSoldierIndex = i;
                    break;
                }
            }
            
            if (newSoldierIndex != -1) {
                // Spawn near the tower but not exactly on it
                double spawnAngle = Math.random() * 2 * Math.PI;
                blueX[newSoldierIndex] = towerX[towerIndex] + Math.cos(spawnAngle) * (TOWER_SIZE + 10);
                blueY[newSoldierIndex] = towerY[towerIndex] + Math.sin(spawnAngle) * (TOWER_SIZE + 10);
                blueHealth[newSoldierIndex] = 8 + (int)(Math.random() * 5); // Random health 8-12
                blueVelX[newSoldierIndex] = 0;
                blueVelY[newSoldierIndex] = 0;
                blueRetreatTimer[newSoldierIndex] = 0;
                blueHasRetreated[newSoldierIndex] = false;
                blueShootTimer[newSoldierIndex] = (int)(Math.random() * 30);
                return true; // Spawn successful
            }
        }
        
        return false; // No spawn occurred (no dead soldiers available)
    }

    // Handle automatic shooting
    private static void handleAutoShooting() {
        // Red team auto-shooting
        for (int i = 0; i < 16; i++) {
            if (redHealth[i] > 0 && redShootTimer[i] <= 0) {
                int target = findNearestEnemy(redX[i], redY[i], "BLUE");
                if (target != -1) {
                    double distance = Math.sqrt(Math.pow(redX[i] - blueX[target], 2) + Math.pow(redY[i] - blueY[target], 2));
                    
                    // Check if target is behind cover and if shot would be blocked
                    if (distance <= 120 && !isShotBlockedByTree(redX[i], redY[i], blueX[target], blueY[target])) {
                        shootAt(redX[i], redY[i], blueX[target], blueY[target], "RED", i);
                        redShootTimer[i] = SHOOT_COOLDOWN + (int)(Math.random() * 10); // Add some randomness
                        
                        // Trigger retreat for the target if health is low
                        if (blueHealth[target] <= RETREAT_HEALTH_THRESHOLD && !blueHasRetreated[target]) {
                            blueRetreatTimer[target] = RETREAT_DURATION;
                            blueHasRetreated[target] = true;
                        }
                    }
                }
            }
        }
        
        // Blue team auto-shooting
        for (int i = 0; i < 16; i++) {
            if (blueHealth[i] > 0 && blueShootTimer[i] <= 0) {
                int target = findNearestEnemy(blueX[i], blueY[i], "RED");
                if (target != -1) {
                    double distance = Math.sqrt(Math.pow(blueX[i] - redX[target], 2) + Math.pow(blueY[i] - redY[target], 2));
                    
                    // Check if target is behind cover and if shot would be blocked
                    if (distance <= 120 && !isShotBlockedByTree(blueX[i], blueY[i], redX[target], redY[target])) {
                        shootAt(blueX[i], blueY[i], redX[target], redY[target], "BLUE", i);
                        blueShootTimer[i] = SHOOT_COOLDOWN + (int)(Math.random() * 10); // Add some randomness
                        
                        // Trigger retreat for the target if health is low
                        if (redHealth[target] <= RETREAT_HEALTH_THRESHOLD && !redHasRetreated[target]) {
                            redRetreatTimer[target] = RETREAT_DURATION;
                            redHasRetreated[target] = true;
                        }
                    }
                }
            }
        }
    }
    
    // FIXED: Knight shooting targets all enemies including other knights
    private static void handleKnightShooting() {
        // Red knights shoot at enemies
        for (int k = 0; k < NUM_KNIGHTS_PER_TEAM; k++) {
            if (redKnightHealth[k] > 0 && redKnightShootTimer[k] <= 0) {
                int nearestEnemy = findNearestEnemyToKnight(redKnightX[k], redKnightY[k], "BLUE");
                if (nearestEnemy != -1) {
                    double targetX, targetY;
                    
                    if (nearestEnemy >= 100) {
                        // Target is a knight
                        int knightIndex = nearestEnemy - 100;
                        targetX = blueKnightX[knightIndex];
                        targetY = blueKnightY[knightIndex];
                    } else {
                        // Target is a soldier
                        targetX = blueX[nearestEnemy];
                        targetY = blueY[nearestEnemy];
                    }
                    
                    double dist = Math.sqrt(Math.pow(redKnightX[k] - targetX, 2) + Math.pow(redKnightY[k] - targetY, 2));
                    // Knights shoot at longer range
                    if (dist < KNIGHT_DEFENSE_RANGE * 1.2) {
                        shootAt(redKnightX[k], redKnightY[k], targetX, targetY, "RED", -1);
                        redKnightShootTimer[k] = 15; // Fast shooting
                    }
                }
            }
        }
        
        // Blue knights shoot at enemies
        for (int k = 0; k < NUM_KNIGHTS_PER_TEAM; k++) {
            if (blueKnightHealth[k] > 0 && blueKnightShootTimer[k] <= 0) {
                int nearestEnemy = findNearestEnemyToKnight(blueKnightX[k], blueKnightY[k], "RED");
                if (nearestEnemy != -1) {
                    double targetX, targetY;
                    
                    if (nearestEnemy >= 100) {
                        // Target is a knight
                        int knightIndex = nearestEnemy - 100;
                        targetX = redKnightX[knightIndex];
                        targetY = redKnightY[knightIndex];
                    } else {
                        // Target is a soldier
                        targetX = redX[nearestEnemy];
                        targetY = redY[nearestEnemy];
                    }
                    
                    double dist = Math.sqrt(Math.pow(blueKnightX[k] - targetX, 2) + Math.pow(blueKnightY[k] - targetY, 2));
                    if (dist < KNIGHT_DEFENSE_RANGE * 1.2) {
                        shootAt(blueKnightX[k], blueKnightY[k], targetX, targetY, "BLUE", -1);
                        blueKnightShootTimer[k] = 15;
                    }
                }
            }
        }
    }

    // Check game over condition
    private static void checkGameOver() {
        int redAlive = 0, blueAlive = 0;
        int redKnightsAlive = 0, blueKnightsAlive = 0;
        
        // Count soldiers
        for (int i = 0; i < 16; i++) {
            if (redHealth[i] > 0) redAlive++;
            if (blueHealth[i] > 0) blueAlive++;
        }
        
        // Count knights
        for (int i = 0; i < NUM_KNIGHTS_PER_TEAM; i++) {
            if (redKnightHealth[i] > 0) redKnightsAlive++;
            if (blueKnightHealth[i] > 0) blueKnightsAlive++;
        }
        
        // Game over if one team has no soldiers AND no knights
        if (redAlive == 0 && redKnightsAlive == 0) {
            if (!gameOver) {
                gameOver = true;
                winner = "BLUE";
                placeVictoryFlag("BLUE");
            }
        } else if (blueAlive == 0 && blueKnightsAlive == 0) {
            if (!gameOver) {
                gameOver = true;
                winner = "RED";
                placeVictoryFlag("RED");
            }
        }
        
        // Handle victory flag timer
        if (gameOver && showingVictoryFlag) {
            victoryFlagTimer--;
            if (victoryFlagTimer <= 0) {
                showingVictoryFlag = false;
                // Auto-restart after flag display
                restartGame();
            }
        }
    }

    // Add this new method after checkGameOver:
    private static void placeVictoryFlag(String winningTeam) {
        // Find a random alive soldier from the winning team to place the flag
        ArrayList<Integer> aliveSoldiers = new ArrayList<>();
        ArrayList<Integer> aliveKnights = new ArrayList<>();
        
        if (winningTeam.equals("RED")) {
            // Find alive red soldiers
            for (int i = 0; i < 16; i++) {
                if (redHealth[i] > 0) {
                    aliveSoldiers.add(i);
                }
            }
            // Find alive red knights
            for (int k = 0; k < NUM_KNIGHTS_PER_TEAM; k++) {
                if (redKnightHealth[k] > 0) {
                    aliveKnights.add(k);
                }
            }
        } else {
            // Find alive blue soldiers
            for (int i = 0; i < 16; i++) {
                if (blueHealth[i] > 0) {
                    aliveSoldiers.add(i);
                }
            }
            // Find alive blue knights
            for (int k = 0; k < NUM_KNIGHTS_PER_TEAM; k++) {
                if (blueKnightHealth[k] > 0) {
                    aliveKnights.add(k);
                }
            }
        }
        
        // Choose random unit (prefer soldiers over knights)
        double flagX, flagY;
        if (!aliveSoldiers.isEmpty()) {
            int randomSoldier = aliveSoldiers.get((int)(Math.random() * aliveSoldiers.size()));
            if (winningTeam.equals("RED")) {
                flagX = redX[randomSoldier];
                flagY = redY[randomSoldier];
            } else {
                flagX = blueX[randomSoldier];
                flagY = blueY[randomSoldier];
            }
        } else if (!aliveKnights.isEmpty()) {
            int randomKnight = aliveKnights.get((int)(Math.random() * aliveKnights.size()));
            if (winningTeam.equals("RED")) {
                flagX = redKnightX[randomKnight];
                flagY = redKnightY[randomKnight];
            } else {
                flagX = blueKnightX[randomKnight];
                flagY = blueKnightY[randomKnight];
            }
        } else {
            // Fallback - place flag at center
            flagX = 400;
            flagY = 300;
        }
        
        // Add the victory flag to permanent collection
        victoryFlags.add(new VictoryFlag(flagX, flagY, winningTeam));
        
        // Start victory flag display timer
        showingVictoryFlag = true;
        victoryFlagTimer = VICTORY_FLAG_DISPLAY_TIME;
    }

    // Modify the restartGame method to NOT clear victory flags (around line 1380):
    private static void restartGame() {
        // DON'T clear victory flags - they stay permanent
    
        // Reinitialize trees, towers, ponds, bases, and knights in new positions
        initializeTrees();
        initializeTowers();
        initializePonds();
        initializeKnights();
        
        // Reset positions - spread out more for 16v16 WITH RANDOMNESS
        redX = new double[16];
        redY = new double[16];
        blueX = new double[16];
        blueY = new double[16];
        
        // Randomize starting positions for red team
        for (int i = 0; i < 16; i++) {
            redX[i] = 50 + Math.random() * 200; // Random X between 50-250
            redY[i] = 50 + Math.random() * 500; // Random Y between 50-550
            
            blueX[i] = 550 + Math.random() * 200; // Random X between 550-750
            blueY[i] = 50 + Math.random() * 500; // Random Y between 50-550
        }
        
        // Reset velocities
        redVelX = new double[16];
        redVelY = new double[16];
        blueVelX = new double[16];
        blueVelY = new double[16];
        
        // Reset health and timers for all 16 units WITH RANDOM HEALTH
        for (int i = 0; i < 16; i++) {
            // Random health between 8-12 for each unit
            redHealth[i] = 8 + (int)(Math.random() * 5);
            blueHealth[i] = 8 + (int)(Math.random() * 5);
            
            redRetreatTimer[i] = 0;
            blueRetreatTimer[i] = 0;
            redHasRetreated[i] = false;
            blueHasRetreated[i] = false;
            
            // NEW: Reset pond timers
            redPondTimer[i] = 0;
            bluePondTimer[i] = 0;
            
            // Randomize initial shooting timers
            redShootTimer[i] = (int)(Math.random() * 30);
            blueShootTimer[i] = (int)(Math.random() * 30);
        }
        
        // NEW: Reset knight pond timers
        for (int k = 0; k < NUM_KNIGHTS_PER_TEAM; k++) {
            redKnightPondTimer[k] = 0;
            blueKnightPondTimer[k] = 0;
        }
        
        // NEW: Reset tower pause timers
        for (int i = 0; i < 16; i++) {
            redTowerPauseTimer[i] = 0;
            blueTowerPauseTimer[i] = 0;
        }
        
        for (int k = 0; k < NUM_KNIGHTS_PER_TEAM; k++) {
            redKnightTowerPauseTimer[k] = 0;
            blueKnightTowerPauseTimer[k] = 0;
        }
        
        gameOver = false;
        winner = "";
        showingVictoryFlag = false; // Reset victory flag display
        victoryFlagTimer = 0;
        bullets.clear();
        stuckCounter = 0;
    }
    
    // Add these missing methods:
    private static void drawTrees(Graphics g) {
        for (int i = 0; i < NUM_TREES; i++) {
            g.setColor(new Color(34, 139, 34)); // Forest green
            g.fillOval((int)treeX[i] - TREE_SIZE/2, (int)treeY[i] - TREE_SIZE/2, TREE_SIZE, TREE_SIZE);
            g.setColor(Color.BLACK);
            g.drawOval((int)treeX[i] - TREE_SIZE/2, (int)treeY[i] - TREE_SIZE/2, TREE_SIZE, TREE_SIZE);
        }
    }

    private static void drawTowers(Graphics g) {
        for (int i = 0; i < NUM_TOWERS; i++) {
            // Draw tower base
            switch (towerOwner[i]) {
                case "RED":
                    g.setColor(Color.RED);
                    break;
                case "BLUE":
                    g.setColor(Color.BLUE);
                    break;
                default:
                    g.setColor(Color.GRAY);
                    break;
            }
            g.fillRect((int)towerX[i] - TOWER_SIZE/2, (int)towerY[i] - TOWER_SIZE/2, TOWER_SIZE, TOWER_SIZE);
            
            // Draw tower outline
            g.setColor(Color.BLACK);
            g.drawRect((int)towerX[i] - TOWER_SIZE/2, (int)towerY[i] - TOWER_SIZE/2, TOWER_SIZE, TOWER_SIZE);
            
            // Draw tower label
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 10));
            g.drawString("T" + (i+1), (int)towerX[i] - 6, (int)towerY[i] + 3);
        }
    }

   private static void drawPonds(Graphics g) {
    for (int i = 0; i < NUM_PONDS; i++) {
        // Enable transparency
        Graphics2D g2d = (Graphics2D) g;
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f)); // 60% transparency
        
        // Main pond (light blue)
        g.setColor(new Color(173, 216, 230)); // Light blue
        g.fillOval((int)pondX[i] - POND_SIZE/2, (int)pondY[i] - POND_SIZE/2, POND_SIZE, POND_SIZE);
        
        // Inner circles for water effect
        g.setColor(new Color(135, 206, 250)); // Sky blue
        g.fillOval((int)pondX[i] - POND_SIZE/3, (int)pondY[i] - POND_SIZE/3, POND_SIZE*2/3, POND_SIZE*2/3);
        
        g.setColor(new Color(100, 149, 237)); // Cornflower blue
        g.fillOval((int)pondX[i] - POND_SIZE/4, (int)pondY[i] - POND_SIZE/4, POND_SIZE/2, POND_SIZE/2);
        
        // Reset transparency
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        
        // Pond outline (darker blue)
        g.setColor(new Color(25, 25, 112)); // Midnight blue
        g.drawOval((int)pondX[i] - POND_SIZE/2, (int)pondY[i] - POND_SIZE/2, POND_SIZE, POND_SIZE);
    }
}
}
