//package org.example;
//
//public class Align {
//
//    public static String alignLeft(String text, int width) {
//        StringBuilder sb = new StringBuilder();
//        for (String line : text.split("\n")) {
//            sb.append(String.format("%-" + width + "s", line)).append("\n");
//        }
//        return sb.toString();
//    }
//
//    public static String alignRight(String text, int width) {
//        StringBuilder sb = new StringBuilder();
//        for (String line : text.split("\n")) {
//            sb.append(String.format("%" + width + "s", line)).append("\n");
//        }
//        return sb.toString();
//    }
//}
