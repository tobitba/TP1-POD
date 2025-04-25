package ar.edu.itba.pod.client.utils;

import shared.Size;

public class SizeMapper {
    public static Size fromString(String input) {
        if (input == null) {
            return Size.SIZE_UNSPECIFIED;
        }

        return switch (input.toUpperCase()) {
            case "S" -> Size.SIZE_S;
            case "M" -> Size.SIZE_M;
            case "L" -> Size.SIZE_L;
            default -> Size.SIZE_UNSPECIFIED;
        };
    }
}
