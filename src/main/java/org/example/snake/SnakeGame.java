package org.example.snake;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

public class SnakeGame {
    static String mapFile = "src/main/java/org/example/snake/map.txt";
    static String snakeBodyFile = "src/main/java/org/example/snake/snakeBody.txt";

    public static void main(String[] args) throws IOException {
        ArrayList<ArrayList<String>> map = new ArrayList<>();
        ArrayList<int[]> snake = new ArrayList<>();
        int[] head;
        File mapF = new File(mapFile);
        File snakeF = new File(snakeBodyFile);

        if (args.length == 1 && args[0].equalsIgnoreCase("reset")) {
            System.out.println("Reset Done!");
            reset();
            return;
        }

        try (Scanner scan = new Scanner(mapF)) {
            while (scan.hasNextLine()) {
                ArrayList<String> line = new ArrayList<>(Arrays.asList(scan.nextLine().split(" ")));
                map.add(line);
            }
            if (!validateMap(map)) {
                return;
            }
            Scanner scanSnake = new Scanner(snakeF);
            if (scanSnake.hasNextLine()) {
                while (scanSnake.hasNextLine()) {
                    String[] point = scanSnake.nextLine().split(" ");
                    snake.add(new int[]{Integer.parseInt(point[0]), Integer.parseInt(point[1])});
                }
            } else {
                for (int i = 0; i < map.size(); i++) {
                    for (int j = 0; j < map.get(i).size(); j++) {
                        if (map.get(i).get(j).equals("o")) {
                            snake.add(new int[]{i, j});
                        }
                    }
                }
            }
            head = snake.get(snake.size() - 1);

            String direction;
            int steps = 1;
            if (args.length == 1 && (args[0].equalsIgnoreCase("right") || args[0].equalsIgnoreCase("left") ||
                    args[0].equalsIgnoreCase("up") || args[0].equalsIgnoreCase("down"))) {
                direction = args[0].toLowerCase();
            } else if (args.length == 2 && isNumeric(args[1]) && Integer.parseInt(args[1]) > 0 &&
                    (args[0].equalsIgnoreCase("right") || args[0].equalsIgnoreCase("left") ||
                    args[0].equalsIgnoreCase("up") || args[0].equalsIgnoreCase("down"))) {
                direction = args[0].toLowerCase();
                steps = Integer.parseInt(args[1]);
            } else {
                usage();
                return;
            }
            if (validateMove(snake, direction, head, steps)) {
                for (int i = 0; i < steps; i++) {
                    if (direction.equals("right")) {
                        head = new int[]{head[0], (head[1] + 1) % map.get(0).size()};
                    } else if (direction.equals("left")) {
                        head = new int[]{head[0], Math.abs(head[1] - 1) % map.get(0).size()};
                    } else if (direction.equals("up")) {
                        head = new int[]{((head[0] - 1) % map.size() + map.size()) % map.size(), head[1]};
                    } else if (direction.equals("down")) {
                        head = new int[]{((head[0] + 1) % map.size() + map.size()) % map.size(), head[1]};
                    }
                    snake.add(head);
                    snake.remove(0);
                }
                System.out.println("Current status:");
                printingMap(map, snake);
                writeIntoFile(updateMap(map, snake));
                writeSnakeInfo(snake);
            }
        }
    }

    public static void usage() {
        System.out.println("[usage]");
        System.out.println("SnakeGame <direction> <steps>");
        System.out.println("<direction>: right, left, up, down");
        System.out.println("<steps>: positive number (default 1)");
        System.out.println();
        System.out.println("[reset]");
        System.out.println("SnakeGame reset");
    }

