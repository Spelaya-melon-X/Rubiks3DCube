package ru.cube3d.rubiks3dcube.logic;

import java.util.*;

public class RubiksCube implements Cube {

    private final Cubie[][][] cubies = new Cubie[3][3][3];

    private static class Cubie {
        int x, y, z;
        Map<EdgePosition, CubeColor> colors = new EnumMap<>(EdgePosition.class);

        Cubie(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    public RubiksCube() {
        for (int x = 0; x < 3; x++)
            for (int y = 0; y < 3; y++)
                for (int z = 0; z < 3; z++)
                    cubies[x][y][z] = new Cubie(x, y, z);
        initColors();
    }

    private void initColors() {
        CubeColor[] faceColors = {CubeColor.WHITE, CubeColor.YELLOW, CubeColor.GREEN, CubeColor.BLUE, CubeColor.RED, CubeColor.ORANGE
        };
        for (int x = 0; x < 3; x++)
            for (int y = 0; y < 3; y++)
                for (int z = 0; z < 3; z++) {
                    Cubie c = cubies[x][y][z];
                    if (y == 2) c.colors.put(EdgePosition.UP,    faceColors[0]);
                    if (y == 0) c.colors.put(EdgePosition.DOWN,  faceColors[1]);
                    if (x == 0) c.colors.put(EdgePosition.LEFT,  faceColors[2]);
                    if (x == 2) c.colors.put(EdgePosition.RIGHT, faceColors[3]);
                    if (z == 2) c.colors.put(EdgePosition.FRONT, faceColors[4]);
                    if (z == 0) c.colors.put(EdgePosition.BACK,  faceColors[5]);
                }
    }

    private void rotateLayer(int axis, int layerValue, boolean clockwise) {
        List<Cubie> layerCubies = new ArrayList<>();

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int x, y, z;
                if (axis == 0) { x = layerValue; y = i; z = j; }
                else if (axis == 1) { x = i; y = layerValue; z = j; }
                else { x = i; y = j; z = layerValue; }
                layerCubies.add(cubies[x][y][z]);
            }
        }

        for (Cubie c : layerCubies) {
            int cx = c.x - 1;
            int cy = c.y - 1;
            int cz = c.z - 1;
            int nx, ny, nz;
            if (axis == 0) {
                if (clockwise) {
                    ny = -cz; nz = cy; nx = cx;
                } else {
                    ny =  cz; nz = -cy; nx = cx;
                }} else if (axis == 1) {
                if (clockwise) {
                    nx =  cz; nz = -cx; ny = cy;
                } else {
                    nx = -cz; nz =  cx; ny = cy;
                }} else {
                if (clockwise) {
                    nx = -cy; ny = cx; nz = cz;
                } else {
                    nx =  cy; ny = -cx; nz = cz;
                }
            }

            c.x = nx + 1;
            c.y = ny + 1;
            c.z = nz + 1;

            Map<EdgePosition, CubeColor> newColors = new EnumMap<>(EdgePosition.class);
            for (EdgePosition face : c.colors.keySet()) {
                int[] dir = faceToDir(face);
                int[] rot = rotateDir(dir, axis, clockwise);
                newColors.put(dirToFace(rot), c.colors.get(face));
            }
            c.colors = newColors;
        }

        Cubie[][][] newArr = new Cubie[3][3][3];
        for (int x = 0; x < 3; x++)
            for (int y = 0; y < 3; y++)
                for (int z = 0; z < 3; z++) {
                    Cubie cur = cubies[x][y][z];
                    boolean moved = false;
                    for (Cubie lc : layerCubies) {
                        if (lc == cur) { moved = true; break; }
                    }
                    if (!moved) newArr[x][y][z] = cur;
                }

        for (Cubie lc : layerCubies)
            newArr[lc.x][lc.y][lc.z] = lc;

        for (int x = 0; x < 3; x++)
            for (int y = 0; y < 3; y++)
                for (int z = 0; z < 3; z++)
                    cubies[x][y][z] = newArr[x][y][z];
    }

