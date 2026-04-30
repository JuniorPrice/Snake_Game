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
}
