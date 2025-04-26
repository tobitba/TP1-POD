package ar.edu.itba.pod.client.utils;

import shared.Size;

public class SizeMapper {

    private SizeMapper() {
        throw new AssertionError("This class should not be instantiated");
    }

    public static Size fromString(String input) {
        return switch (input.toUpperCase()) {
            case "S" -> Size.SIZE_S;
            case "M" -> Size.SIZE_M;
            case "L" -> Size.SIZE_L;
            default -> Size.SIZE_UNSPECIFIED;
        };
    }

    public static String toString(Size size) {
        return switch (size){
            case SIZE_S -> "S";
            case SIZE_M -> "M";
            case SIZE_L -> "L";
            default -> "UNSPECIFIED";
        };
    }
}