    private int[] faceToDir(EdgePosition face) {
        return switch (face) {
            case UP    -> new int[]{ 0,  1,  0};
            case DOWN  -> new int[]{ 0, -1,  0};
            case LEFT  -> new int[]{-1,  0,  0};
            case RIGHT -> new int[]{ 1,  0,  0};
            case FRONT -> new int[]{ 0,  0,  1};
            case BACK  -> new int[]{ 0,  0, -1};
        };
    }

    private int[] rotateDir(int[] v, int axis, boolean clockwise) {
        int[] r = new int[3];if (axis == 0) {
            r[0] = v[0];
            if (clockwise) { r[1] = -v[2]; r[2] =  v[1]; }
            else           { r[1] =  v[2]; r[2] = -v[1]; }} else if (axis == 1) {
            r[1] = v[1];
            if (clockwise) { r[0] =  v[2]; r[2] = -v[0]; }
            else           { r[0] = -v[2]; r[2] =  v[0]; }} else {
            r[2] = v[2];
            if (clockwise) { r[0] = -v[1]; r[1] =  v[0]; }
            else           { r[0] =  v[1]; r[1] = -v[0]; }
        }
        return r;
    }

    private EdgePosition dirToFace(int[] v) {
        if (v[0] ==  1) return EdgePosition.RIGHT;
        if (v[0] == -1) return EdgePosition.LEFT;
        if (v[1] ==  1) return EdgePosition.UP;
        if (v[1] == -1) return EdgePosition.DOWN;
        if (v[2] ==  1) return EdgePosition.FRONT;
        if (v[2] == -1) return EdgePosition.BACK;
        return null;
    }

    @Override
    public void up(RotateDirection direction) {
        boolean cw = direction == RotateDirection.COUNTERCLOCKWISE;
        rotateLayer(1, 2, cw);
    }

    @Override
    public void down(RotateDirection direction) {
        boolean cw = direction == RotateDirection.CLOCKWISE;
        rotateLayer(1, 0, cw);
    }

    @Override
    public void left(RotateDirection direction) {
        boolean cw = direction == RotateDirection.COUNTERCLOCKWISE;
        rotateLayer(0, 0, cw);
    }

    @Override
    public void right(RotateDirection direction) {
        boolean cw = direction == RotateDirection.CLOCKWISE;
        rotateLayer(0, 2, cw);
    }

    @Override
    public void front(RotateDirection direction) {
        boolean cw = direction == RotateDirection.COUNTERCLOCKWISE;
        rotateLayer(2, 2, cw);
    }

    @Override
    public void back(RotateDirection direction) {
        boolean cw = direction == RotateDirection.CLOCKWISE;
        rotateLayer(2, 0, cw);
    }

    public CubeColor[][] getFace(EdgePosition face) {
        CubeColor[][] grid = new CubeColor[3][3];
        switch (face) {
            case UP:
                for (int r = 0; r < 3; r++)
                    for (int c = 0; c < 3; c++)
                        grid[r][c] = cubies[c][2][r].colors.get(EdgePosition.UP);
                break;
            case DOWN:
                for (int r = 0; r < 3; r++)
                    for (int c = 0; c < 3; c++)
                        grid[r][c] = cubies[c][0][2 - r].colors.get(EdgePosition.DOWN);
                break;
            case LEFT:
                for (int r = 0; r < 3; r++)
                    for (int c = 0; c < 3; c++)
                        grid[r][c] = cubies[0][2 - r][2 - c].colors.get(EdgePosition.LEFT);
                break;
            case RIGHT:
                for (int r = 0; r < 3; r++)
                    for (int c = 0; c < 3; c++)
                        grid[r][c] = cubies[2][2 - r][c].colors.get(EdgePosition.RIGHT);
                break;
            case FRONT:
                for (int r = 0; r < 3; r++)
                    for (int c = 0; c < 3; c++)
                        grid[r][c] = cubies[c][2 - r][2].colors.get(EdgePosition.FRONT);
                break;
            case BACK:
                for (int r = 0; r < 3; r++)
                    for (int c = 0; c < 3; c++)
                        grid[r][c] = cubies[2 - c][2 - r][0].colors.get(EdgePosition.BACK);
                break;
        }
        return grid;
    }
}