    public static boolean isNumeric(String str) {
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean contains(ArrayList<int[]> arr, int[] element) {
        for (int[] el : arr) {
            if (Arrays.equals(el, element)) {
                return true;
            }
        }
        return false;
    }

    public static boolean validateMap(ArrayList<ArrayList<String>> map) {
        for (int i = 0; i < map.size(); i++) {
            if (map.size() < 15 || map.get(i).size() < 15) {
                System.out.println("Map too small. Must be at least 15x15");
                return false;
            }
        }
        for (ArrayList<String> row : map) {
            for (String cell : row) {
                if (!cell.equals("o") && !cell.equals("-")) {
                    System.out.println("Invalid character. Use only 'o' and '-'");
                    return false;
                }
            }
        }
        int snakeLength = 0;
        for (ArrayList<String> row : map) {
            for (String cell : row) {
                if (cell.equals("o")) {
                    snakeLength++;
                }
            }
        }
        if (snakeLength < 5) {
            System.out.println("Snake too short. Must be at least length 5");
            return false;
        }
        return true;
    }

    public static void reset() throws IOException {
        PrintWriter mapWriter = new PrintWriter(mapFile, StandardCharsets.UTF_8);
        for (int i = 0; i < 15; i++) {
            for (int j = 0; j < 15; j++) {
                if (i == 7 && j > 2 && j < 12) {
                    mapWriter.print("o ");
                } else {
                    mapWriter.print("- ");
                }
            }
            mapWriter.println();
        }
        mapWriter.close();
        PrintWriter snakeWriter = new PrintWriter(snakeBodyFile, StandardCharsets.UTF_8);
        snakeWriter.print("");
        snakeWriter.close();
    }

    public static void printingMap(ArrayList<ArrayList<String>> map, ArrayList<int[]> snake) {
        for (int i = 0; i < map.size(); i++) {
            for (int j = 0; j < map.get(i).size(); j++) {
                if (contains(snake, new int[]{i, j})) {
                    System.out.print("o ");
                } else {
                    System.out.print("- ");
                }
            }
            System.out.println();
        }
    }

    public static ArrayList<ArrayList<String>> updateMap(ArrayList<ArrayList<String>> map, ArrayList<int[]> snake) {
        for (int i = 0; i < map.size(); i++) {
            for (int j = 0; j < map.get(i).size(); j++) {
                if (contains(snake, new int[]{i, j})) {
                    map.get(i).set(j, "o");
                } else {
                    map.get(i).set(j, "-");
                }
            }
        }
        return map;
    }

    public static void writeIntoFile(ArrayList<ArrayList<String>> map) throws IOException {
        PrintWriter writer = new PrintWriter(mapFile, StandardCharsets.UTF_8);
        for (ArrayList<String> row : map) {
            for (String ch : row) {
                writer.print(ch + " ");
            }
            writer.println();
        }
        writer.close();
    }

    public static void writeSnakeInfo(ArrayList<int[]> snake) throws IOException {
        PrintWriter writer = new PrintWriter(snakeBodyFile, StandardCharsets.UTF_8);
        for (int[] point : snake) {
            writer.print(point[0] + " " + point[1] + " ");
            writer.println();
        }
        writer.close();
    }

    public static String getVMessage(ArrayList<int[]> snake, String direction, int[] head) {
        boolean right = !contains(snake, new int[]{head[0], head[1] + 1});
        boolean left = !contains(snake, new int[]{head[0], head[1] - 1});
        boolean up = !contains(snake, new int[]{head[0] - 1, head[1]});
        boolean down = !contains(snake, new int[]{head[0] + 1, head[1]});
        String vMessage = "You hit the snake body. Open directions: ";
        if (!right && !left && !up && !down) {
            return "You are stuck! Type reset to reset the game.";
        }
        if (right && !direction.equals("right")) vMessage += "(right) ";
        if (left && !direction.equals("left")) vMessage += "(left) ";
        if (up && !direction.equals("up")) vMessage += "(up) ";
        if (down && !direction.equals("down")) vMessage += "(down) ";
        return vMessage;
    }

    public static boolean validateMove(ArrayList<int[]> snake, String direction, int[] head, int steps) {
        ArrayList<int[]> tempSnake = new ArrayList<>(snake);
        int validSteps = 0;
        String vMessage = getVMessage(snake, direction, head);

        if (direction.equals("right")) {
            for (int i = 1; i <= steps; i++) {
                if (!contains(tempSnake, new int[]{head[0], head[1] + i})) {
                    validSteps++;
                } else break;
                tempSnake.remove(0);
            }
        } else if (direction.equals("left")) {
            for (int i = 1; i <= steps; i++) {
                if (!contains(tempSnake, new int[]{head[0], head[1] - i})) {
                    validSteps++;
                } else break;
                tempSnake.remove(0);
            }
        } else if (direction.equals("up")) {
            for (int i = 1; i <= steps; i++) {
                if (!contains(tempSnake, new int[]{head[0] - i, head[1]})) {
                    validSteps++;
                } else break;
                tempSnake.remove(0);
            }
        } else if (direction.equals("down")) {
            for (int i = 1; i <= steps; i++) {
                if (!contains(tempSnake, new int[]{head[0] + i, head[1]})) {
                    validSteps++;
                } else break;
                tempSnake.remove(0);
            }
        }
        if (validSteps != steps) {
            if (validSteps > 0) {
                System.out.println("Available steps in " + direction + ": " + validSteps);
            }
            System.out.println(vMessage);
            return false;
        }
        return true;
    }
}
